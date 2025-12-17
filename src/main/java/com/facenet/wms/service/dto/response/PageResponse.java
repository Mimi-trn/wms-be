package com.facenet.wms.service.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.Page;


@Getter
@Setter
@AllArgsConstructor
public class PageResponse<T> extends CommonResponse<T> {
    private long dataCount;
    private long pageQuanity;
    private long totalElements;
    private int totalPages;
    private int numberOfElements;
    public PageResponse() {
    }

    public PageResponse(long dataCount) {
        this.dataCount = dataCount;
    }

    public PageResponse(Page page) {
        this.totalElements = page.getTotalElements();
        this.totalPages = page.getTotalPages();
        this.numberOfElements = page.getNumberOfElements();
        this.dataCount = page.getNumberOfElements();
    }
    public long getDataCount() {
        return dataCount;
    }

    public void setDataCount(long dataCount) {
        this.dataCount = dataCount;
    }

    public PageResponse<T> success(){
        this.result = new Result().errorCode("00").message("Success").isOk(true);
        return this;
    }

    //    public PageResponse<T> columns( List<KeyDictionaryDTO> data){
//        this.columns = data;
//        return this;
//    }
    public PageResponse<T> dataCount(long dataCount) {
        this.dataCount = dataCount;
        return this;
    }
    @Override
    public PageResponse<T> result(String errorCode, String errorMessage, boolean ok) {
        super.result(errorCode, errorMessage, ok);
        return this;
    }

    @Override
    public PageResponse<T> errorCode(String errorCode) {
        super.errorCode(errorCode);
        return this;
    }

    @Override
    public PageResponse<T> message(String message) {
        super.message(message);
        return this;
    }

    @Override
    public PageResponse<T> isOk(boolean ok) {
        super.isOk(ok);
        return this;
    }

    @Override
    public PageResponse<T> data(T data) {
        super.data(data);
        return this;
    }
    @Override
    public String toString() {
        return "PageResponse{" +
            "dataCount=" + dataCount +
            '}';
    }
}
