
package com.healthdekho.policy.service;

import com.healthdekho.persistence.entity.Customer;
import com.healthdekho.persistence.entity.CustomerPolicy;
import com.healthdekho.persistence.entity.InsuranceProduct;
import com.healthdekho.persistence.entity.PremiumInstallment;
import com.healthdekho.persistence.repository.customer.CustomerRepository;
import com.healthdekho.persistence.repository.payment.PremiumInstallmentRepository;
import com.healthdekho.persistence.repository.policy.CustomerPolicyRepository;
import com.healthdekho.persistence.repository.product.InsuranceProductRepository;
import com.healthdekho.policy.dto.PolicyRegistrationResponse;
import com.healthdekho.policy.validation.PolicyRegistrationValidator;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;

@Service
public class PolicyRegistrationService {

    private final CustomerRepository customerRepository;
    private final InsuranceProductRepository insuranceProductRepository;
    private final CustomerPolicyRepository customerPolicyRepository;
    private final PremiumInstallmentRepository installmentRepository;
    private final PolicyRegistrationValidator registrationValidator;
    private final PolicyCalculationService policyCalculationService;
    private final PolicyNumberGenerator policyNumberGenerator;

    public PolicyRegistrationService(
            CustomerRepository customerRepository,
            InsuranceProductRepository insuranceProductRepository,
            CustomerPolicyRepository customerPolicyRepository,
            PremiumInstallmentRepository installmentRepository,
            PolicyRegistrationValidator registrationValidator,
            PolicyCalculationService policyCalculationService,
            PolicyNumberGenerator policyNumberGenerator) {

        this.customerRepository = customerRepository;
        this.insuranceProductRepository = insuranceProductRepository;
        this.customerPolicyRepository = customerPolicyRepository;
        this.installmentRepository = installmentRepository;
        this.registrationValidator = registrationValidator;
        this.policyCalculationService = policyCalculationService;
        this.policyNumberGenerator = policyNumberGenerator;
    }

    @Transactional
    public PolicyRegistrationResponse registerPolicy(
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

        if (!Boolean.TRUE.equals(product.getActive())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "This insurance product is no longer available."
            );
        }

        // 3. Prevent duplicate policy registration.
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

        // 4. Use the server's current date as the policy start date.
        LocalDate startDate = LocalDate.now();

        // 5. Validate customer and product details.
        // 6. Calculate maturity date, total premium and installment dates.
        PolicyCalculationService.PolicyCalculationResult calculation;

        try {
            registrationValidator.validateCustomerAndProduct(
                    customer,
                    product
            );

            registrationValidator.validateAgeEligibility(
                    customer,
                    product,
                    startDate
            );

            calculation = policyCalculationService.calculatePolicy(
                    product,
                    startDate
            );

            registrationValidator.validatePolicyDates(
                    startDate,
                    calculation.maturityDate()
            );

        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    exception.getMessage(),
                    exception
            );
        }

        // 7. Generate a unique policy number.
        String policyNumber =
                policyNumberGenerator.generatePolicyNumber();

        // 8. Create the customer policy.
        CustomerPolicy policy = new CustomerPolicy(
                policyNumber,
                customer,
                product,
                startDate,
                calculation.maturityDate(),
                product.getPolicyTermYears(),
                product.getPremiumFrequency(),
                product.getPremiumAmount(),
                product.getSumInsured(),
                calculation.totalPremiumPayable()
        );

        // 9. Save the policy first to obtain its database ID.
        CustomerPolicy savedPolicy =
                customerPolicyRepository.save(policy);

        // 10. Generate the complete installment schedule.
        List<PremiumInstallment> installments =
                IntStream.range(
                                0,
                                calculation.installmentDueDates().size()
                        )
                        .mapToObj(index -> {
                            LocalDate dueDate =
                                    calculation.installmentDueDates().get(index);

                            LocalDate gracePeriodEndDate =
                                    dueDate.plusMonths(1);

                            return new PremiumInstallment(
                                    savedPolicy,
                                    index + 1,
                                    dueDate,
                                    gracePeriodEndDate,
                                    product.getPremiumAmount()
                            );
                        })
                        .toList();

        // 11. Save all installments.
        installmentRepository.saveAll(installments);

        // 12. Return the registration confirmation.
        return new PolicyRegistrationResponse(
                savedPolicy.getPolicyNumber(),
                product.getPolicyName(),
                product.getPolicyType(),
                product.getTermMonths(),
                savedPolicy.getStartDate(),
                savedPolicy.getMaturityDate(),
                savedPolicy.getPremiumFrequency(),
                savedPolicy.getPremiumAmount(),
                savedPolicy.getSumInsured(),
                savedPolicy.getTotalPremiumPayable(),
                calculation.installmentCount(),
                savedPolicy.getStatus()
        );
    }
}
