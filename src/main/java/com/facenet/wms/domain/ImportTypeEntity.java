package com.facenet.wms.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "wms_import_type")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ImportTypeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "import_type_id")
    private Integer importTypeId;

    @Column
    private String importTypeName;
}
