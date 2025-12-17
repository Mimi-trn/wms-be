package com.facenet.wms.service.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PageFilterInput<T> {

    @NotNull(message = "pageNumber must not be null")
    private Integer pageIndex;

    private Integer pageNumber;

    @NotNull(message = "pageSize must not be null")
    private Integer pageSize;

    @NotNull(message = "filter must not be null")
    private T filter;

    private String common;

    private String sortProperty;

    private String sortOrder;

    @JsonIgnore
    private Pageable pageable;

    public String getSortOrder() {
        if (!StringUtils.isEmpty(sortOrder)) {
            if (sortOrder.toLowerCase().equals("ascend")) {
                sortOrder = "ASC";
            }

            if (sortOrder.toLowerCase().equals("descend")) {
                sortOrder = "DESC";
            }
        }
        return sortOrder;
    }

    public Pageable getPageable() {
        if (pageSize == 0) {
            pageable = Pageable.unpaged();
        } else {
            if (pageIndex == null && pageNumber != null) {
                pageIndex = pageNumber;
            }
            if (StringUtils.isEmpty(sortProperty)) {
                pageable = PageRequest.of(pageIndex, pageSize);
            } else {
                pageable = PageRequest.of(pageIndex, pageSize, Sort.Direction.valueOf(getSortOrder()), sortProperty);
            }
        }
        return pageable;
    }
}
