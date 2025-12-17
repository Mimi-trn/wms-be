package com.facenet.wms.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "wms_file_data")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FileDataEntity extends AbstractAuditingEntity<Integer> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "import_request_code")
    private String importRequestCode;

    @Column(name = "note_code")
    private String noteCode;

    @Column(name = "gdn_code")
    private String gdnCode;

    @Column(name = "file_name")
    private String fileName;

    @Column(name = "file_type")
    private String fileType;

    @Column(name = "file_path")
    private String filePath;

    @Column(name = "type")
    private Integer type;

    @Column(name = "is_active")
    private Boolean isActive = true;

    public FileDataEntity(String importRequestCode, String fileName, String fileType, String filePath) {
        this.importRequestCode = importRequestCode;
        this.fileName = fileName;
        this.fileType = fileType;
        this.filePath = filePath;
    }

    public FileDataEntity(String importRequestCode, String fileName, String fileType, String filePath, Integer type) {
        this.importRequestCode = importRequestCode;
        this.fileName = fileName;
        this.fileType = fileType;
        this.filePath = filePath;
        this.type = type;
    }

    @Override
    public Integer getId() {
        return this.id;
    }
}
