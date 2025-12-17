package com.facenet.wms.service.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;
import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EmployeeDTOV2 {

    private Integer id;
    private String employeeCode;

    private String employeeName;

    private Integer teamGroupId;
    private String teamGroup;

    private String employeePhone;

    private String employeeEmail;

    private String employeeNote;
    private Integer employeeStatus;
    private String employeeSign;
    private byte[] signature;

    private String username;

    private List<String> employeeCodes;

    private List<Integer> employeeIds;
    private Integer employeePosition;

    private Map<String, String> employeeMap = new HashMap<>();
    private MultipartFile file;

    @JsonAnyGetter
    public Map<String, String> getEmployeeMap() {
        return employeeMap;
    }

    @JsonAnySetter
    public void setEmployeeMap(String key, String value) {
        this.employeeMap.put(key, value);
    }
}
