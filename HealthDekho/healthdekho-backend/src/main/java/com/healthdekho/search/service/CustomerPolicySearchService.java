
package com.healthdekho.search.service;

import com.healthdekho.persistence.entity.CustomerPolicy;
import com.healthdekho.persistence.entity.PremiumInstallment;
import com.healthdekho.persistence.repository.payment.PremiumInstallmentRepository;
import com.healthdekho.persistence.repository.policy.CustomerPolicyRepository;
import com.healthdekho.search.dto.CustomerPolicySearchResponse;
import com.healthdekho.search.dto.PolicySearchPageResponse;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class CustomerPolicySearchService {

    private static final int MAX_PAGE_SIZE = 50;

    private final CustomerPolicyRepository customerPolicyRepository;
    private final PremiumInstallmentRepository installmentRepository;

    public CustomerPolicySearchService(
            CustomerPolicyRepository customerPolicyRepository,
            PremiumInstallmentRepository installmentRepository) {

        this.customerPolicyRepository = customerPolicyRepository;
        this.installmentRepository = installmentRepository;
    }

    public PolicySearchPageResponse searchPolicies(
            String policyIdentifier,
            String customerName,
            LocalDate dateOfBirth,
            int page,
            int size) {

        validateSearchCriteria(
                policyIdentifier,
                customerName,
                dateOfBirth,
                page,
                size
        );

        Pageable pageable = PageRequest.of(page, size);

        Page<CustomerPolicy> policyPage;

        // Search using Policy Identifier + DOB
        if (hasText(policyIdentifier) && dateOfBirth != null) {

            Optional<CustomerPolicy> policy =
                    customerPolicyRepository
                            .findByPolicyNumberIgnoreCaseAndCustomer_DateOfBirth(
                                    policyIdentifier.trim(),
                                    dateOfBirth
                            );

            policyPage = new PageImpl<>(
                    policy.map(List::of).orElse(Collections.emptyList()),
                    pageable,
                    policy.isPresent() ? 1 : 0
            );

        // Search using Policy Identifier only
        } else if (hasText(policyIdentifier)) {

            Optional<CustomerPolicy> policy =
                    customerPolicyRepository
                            .findByPolicyNumberIgnoreCase(
                                    policyIdentifier.trim()
                            );

            policyPage = new PageImpl<>(
                    policy.map(List::of).orElse(Collections.emptyList()),
                    pageable,
                    policy.isPresent() ? 1 : 0
            );

        // Search using Customer Name
        } else {

            policyPage =
                    customerPolicyRepository
                            .findByCustomer_FullNameContainingIgnoreCase(
                                    customerName.trim(),
                                    pageable
                            );
        }

        List<CustomerPolicy> policies = policyPage.getContent();

        if (policies.isEmpty()) {
            return new PolicySearchPageResponse(
                    Collections.emptyList(),
                    policyPage.getNumber(),
                    policyPage.getSize(),
                    policyPage.getTotalElements(),
                    policyPage.getTotalPages(),
                    policyPage.isFirst(),
                    policyPage.isLast()
            );
        }

        // Collect policy IDs from the current page
        List<Long> policyIds = policies.stream()
                .map(CustomerPolicy::getPolicyId)
                .toList();

        // Fetch installments for all policies in one database query
        List<PremiumInstallment> installments =
                installmentRepository.findAllForPolicies(policyIds);

        // Group installments by policy ID
        Map<Long, List<PremiumInstallment>> installmentsByPolicy =
                installments.stream()
                        .collect(Collectors.groupingBy(
                                installment -> installment
                                        .getCustomerPolicy()
                                        .getPolicyId()
                        ));

        // Convert policies into response DTOs
        List<CustomerPolicySearchResponse> results =
                policies.stream()
                        .map(policy -> mapToResponse(
                                policy,
                                installmentsByPolicy.getOrDefault(
                                        policy.getPolicyId(),
                                        Collections.emptyList()
                                )
                        ))
                        .toList();

        return new PolicySearchPageResponse(
                results,
                policyPage.getNumber(),
                policyPage.getSize(),
                policyPage.getTotalElements(),
                policyPage.getTotalPages(),
                policyPage.isFirst(),
                policyPage.isLast()
        );
    }

    private CustomerPolicySearchResponse mapToResponse(
            CustomerPolicy policy,
            List<PremiumInstallment> installments) {

        BigDecimal totalPremiumPaid = installments.stream()
                .map(PremiumInstallment::getPaidAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal remainingPremium =
                policy.getTotalPremiumPayable()
                        .subtract(totalPremiumPaid)
                        .max(BigDecimal.ZERO);

        String paymentStatus = determinePaymentStatus(installments);

        return new CustomerPolicySearchResponse(
                policy.getPolicyNumber(),
                policy.getCustomer().getFullName(),
                policy.getCustomer().getDateOfBirth(),
                policy.getInsuranceProduct().getPolicyName(),
                policy.getInsuranceProduct().getPolicyType(),
                policy.getStartDate(),
                policy.getMaturityDate(),
                policy.getTotalPremiumPayable(),
                paymentStatus,
                totalPremiumPaid,
                remainingPremium
        );
    }

    private String determinePaymentStatus(
            List<PremiumInstallment> installments) {

        if (installments.isEmpty()) {
            return "PENDING";
        }

        boolean allPaid = installments.stream()
                .allMatch(installment ->
                        installment.getPaidAmount()
                                .compareTo(installment.getScheduledAmount()) >= 0
                );

        if (allPaid) {
            return "PAID";
        }

        LocalDate today = LocalDate.now();

        boolean overdue = installments.stream()
                .anyMatch(installment ->
                        installment.getPaidAmount()
                                .compareTo(installment.getScheduledAmount()) < 0
                                && today.isAfter(
                                        installment.getGracePeriodEndDate()
                                )
                );

        if (overdue) {
            return "OVERDUE";
        }

        boolean partiallyPaid = installments.stream()
                .anyMatch(installment ->
                        installment.getPaidAmount().compareTo(BigDecimal.ZERO) > 0
                        && installment.getPaidAmount()
                                .compareTo(installment.getScheduledAmount()) < 0
                );

        if (partiallyPaid) {
            return "PARTIALLY_PAID";
        }

        return "PENDING";
    }

    private void validateSearchCriteria(
            String policyIdentifier,
            String customerName,
            LocalDate dateOfBirth,
            int page,
            int size) {

        boolean hasPolicyIdentifier = hasText(policyIdentifier);
        boolean hasCustomerName = hasText(customerName);

        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page number cannot be negative"
            );
        }

        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page size must be between 1 and 50"
            );
        }

        if (hasPolicyIdentifier && hasCustomerName) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Search using Policy Identifier or Customer Name, not both"
            );
        }

        if (dateOfBirth != null && !hasPolicyIdentifier) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Date of Birth search requires a Policy Identifier"
            );
        }

        if (!hasPolicyIdentifier && !hasCustomerName) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Enter a Policy Identifier or Customer Name"
            );
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
