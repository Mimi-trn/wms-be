package com.facenet.wms.service.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FileDataDTO {
    private Integer id;

    private String importRequestCode;

    private String grnCode;

    private String fileName;

    private String fileType;

    private String filePath;

    private byte[] fileData;

    private String createdBy;

    private String CreatedAt;
}
