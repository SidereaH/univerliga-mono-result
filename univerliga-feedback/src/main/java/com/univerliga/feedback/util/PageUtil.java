package com.univerliga.feedback.util;

import com.univerliga.feedback.dto.PageDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

public final class PageUtil {

    private PageUtil() {
    }

    public static Pageable toPageable(Integer page, Integer size) {
        int normalizedPage = page == null || page < 1 ? 1 : page;
        int normalizedSize = size == null || size < 1 ? 20 : Math.min(size, 100);
        return PageRequest.of(normalizedPage - 1, normalizedSize);
    }

    public static PageDto toPageDto(Page<?> page) {
        return new PageDto(page.getNumber() + 1, page.getSize(), page.getTotalElements(), page.getTotalPages());
    }
}
