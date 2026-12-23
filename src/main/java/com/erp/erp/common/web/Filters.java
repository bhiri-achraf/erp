package com.erp.erp.common.web;

import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.Arrays;
import java.util.Locale;

// pieces of "where" that any list can use
public final class Filters {
    private static final char ESCAPE = '\\';

    private Filters() {}

    // one of the fields contains the text, in small or capital letters. No text = every row
    public static <T> Specification<T> contains(String text, String... fields) {
        if (text == null || text.isBlank()) {
            return Specification.unrestricted();
        }
        String pattern = "%" + escape(text.trim().toLowerCase(Locale.ROOT)) + "%";
        return (root, query, cb) -> cb.or(Arrays.stream(fields)
                .map(field -> cb.like(cb.lower(path(root, field).as(String.class)), pattern, ESCAPE))
                .toArray(Predicate[]::new));
    }

    // no value = every row
    public static <T> Specification<T> equal(String field, Object value) {
        return value == null
                ? Specification.unrestricted()
                : (root, query, cb) -> cb.equal(path(root, field), value);
    }

    // "salesOrder.number" = the number of the sales order. Only for links that are never null
    private static Path<?> path(Path<?> root, String field) {
        Path<?> path = root;
        for (String name : field.split("\\.")) {
            path = path.get(name);
        }
        return path;
    }

    // for the database, % is "anything" and _ is "any letter". The user means the real characters
    private static String escape(String text) {
        return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
