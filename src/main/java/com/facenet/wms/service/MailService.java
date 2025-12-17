package com.facenet.wms.service;

import com.facenet.wms.config.MailConfig;
import com.facenet.wms.domain.EmailConfigurationEntity;
import com.facenet.wms.repository.EmailConfigurationEmployeeRepository;
import com.facenet.wms.repository.EmailConfigurationTeamGroupRepository;
import com.facenet.wms.service.dto.DataMailDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;
import org.thymeleaf.spring6.SpringTemplateEngine;


import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
@EnableAsync
public class MailService {
    @Autowired
    MailConfig mailConfig;
    @Autowired
    SpringTemplateEngine templateEngine;
    @Autowired
    EmailConfigurationTeamGroupRepository emailConfigurationTeamGroupRepository;
    @Autowired
    EmailConfigurationEmployeeRepository emailConfigurationEmployeeRepository;
    @Value("${mail.linkWmsMksmart}")
    String link;

//    public void sendHtmlMail(DataMailDTO dataMail, String templateName) throws MessagingException {
//        MimeMessage message = mailSender.createMimeMessage();
//
//        MimeMessageHelper helper = new MimeMessageHelper(message, true, "utf-8");
//
//        Context context = new Context();
//        context.setVariables(dataMail.getProps());
//
//        String html = templateEngine.process(templateName, context);
//
//        helper.setTo(dataMail.getTo());
//        if (dataMail.getCc() != null) {
//            helper.setCc(dataMail.getCc());
//        }
//        helper.setSubject(dataMail.getSubject());
//        helper.setText(html, true);
//
//        mailSender.send(message);
//    }

