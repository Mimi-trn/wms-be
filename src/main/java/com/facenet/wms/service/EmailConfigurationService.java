package com.facenet.wms.service;

import com.facenet.wms.domain.EmailConfigurationEntity;
import com.facenet.wms.domain.WmsBusinessDetailLogEntity;
import com.facenet.wms.repository.EmailConfigurationEmployeeRepository;
import com.facenet.wms.repository.EmailConfigurationRepository;
import com.facenet.wms.repository.EmailConfigurationTeamGroupRepository;
import com.facenet.wms.repository.custom.EmailConfigurationCustomRepository;
import com.facenet.wms.service.dto.EmailConfigurationDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.dto.response.PageResponse;
import com.facenet.wms.service.exception.CustomException;
import com.facenet.wms.service.utils.Constants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;


@Service
public class EmailConfigurationService {
    @Autowired
    EmailConfigurationEmployeeRepository emailConfigurationEmployeeRepository;

    @Autowired
    EmailConfigurationTeamGroupRepository emailConfigurationTeamGroupRepository;

    @Autowired
    EmailConfigurationRepository emailConfigurationRepository;

    @Autowired
    EmailConfigurationCustomRepository emailConfigurationCustomRepository;

    @Autowired
    BusinessLogService businessLogService;

    private List<WmsBusinessDetailLogEntity> toDetailLog(EmailConfigurationEntity emailConfigurationEntity){
        List<WmsBusinessDetailLogEntity> result = new ArrayList<>();
        for (Field field : emailConfigurationEntity.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            try {
                if (field.get(emailConfigurationEntity) != null && !"id".equals(field.getName()) && !"isActive".equals(field.getName())) {
                    result.add(new WmsBusinessDetailLogEntity().fieldName(field.getName()).newValue(field.get(emailConfigurationEntity).toString()));
                }
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        return result;
    }
    public CommonResponse create (EmailConfigurationDTO emailConfigurationDTO)
    {
        EmailConfigurationEntity newEmail = new EmailConfigurationEntity(
            emailConfigurationDTO.getEmailHeader(),
            emailConfigurationDTO.getEmailType(),
            emailConfigurationDTO.getEmailTypeString(),
            emailConfigurationDTO.getStatus()
        );

        emailConfigurationRepository.save(newEmail);
        emailConfigurationDTO.getEmployeeList().forEach(item -> {
            item.setEmailId(newEmail.getId());
        });

        emailConfigurationDTO.getTeamgroupList().forEach(item -> {
            item.setEmailId(newEmail.getId());
        });

        emailConfigurationEmployeeRepository.saveAll(emailConfigurationDTO.getEmployeeList());
        emailConfigurationTeamGroupRepository.saveAll(emailConfigurationDTO.getTeamgroupList());
        businessLogService.insertInsertionLog(Constants.FUNCTION.SETTING_EMAIL,toDetailLog(newEmail));
        return new CommonResponse<>().success();
    }
    public CommonResponse update (EmailConfigurationDTO emailConfigurationDTO){
        EmailConfigurationEntity emailConfigurationEntity = emailConfigurationRepository.findById(emailConfigurationDTO.getId()).orElse(null);
        if (emailConfigurationDTO == null) throw new CustomException(HttpStatus.NOT_FOUND, "record.notfound");
        EmailConfigurationEntity emailConfigurationEntity1 = emailConfigurationEntity;
        emailConfigurationEntity.setEmailHeader(emailConfigurationDTO.getEmailHeader());
        emailConfigurationEntity.setEmailType(emailConfigurationDTO.getEmailType());
        emailConfigurationEntity.setEmailTypeString(emailConfigurationDTO.getEmailTypeString());
        emailConfigurationEntity.setStatus(emailConfigurationDTO.getStatus());
        emailConfigurationEntity.setCcList("");
        emailConfigurationEntity.setReceiverList("");
        emailConfigurationEntity.setCcGroupList("");
        emailConfigurationEntity.setReceiverGroupList("");
        emailConfigurationDTO.getEmployeeList().forEach(item -> {
            item.setEmailId(emailConfigurationEntity.getId());
            if (item.getType() == 1) {
                emailConfigurationEntity.setReceiverList(emailConfigurationEntity.getReceiverList() + item.getEmail() + ", ");
            } else {
                emailConfigurationEntity.setCcList(emailConfigurationEntity.getCcList() + item.getEmail() + ", ");
            }
        });
        emailConfigurationDTO.getTeamgroupList().forEach(item -> {
            item.setEmailId(emailConfigurationEntity.getId());
            if (item.getType() == 1) {
                emailConfigurationEntity.setReceiverGroupList(emailConfigurationEntity.getReceiverGroupList() + item.getTeamGroupName() + ", ");
            } else {
                emailConfigurationEntity.setCcGroupList(emailConfigurationEntity.getCcGroupList() + item.getTeamGroupName() + ", ");
            }
        });
        emailConfigurationRepository.save(emailConfigurationEntity);
        emailConfigurationEmployeeRepository.deleteAll(emailConfigurationEmployeeRepository.findAllByEmailId(emailConfigurationDTO.getId()));
        emailConfigurationEmployeeRepository.saveAll(emailConfigurationDTO.getEmployeeList());
        emailConfigurationTeamGroupRepository.deleteAll(emailConfigurationTeamGroupRepository.findAllByEmailId(emailConfigurationDTO.getId()));
        emailConfigurationTeamGroupRepository.saveAll(emailConfigurationDTO.getTeamgroupList());
        businessLogService.insertUpdateLog(Constants.FUNCTION.SETTING_EMAIL,businessLogService.toUpdateLogDetail(emailConfigurationEntity1,emailConfigurationEntity) );
        return new CommonResponse<>().success();
    }
    public CommonResponse getAll(PageFilterInput<EmailConfigurationDTO> input) {
        Pageable pageable = Pageable.unpaged();
        if (input.getPageSize() != 0) {
            pageable = PageRequest.of(input.getPageIndex(), input.getPageSize());
        }
        Page<EmailConfigurationDTO> emailConfigurationList = emailConfigurationCustomRepository.getAll(input, pageable);
//        emailConfigurationList.getContent().forEach(item -> {
//            item.setEmployeeList(emailConfigurationEmployeeRepository.findAllByEmailId(item.getId()));
//            item.setRl(emailConfigurationEmployeeRepository.findAllByEmailIdAndAndType(item.getId(), 1));
//            item.setCl(emailConfigurationEmployeeRepository.findAllByEmailIdAndAndType(item.getId(), 2));
//            item.setTeamgroupList(emailConfigurationTeamGroupRepository.findAllByEmailId(item.getId()));
//            item.setRgl(emailConfigurationTeamGroupRepository.findAllByEmailIdAndAndType(item.getId(), 1));
//            item.setCgl(emailConfigurationTeamGroupRepository.findAllByEmailIdAndAndType(item.getId(), 2));
//        });
//        emailConfigurationList.getContent().forEach(item -> {
//        });
//        emailConfigurationList.getContent().forEach(
//            item -> {
//                item.getRl().forEach(i -> {
//                    item.setReceiverList(item.getReceiverList() + i + ", ");
//                });
//                item.getCl().forEach(i -> {
//                    item.setCcList(item.getCcList() + i + ", ");
//                });
//                item.getRgl().forEach(i -> {
//                    item.setReceiverGroupList(item.getReceiverGroupList() + i + ", ");
//                });
//                item.getCgl().forEach(i -> {
//                    item.setCcGroupList(item.getCcGroupList() + i + ", ");
//                });
//            }
//        );
        return new PageResponse().success().data(emailConfigurationList.getContent()).dataCount(emailConfigurationList.getTotalElements());
    }
    public CommonResponse getById(Integer id) {
        EmailConfigurationEntity emailConfigurationEntity = emailConfigurationRepository.findById(id).orElse(null);
        if (emailConfigurationEntity == null) throw new CustomException(HttpStatus.NOT_FOUND, "record.notfound");
        EmailConfigurationDTO emailConfigurationDTO = new EmailConfigurationDTO(
            emailConfigurationEntity.getId(),
            emailConfigurationEntity.getEmailHeader(),
            emailConfigurationEntity.getEmailType(),
            emailConfigurationEntity.getEmailTypeString(),
            emailConfigurationEntity.getStatus()
        );
        emailConfigurationDTO.setEmployeeList(emailConfigurationEmployeeRepository.findAllByEmailId(emailConfigurationDTO.getId()));
        emailConfigurationDTO.setRl(emailConfigurationEmployeeRepository.findAllByEmailIdAndAndType(emailConfigurationDTO.getId(), 1));
        emailConfigurationDTO.setCl(emailConfigurationEmployeeRepository.findAllByEmailIdAndAndType(emailConfigurationDTO.getId(), 2));
        emailConfigurationDTO.setTeamgroupList(emailConfigurationTeamGroupRepository.findAllByEmailId(emailConfigurationDTO.getId()));
        emailConfigurationDTO.setRgl(emailConfigurationTeamGroupRepository.findAllByEmailIdAndAndType(emailConfigurationDTO.getId(), 1));
        emailConfigurationDTO.setCgl(emailConfigurationTeamGroupRepository.findAllByEmailIdAndAndType(emailConfigurationDTO.getId(), 2));
        emailConfigurationDTO.getRl().forEach(i -> {
            emailConfigurationDTO.setReceiverList(emailConfigurationDTO.getReceiverList() + i + ", ");
        });
        emailConfigurationDTO.getCl().forEach(i -> {
            emailConfigurationDTO.setCcList(emailConfigurationDTO.getCcList() + i + ", ");
        });
        emailConfigurationDTO.getRgl().forEach(i -> {
            emailConfigurationDTO.setReceiverGroupList(emailConfigurationDTO.getReceiverGroupList() + i + ", ");
        });
        emailConfigurationDTO.getCgl().forEach(i -> {
            emailConfigurationDTO.setCcGroupList(emailConfigurationDTO.getCcGroupList() + i + ", ");
        });
        return new CommonResponse().success().data(emailConfigurationDTO);
    }

}
