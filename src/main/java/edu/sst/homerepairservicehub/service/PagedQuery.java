package edu.sst.homerepairservicehub.service;

import edu.sst.homerepairservicehub.exception.InvalidRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.function.Function;

final class PagedQuery {
    private PagedQuery() {}

    static <T> Page<T> read(int page, int size, Function<Pageable, Page<T>> query) {
        if (page < 0 || size < 1 || size > 100) {
            throw new InvalidRequestException("Page must be nonnegative and size must be between 1 and 100");
        }
        PageRequest requested = PageRequest.of(page, size, Sort.by("id"));
        if (requested.getOffset() > Integer.MAX_VALUE) {
            // JPA accepts only int offsets. Use the same filtered query to obtain the total.
            long total = query.apply(PageRequest.ofSize(1).withSort(requested.getSort())).getTotalElements();
            return new PageImpl<>(List.of(), requested, total);
        }
        return query.apply(requested);
    }
}
