package com.facenet.wms.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "wms_column_properties")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ColumnPropertyEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "column_id", nullable = false)
    private Integer id;

    @Size(max = 255)
    @Column(name = "key_name")
    private String keyName;

    @Size(max = 20)
    @Column(name = "width", length = 20)
    private String width;

    @Column(name = "entity_type")
    private Integer entityType;

    @Column(name = "is_visible")
    private Boolean check;

    @Column(name = "data_type")
    private Integer dataType;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "entry_index")
    private Integer index;
}
