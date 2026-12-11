
package com.healthdekho.product.controller;

import java.util.List;

import com.healthdekho.product.dto.AvailableProductResponse;
import com.healthdekho.product.service.AvailableProductService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customer/products")
public class AvailableProductController {

    private final AvailableProductService availableProductService;

    public AvailableProductController(
            AvailableProductService availableProductService) {

        this.availableProductService = availableProductService;
    }

    @GetMapping("/available")
    public ResponseEntity<List<AvailableProductResponse>> getAvailableProducts(
            @AuthenticationPrincipal Jwt jwt) {

        String email = jwt.getSubject();

        List<AvailableProductResponse> products =
                availableProductService.getAvailableProducts(email);

        return ResponseEntity.ok(products);
    }
}
