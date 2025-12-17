package com.facenet.wms.repository.custom;

import com.facenet.wms.service.dto.EmployeeDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.request.PageFilterInput2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EmployeeCustomRepository {
    Page<EmployeeDTO> getAllEmployee(PageFilterInput<EmployeeDTO> employeeInput, Pageable pageable);

    Page<EmployeeDTO> getAllEmployeeV2(PageFilterInput2<EmployeeDTO> employeeInput, Pageable pageable);
}
