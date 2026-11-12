package ru.ulstu.is.server.api;

import java.util.List;
import org.springframework.data.domain.Page;

public record PageRs<T>(List<T> content, int number, int size, long totalElements, int totalPages, boolean first,
        boolean last) {
    public static <T> PageRs<T> from(Page<T> page) {
        return new PageRs<>(page.getContent(), page.getNumber(), page.getSize(), page.getTotalElements(),
                page.getTotalPages(), page.isFirst(), page.isLast());
    }
}

// ./gradlew bootRun -Pprod --args='--vzoo.bulk-count=1000'