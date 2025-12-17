package com.facenet.wms.service.dto;

import java.io.Serializable;

public class KeyDictionaryDTO implements Serializable {
    private String keyName;
    private String keyTitle;
    private String width = "200px";
    private Boolean check;
    private Integer dataType;
    private Integer entityType;
    private Integer entryIndex;

    public KeyDictionaryDTO() {
    }

    public KeyDictionaryDTO(String keyName, String keyTitle, String width, Boolean check, Integer dataType, Integer entityType, Integer entryIndex) {
        this.keyName = keyName;
        this.keyTitle = keyTitle;
        this.width = width;
        this.check = check;
        this.dataType = dataType;
        this.entityType = entityType;
        this.entryIndex = entryIndex;
    }

    public String getKeyName() {
        return keyName;
    }

    public void setKeyName(String keyName) {
        this.keyName = keyName;
    }

    public String getKeyTitle() {
        return keyTitle;
    }

    public void setKeyTitle(String keyTitle) {
        this.keyTitle = keyTitle;
    }

    public String getWidth() {
        return width;
    }

    public void setWidth(String width) {
        this.width = width;
    }

    public Boolean getCheck() {
        return check;
    }

    public void setCheck(Boolean check) {
        this.check = check;
    }

    public Integer getDataType() {
        return dataType;
    }

    public void setDataType(Integer dataType) {
        this.dataType = dataType;
    }

    public Integer getEntityType() {
        return entityType;
    }

    public void setEntityType(Integer entityType) {
        this.entityType = entityType;
    }

    public Integer getEntryIndex() {
        return entryIndex;
    }

    public void setEntryIndex(Integer entryIndex) {
        this.entryIndex = entryIndex;
    }
}
