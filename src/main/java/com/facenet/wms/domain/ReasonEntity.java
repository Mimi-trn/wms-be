package com.facenet.wms.domain;

import jakarta.persistence.*;
import java.util.Objects;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "wms_reason")
public class ReasonEntity extends AbstractAuditingEntity<Integer> {

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "id")
    private Integer id;

    @Basic
    @Column(name = "grn_code")
    private String grnCode;

    @Basic
    @Column(name = "import_request_code")
    private String importRequestCode;

    @Basic
    @Column(name = "export_request_code")
    private String exportRequestCode;

    @Basic
    @Column(name = "gdn_code")
    private String gdnCode;

    @Basic
    @Column(name = "type")
    private Integer type;

    @Basic
    @Column(name = "content")
    private String content;

    @Basic
    @Column(name = "is_active")
    private Boolean isActive = true;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ReasonEntity that = (ReasonEntity) o;
        return (
            id == that.id &&
            Objects.equals(grnCode, that.grnCode) &&
            Objects.equals(importRequestCode, that.importRequestCode) &&
            Objects.equals(content, that.content)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, grnCode, importRequestCode, content);
    }
}