    @Async
    public void sendMailWhenHaveNewImportRequest(EmailConfigurationEntity emailConfigurationEntity, String importRequestCode, String link) {
        DataMailDTO dataMail = new DataMailDTO();
        if (emailConfigurationEntity.getStatus() == 0) return;
    List<String> recipientsList = emailConfigurationEmployeeRepository
        .findAllByEmailIdAndAndType(emailConfigurationEntity.getId(), 1);
    List<String> ccList = emailConfigurationEmployeeRepository
        .findAllByEmailIdAndAndType(emailConfigurationEntity.getId(), 2);
    String[] recipients = new String[recipientsList.size()];
    recipients = recipientsList.toArray(recipients);
        dataMail.setTo(recipients);
    String[] cc = new String[ccList.size()];
    cc = ccList.toArray(cc);
        dataMail.setCc(cc);
        dataMail.setSubject(emailConfigurationEntity.getEmailHeader());
    Map<String, Object> props = new HashMap<>();
    String content = "Dear user," +
        " đã có yêu cầu nhập kho mới mã " + importRequestCode + ", thủ kho truy cập hệ thống WMS để kiểm tra tại link " +
        link + " và tiến hành nhập kho.";
        props.put("content", content);
        dataMail.setProps(props);
        dataMail.setContent(content);
        mailConfig.loginAndSendNotification(dataMail);
}
    @Async
    public void sendMailWhenHaveNewGrn(EmailConfigurationEntity emailConfigurationEntity, String grnCode, String link) {
        DataMailDTO dataMail = new DataMailDTO();
        if (emailConfigurationEntity.getStatus() == 0) return;
        List<String> recipientsList = emailConfigurationEmployeeRepository
            .findAllByEmailIdAndAndType(emailConfigurationEntity.getId(), 1);
        List<String> ccList = emailConfigurationEmployeeRepository
            .findAllByEmailIdAndAndType(emailConfigurationEntity.getId(), 2);
        String[] recipients = new String[recipientsList.size()];
        recipients = recipientsList.toArray(recipients);
        dataMail.setTo(recipients);
        String[] cc = new String[ccList.size()];
        cc = ccList.toArray(cc);
        dataMail.setCc(cc);
        dataMail.setSubject(emailConfigurationEntity.getEmailHeader());
        Map<String, Object> props = new HashMap<>();
        String content = "Dear user, " +
            "hệ thống ghi nhận phiếu nhập kho mới mã " + grnCode + ", truy cập hệ thống theo link dưới đây để kiểm tra" +
            " và bố trí thực hiện lưu kho " + link;
        props.put("content", content);
        dataMail.setProps(props);
        dataMail.setContent(content);
        mailConfig.loginAndSendNotification(dataMail);
    }
    @Async
    public void sendMailWhenRefuseImportRequest(String importRequestCode, String requester, String requesterEmail) {
        DataMailDTO dataMail = new DataMailDTO();
//        if (emailConfigurationEntity.getStatus() == 0) return;
        String[] recipients = {requesterEmail};
        dataMail.setTo(recipients);
        dataMail.setCc(recipients);
        dataMail.setSubject("Từ chối yêu cầu nhập kho");
        Map<String, Object> props = new HashMap<>();
        String content = "Dear user, thủ kho đã từ chối yêu cầu nhập kho mã " + importRequestCode + ", yêu cầu " + requester + " truy cập và xử lý";
        props.put("content", content);
        dataMail.setProps(props);
        dataMail.setContent(content);
        mailConfig.loginAndSendNotification(dataMail);
    }
    @Async
    public void sendStorageRequestMail(EmailConfigurationEntity emailConfigurationEntity, String code, String link) {
        DataMailDTO dataMail = new DataMailDTO();
        if (emailConfigurationEntity.getStatus() == 0) return;
        List<String> recipientsList = emailConfigurationEmployeeRepository
            .findAllByEmailIdAndAndType(emailConfigurationEntity.getId(), 1);
        List<String> ccList = emailConfigurationEmployeeRepository
            .findAllByEmailIdAndAndType(emailConfigurationEntity.getId(), 2);
        String[] recipients = new String[recipientsList.size()];
        recipients = recipientsList.toArray(recipients);
        dataMail.setTo(recipients);
        String[] cc = new String[ccList.size()];
        cc = ccList.toArray(cc);
        dataMail.setCc(cc);
        dataMail.setSubject(emailConfigurationEntity.getEmailHeader());
        Map<String, Object> props = new HashMap<>();
        String content = "Dear user, hiện có yêu cầu lưu kho mới mã " +
            code + ", nhân viên kho truy cập hệ thống WMS để kiểm tra tại link " +
            link + " và bố trí tiến hành lưu kho";
        props.put("content", content);
        dataMail.setProps(props);
        dataMail.setContent(content);
        mailConfig.loginAndSendNotification(dataMail);
    }
    @Async
    public void sendIQCNotificationMail(EmailConfigurationEntity emailConfigurationEntity, String code, String link) {
        DataMailDTO dataMail = new DataMailDTO();
        if (emailConfigurationEntity.getStatus() == 0) return;
        List<String> recipientsList = emailConfigurationEmployeeRepository
            .findAllByEmailIdAndAndType(emailConfigurationEntity.getId(), 1);
        List<String> ccList = emailConfigurationEmployeeRepository
            .findAllByEmailIdAndAndType(emailConfigurationEntity.getId(), 2);
        String[] recipients = new String[recipientsList.size()];
        recipients = recipientsList.toArray(recipients);
        dataMail.setTo(recipients);
        String[] cc = new String[ccList.size()];
        cc = ccList.toArray(cc);
        dataMail.setCc(cc);
        dataMail.setSubject(emailConfigurationEntity.getEmailHeader());
        Map<String, Object> props = new HashMap<>();
        String content = "Dear user, hiện có yêu cầu IQC mới mã " +
            code + ", QC truy cập hệ thống QMS kiểm tra và bố trí thực hiện QC.";
        props.put("content", content);
        dataMail.setProps(props);
        dataMail.setContent(content);
        mailConfig.loginAndSendNotification(dataMail);
    }
    @Async
    public void sendMailWhenHaveNewExportRequest(EmailConfigurationEntity emailConfigurationEntity, String exportRequestCode, String link) {
        DataMailDTO dataMail = new DataMailDTO();
        if (emailConfigurationEntity.getStatus() == 0) return;
        List<String> recipientsList = emailConfigurationEmployeeRepository
            .findAllByEmailIdAndAndType(emailConfigurationEntity.getId(), 1);
        List<String> ccList = emailConfigurationEmployeeRepository
            .findAllByEmailIdAndAndType(emailConfigurationEntity.getId(), 2);
        String[] recipients = new String[recipientsList.size()];
        recipients = recipientsList.toArray(recipients);
        dataMail.setTo(recipients);
        String[] cc = new String[ccList.size()];
        cc = ccList.toArray(cc);
        dataMail.setCc(cc);
        dataMail.setSubject(emailConfigurationEntity.getEmailHeader());
        Map<String, Object> props = new HashMap<>();
        String content = "Dear user," +
            " đã có yêu cầu xuất kho mới mã " + exportRequestCode + ", thủ kho truy cập hệ thống WMS để kiểm tra tại link " +
            link + " và tiến hành xuất kho.";
        props.put("content", content);
        dataMail.setProps(props);
        dataMail.setContent(content);
        mailConfig.loginAndSendNotification(dataMail);
    }
    @Async
    public void sendMailWhenHaveNewGdn(EmailConfigurationEntity emailConfigurationEntity, String gdnCode, String link) {
        DataMailDTO dataMail = new DataMailDTO();
        if (emailConfigurationEntity.getStatus() == 0) return;
        List<String> recipientsList = emailConfigurationEmployeeRepository
            .findAllByEmailIdAndAndType(emailConfigurationEntity.getId(), 1);
        List<String> ccList = emailConfigurationEmployeeRepository
            .findAllByEmailIdAndAndType(emailConfigurationEntity.getId(), 2);
        String[] recipients = new String[recipientsList.size()];
        recipients = recipientsList.toArray(recipients);
        dataMail.setTo(recipients);
        String[] cc = new String[ccList.size()];
        cc = ccList.toArray(cc);
        dataMail.setCc(cc);
        dataMail.setSubject(emailConfigurationEntity.getEmailHeader());
        Map<String, Object> props = new HashMap<>();
        String content = "Dear user, " +
            "hệ thống ghi nhận phiếu xuât kho mới mã " + gdnCode + ", truy cập hệ thống theo link dưới đây để kiểm tra" +
            " và bố trí thực hiện lưu kho " + link;
        props.put("content", content);
        dataMail.setProps(props);
        dataMail.setContent(content);
        mailConfig.loginAndSendNotification(dataMail);
    }
    @Async
    public void sendMailWhenRefuseExportRequest(String exportRequestCode, String requester, String requesterEmail) {
        DataMailDTO dataMail = new DataMailDTO();
//        if (emailConfigurationEntity.getStatus() == 0) return;
        String[] recipients = {requesterEmail};
        dataMail.setTo(recipients);
        dataMail.setCc(recipients);
        dataMail.setSubject("Từ chối yêu cầu xuất kho");
        Map<String, Object> props = new HashMap<>();
        String content = "Dear user, thủ kho đã từ chối yêu cầu xuất kho mã " + exportRequestCode + ", yêu cầu " + requester + " truy cập và xử lý";
        props.put("content", content);
        dataMail.setProps(props);
        dataMail.setContent(content);
        mailConfig.loginAndSendNotification(dataMail);
    }

}
