package com.facenet.wms.service.dto.request;

public class PagingRequestBody {
    private Integer pageIndex;

    private Integer pageSize;

    private String property;

    private String sortBy;

    public PagingRequestBody() {
    }

    public PagingRequestBody(Integer pageIndex, Integer pageSize, String property, String sortBy) {
        this.pageIndex = pageIndex;
        this.pageSize = pageSize;
        this.property = property;
        this.sortBy = sortBy;
    }

    public Integer getPageIndex() {
        return pageIndex;
    }

    public void setPageIndex(Integer pageIndex) {
        this.pageIndex = pageIndex;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    public String getProperty() {
        return property;
    }

    public void setProperty(String property) {
        this.property = property;
    }

    public String getSortBy() {
        return sortBy;
    }

    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }
}
