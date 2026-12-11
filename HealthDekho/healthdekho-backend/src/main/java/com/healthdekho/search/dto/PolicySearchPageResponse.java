
package com.healthdekho.search.dto;

import java.util.List;

public record PolicySearchPageResponse(
        List<CustomerPolicySearchResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {
}
