package com.erp.erp.common.web;

import lombok.NoArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Map;

@NoArgsConstructor
public class Paging {
    public static final int MAX_SIZE = 100;

    public static Pageable of(int page, int size, String sort, Map<String, String> sortable, Sort defaultSort) {
        Sort order = defaultSort;
        if (sort != null && !sort.isBlank()) {
            String[] parts = sort.split(",");
            String field = sortable.get(parts[0].trim());
            if (field != null) {
                boolean desc = parts.length > 1 && parts[1].trim().equalsIgnoreCase("desc");
                order = Sort.by(desc ? Sort.Direction.DESC : Sort.Direction.ASC, field);
            }
        }
        // id last: rows with the same value keep the same order from one page to the next
        return PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, MAX_SIZE), order.and(Sort.by("id")));
    }
}
