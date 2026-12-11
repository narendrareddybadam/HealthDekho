
package com.healthdekho.persistence.repository.product;

import com.healthdekho.persistence.entity.InsuranceProduct;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InsuranceProductRepository
        extends JpaRepository<InsuranceProduct, Long> {

    List<InsuranceProduct> findByActiveTrue();

    Optional<InsuranceProduct> findByProductCodeIgnoreCase(String productCode);

    boolean existsByProductCodeIgnoreCase(String productCode);
}
