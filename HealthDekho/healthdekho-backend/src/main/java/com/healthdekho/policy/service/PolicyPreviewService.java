
package com.healthdekho.policy.service;

import com.healthdekho.persistence.entity.Customer;
import com.healthdekho.persistence.entity.InsuranceProduct;
import com.healthdekho.persistence.repository.customer.CustomerRepository;
import com.healthdekho.persistence.repository.policy.CustomerPolicyRepository;
import com.healthdekho.persistence.repository.product.InsuranceProductRepository;
import com.healthdekho.policy.dto.InstallmentPreviewResponse;
import com.healthdekho.policy.dto.PolicyPreviewResponse;
import com.healthdekho.policy.validation.PolicyRegistrationValidator;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;

@Service
public class PolicyPreviewService {

    private final CustomerRepository customerRepository;
    private final InsuranceProductRepository insuranceProductRepository;
    private final CustomerPolicyRepository customerPolicyRepository;
    private final PolicyRegistrationValidator registrationValidator;
    private final PolicyCalculationService policyCalculationService;

    public PolicyPreviewService(
            CustomerRepository customerRepository,
            InsuranceProductRepository insuranceProductRepository,
            CustomerPolicyRepository customerPolicyRepository,
            PolicyRegistrationValidator registrationValidator,
            PolicyCalculationService policyCalculationService) {

        this.customerRepository = customerRepository;
        this.insuranceProductRepository = insuranceProductRepository;
        this.customerPolicyRepository = customerPolicyRepository;
        this.registrationValidator = registrationValidator;
        this.policyCalculationService = policyCalculationService;
    }

    @Transactional(readOnly = true)
    public PolicyPreviewResponse generatePreview(
            String customerEmail,
            String productCode) {

        // 1. Retrieve the authenticated customer.
        Customer customer = customerRepository
                .findByEmailIgnoreCase(customerEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer not found."
                ));

        // 2. Retrieve the selected insurance product.
        InsuranceProduct product = insuranceProductRepository
                .findByProductCodeIgnoreCase(productCode)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Insurance product not found."
                ));

        // 3. Ensure the product is active.
        if (!Boolean.TRUE.equals(product.getActive())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "This insurance product is no longer available."
            );
        }

        // 4. Prevent preview of an already registered product.
        boolean alreadyRegistered =
                customerPolicyRepository
                        .existsByCustomer_CustomerIdAndInsuranceProduct_ProductId(
                                customer.getCustomerId(),
                                product.getProductId()
                        );

        if (alreadyRegistered) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You have already registered for this insurance product."
            );
        }

        // 5. Use the current server date as the policy start date.
        LocalDate startDate = LocalDate.now();

        try {
            // 6. Validate customer and product information.
            registrationValidator.validateCustomerAndProduct(
                    customer,
                    product
            );

            // 7. Validate customer age eligibility.
            registrationValidator.validateAgeEligibility(
                    customer,
                    product,
                    startDate
            );

            // 8. Calculate policy dates and financial information.
            PolicyCalculationService.PolicyCalculationResult calculation =
                    policyCalculationService.calculatePolicy(
                            product,
                            startDate
                    );

            // 9. Validate calculated policy dates.
            registrationValidator.validatePolicyDates(
                    startDate,
                    calculation.maturityDate()
            );

            // 10. Generate the installment preview.
            List<InstallmentPreviewResponse> installmentSchedule =
                    IntStream.range(
                                    0,
                                    calculation.installmentDueDates().size()
                            )
                            .mapToObj(index -> {
                                LocalDate dueDate =
                                        calculation.installmentDueDates()
                                                .get(index);

                                LocalDate gracePeriodEndDate =
                                        dueDate.plusMonths(1);

                                return new InstallmentPreviewResponse(
                                        index + 1,
                                        dueDate,
                                        gracePeriodEndDate,
                                        product.getPremiumAmount()
                                );
                            })
                            .toList();

            // 11. Return the preview without saving database records.
            return new PolicyPreviewResponse(
                    customer.getFullName(),
                    customer.getDateOfBirth(),
                    customer.getEmail(),
                    customer.getPhone(),
                    product.getProductCode(),
                    product.getPolicyName(),
                    product.getPolicyType(),
                    product.getTermMonths(),
                    startDate,
                    calculation.maturityDate(),
                    product.getPremiumFrequency(),
                    product.getPremiumAmount(),
                    product.getSumInsured(),
                    calculation.installmentCount(),
                    calculation.totalPremiumPayable(),
                    installmentSchedule
            );

        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    exception.getMessage(),
                    exception
            );
        }
    }
}
