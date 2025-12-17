package com.facenet.wms.service.dto.response;

import com.facenet.wms.service.dto.KeyDictionaryDTO;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse<T> extends CommonResponse<T> {

    private long dataCount;
    private long isNotReadDataCount;
    private List<KeyDictionaryDTO> columns;

    public NotificationResponse(long dataCount) {
        this.dataCount = dataCount;
    }

    public NotificationResponse<T> success() {
        this.result = new Result().errorCode("00").message("Success").isOk(true);
        return this;
    }

    public NotificationResponse<T> columns(List<KeyDictionaryDTO> data) {
        this.columns = data;
        return this;
    }

    public NotificationResponse<T> dataCount(long dataCount) {
        this.dataCount = dataCount;
        return this;
    }

    public NotificationResponse<T> isNotReadDataCount(long isNotReadDataCount) {
        this.isNotReadDataCount = isNotReadDataCount;
        return this;
    }

    @Override
    public NotificationResponse<T> result(String errorCode, String errorMessage, boolean ok) {
        super.result(errorCode, errorMessage, ok);
        return this;
    }

    @Override
    public NotificationResponse<T> errorCode(String errorCode) {
        super.errorCode(errorCode);
        return this;
    }

    @Override
    public NotificationResponse<T> message(String message) {
        super.message(message);
        return this;
    }

    @Override
    public NotificationResponse<T> isOk(boolean ok) {
        super.isOk(ok);
        return this;
    }

    @Override
    public NotificationResponse<T> data(T data) {
        super.data(data);
        return this;
    }

    @Override
    public String toString() {
        return "NotificationResponse{" + "dataCount=" + dataCount + '}';
    }
}
