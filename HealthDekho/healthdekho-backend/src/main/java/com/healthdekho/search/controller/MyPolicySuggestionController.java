
package com.healthdekho.search.controller;

import com.healthdekho.search.dto.MyPolicySuggestionResponse;
import com.healthdekho.search.service.MyPolicySuggestionService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/customer/policies")
public class MyPolicySuggestionController {

    private final MyPolicySuggestionService suggestionService;

    public MyPolicySuggestionController(
            MyPolicySuggestionService suggestionService) {
        this.suggestionService = suggestionService;
    }

    @GetMapping("/my-policies")
    public ResponseEntity<List<MyPolicySuggestionResponse>> getMyPolicies(
            @AuthenticationPrincipal Jwt jwt) {

        List<MyPolicySuggestionResponse> response =
                suggestionService.getMyPolicies(jwt.getSubject());

        return ResponseEntity.ok(response);
    }
}
