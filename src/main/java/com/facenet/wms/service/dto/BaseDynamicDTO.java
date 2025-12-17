package com.facenet.wms.service.dto;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class BaseDynamicDTO implements Serializable {

    private final Map<String, String> properties = new HashMap<>();

    @JsonAnyGetter
    public Map<String, String> getPropertiesMap() {
        return properties;
    }

    @JsonAnySetter
    public void setPropertiesMap(String key, String value) {
        properties.put(key, value);
    }

    public void setAllPropertiesMap(Map<String, String> properties) {
        this.properties.putAll(properties);
    }
}
