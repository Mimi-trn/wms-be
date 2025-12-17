package com.facenet.wms.web.rest;

import com.facenet.wms.config.MailConfig;
import com.facenet.wms.repository.EmailConfigurationEmployeeRepository;
import com.facenet.wms.repository.EmailConfigurationRepository;
import com.facenet.wms.service.EmailConfigurationService;
import com.facenet.wms.service.MailService;
import com.facenet.wms.service.dto.DataMailDTO;
import com.facenet.wms.service.dto.EmailConfigurationDTO;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;



@RestController
@RequestMapping(path = "/api/email-configuration")
public class EmailConfigurationResource {
    @Autowired
    EmailConfigurationService emailConfigurationService;
    @Autowired
    MailService mailService;
    @Autowired
    MailConfig mailConfig;
    @Autowired
    EmailConfigurationRepository emailConfigurationRepository;
    @Autowired
    EmailConfigurationEmployeeRepository emailConfigurationEmployeeRepository;
    @PostMapping("")
    public CommonResponse getAll(@RequestBody PageFilterInput<EmailConfigurationDTO> input){
        return emailConfigurationService.getAll(input);
    }
    @PostMapping("/new")
    public CommonResponse create(@RequestBody EmailConfigurationDTO emailConfigurationDTO) {
        return emailConfigurationService.create(emailConfigurationDTO);
    }
    @PutMapping("")
    public CommonResponse update(@RequestBody EmailConfigurationDTO emailConfigurationDTO) {
        return emailConfigurationService.update(emailConfigurationDTO);
    }
    @GetMapping("{id}")
    public CommonResponse getById(@PathVariable Integer id){
        return emailConfigurationService.getById(id);
    }
    @GetMapping("/test")
    public CommonResponse test(){
        mailService.sendMailWhenHaveNewImportRequest(emailConfigurationRepository.findById(3).orElse(null),"YCNK291200000", "link");
    return new CommonResponse<>().success();
    }
    @GetMapping("/test2")
    public CommonResponse test2(){
        DataMailDTO dto = new DataMailDTO();
        mailConfig.loginAndSendNotification(dto);
        return new CommonResponse<>().success();
    }
//    @PostMapping("/email")
//    public String demoEmail() throws MessagingException, javax.mail.MessagingException {
//
//        final String fromEmail = "tungbq@facenet.vn";
//        final String password = "Facenet@123";
//        final String toEmail = "hieunq@facenet.vn";
//        mailConfig.login2(fromEmail, password);
//        mailConfig.sendMessage(fromEmail, toEmail, "Testing Subject", "Dear Nga," + "\n\n hello!");
//        System.out.println("Done");
//        return "";
//    }
}
