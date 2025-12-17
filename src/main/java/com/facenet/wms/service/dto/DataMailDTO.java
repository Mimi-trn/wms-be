package com.facenet.wms.service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DataMailDTO {
    private String[] to;
    private String[] cc;
    private String subject;
    private String content;
    private Map<String, Object> props;
}
