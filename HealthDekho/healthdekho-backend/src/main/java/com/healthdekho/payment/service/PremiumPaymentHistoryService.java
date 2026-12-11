
package com.healthdekho.payment.service;

import com.healthdekho.payment.dto.PremiumPaymentHistoryResponse;
import com.healthdekho.persistence.entity.Customer;
import com.healthdekho.persistence.entity.CustomerPolicy;
import com.healthdekho.persistence.entity.PremiumPayment;
import com.healthdekho.persistence.repository.customer.CustomerRepository;
import com.healthdekho.persistence.repository.policy.CustomerPolicyRepository;
import com.healthdekho.persistence.repository.payment.PremiumPaymentRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class PremiumPaymentHistoryService {

    private final CustomerRepository customerRepository;
    private final CustomerPolicyRepository customerPolicyRepository;
    private final PremiumPaymentRepository premiumPaymentRepository;

    public PremiumPaymentHistoryService(
            CustomerRepository customerRepository,
            CustomerPolicyRepository customerPolicyRepository,
            PremiumPaymentRepository premiumPaymentRepository) {

        this.customerRepository = customerRepository;
        this.customerPolicyRepository = customerPolicyRepository;
        this.premiumPaymentRepository = premiumPaymentRepository;
    }

    @Transactional(readOnly = true)
    public List<PremiumPaymentHistoryResponse> getPaymentHistory(
            String customerEmail,
            String policyNumber) {

        // 1. Find the authenticated customer.
        Customer customer = customerRepository
                .findByEmailIgnoreCase(customerEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer not found"
                ));

        // 2. Verify that the policy belongs to this customer.
        CustomerPolicy policy = customerPolicyRepository
                .findByPolicyNumberIgnoreCaseAndCustomer_CustomerId(
                        policyNumber,
                        customer.getCustomerId()
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Policy not found"
                ));

        // 3. Retrieve payment records for this policy.
        List<PremiumPayment> payments =
                premiumPaymentRepository
                        .findByPremiumInstallment_CustomerPolicy_PolicyIdOrderByPaymentDateDesc(
                                policy.getPolicyId()
                        );

        // 4. Convert payment entities into response DTOs.
        return payments.stream()
                .map(this::mapToResponse)
                .toList();
    }

    private PremiumPaymentHistoryResponse mapToResponse(
            PremiumPayment payment) {

        return new PremiumPaymentHistoryResponse(
                payment.getPaymentId(),
                payment.getPremiumInstallment().getInstallmentNumber(),
                payment.getTransactionReference(),
                payment.getPaymentDate(),
                payment.getAmountPaid(),
                payment.getPenaltyAmount(),
                payment.getPaymentMethod()
        );
    }
}
