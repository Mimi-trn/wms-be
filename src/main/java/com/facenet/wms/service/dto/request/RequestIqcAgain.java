package com.facenet.wms.service.dto.request;

import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class RequestIqcAgain {
    private String importRequestCode;
    private List<String> listItemCode;
}
