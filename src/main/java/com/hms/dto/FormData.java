package com.hms.dto;

import org.springframework.util.MultiValueMap;
import java.math.BigDecimal;
import java.time.*;
import java.util.List;

/** Preserve form names, repeated [] keys, and the original permissive server validation. */
public record FormData(MultiValueMap<String, String> values) {
    public String text(String name) { return values.getFirst(name); }
    public int integer(String name) { return Integer.parseInt(text(name)); }
    public BigDecimal decimal(String name) { return BigDecimal.valueOf(Double.parseDouble(text(name))); }
    public BigDecimal charge(String name) {
        String value = text(name);
        return value == null || value.isEmpty() ? BigDecimal.ZERO : BigDecimal.valueOf(Double.parseDouble(value));
    }
    public LocalDate date(String name) { return LocalDate.parse(text(name)); }
    public LocalDate optionalDate(String name) {
        String value = text(name);
        return value == null || value.isEmpty() ? null : LocalDate.parse(value);
    }
    public List<String> list(String name) { return values.getOrDefault(name, List.of()); }
}
