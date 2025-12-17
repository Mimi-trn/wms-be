package com.facenet.wms.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "wms_key_dictionary")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class KeyDictionaryEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "key_id", nullable = false)
    private Integer id;
    @Column(name = "key_name")
    private String keyName;

    @Column(name = "key_title")
    private String keyTitle;

    @Column(name = "is_active")
    private Boolean isActive = true;
}
