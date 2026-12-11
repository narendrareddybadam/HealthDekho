package com.healthdekho.search.controller;

import com.healthdekho.search.dto.PolicySearchPageResponse;
import com.healthdekho.search.service.CustomerPolicySearchService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerPolicySearchControllerTest {
    @Mock CustomerPolicySearchService service;
    @InjectMocks CustomerPolicySearchController controller;

    @Test void shouldPassSupportedSearchCriteriaAndPagination() {
        PolicySearchPageResponse response = mock(PolicySearchPageResponse.class);
        LocalDate dob = LocalDate.of(1990, 1, 1);
        when(service.searchPolicies("HDP-2026-0001", null, dob, 0, 10)).thenReturn(response);
        var result = controller.searchPolicies("HDP-2026-0001", null, dob, 0, 10);
        assertSame(response, result.getBody());
        verify(service).searchPolicies("HDP-2026-0001", null, dob, 0, 10);
    }
}
