package com.servicehub.common.mapper;

import com.servicehub.common.dto.PagedResponse;
import org.springframework.data.domain.Page;

public class PageMapper {

    public static <T> PagedResponse<T> from(Page<T> page) {
        return PagedResponse.<T>builder()
                .content(page.getContent())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }
}
