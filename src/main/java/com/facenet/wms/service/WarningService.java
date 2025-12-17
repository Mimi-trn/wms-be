package com.facenet.wms.service;

import com.facenet.wms.config.MailConfig;
import com.facenet.wms.domain.QWarningEntity;
import com.facenet.wms.domain.StockEntity;
import com.facenet.wms.domain.WarningEntity;
import com.facenet.wms.repository.*;
import com.facenet.wms.repository.custom.StockCustomRepositorty;
import com.facenet.wms.service.dto.*;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.facenet.wms.service.dto.response.PageResponse;
import com.facenet.wms.service.exception.CustomException;
import com.facenet.wms.service.mapper.WarningMapper;
import com.facenet.wms.service.utils.Utils;
import com.nimbusds.jose.shaded.gson.Gson;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class WarningService {
    @Autowired
    WarningRepository warningRepository;
    @Autowired
    WarningMapper warningMapper;
    @Autowired
    StockRepository stockRepository;
    @Autowired
    StockCustomRepositorty stockCustomRepositorty;
    @Autowired
    MailService mailService;
    @Autowired
    MailConfig mailConfig;
    @Autowired
    private EntityManager entityManager;
    @Autowired
    private GrnRepository grnRepository;
    @Autowired
    private GdnRepository gdnRepository;
    @Autowired
    private InventoryFormRepository inventoryFormRepository;

    public static Boolean emailWarning = false;
    public static Boolean systemWarning = false;
    public static Boolean inventoryWarning = false;
    public static Boolean expirationWarning = false;
    public static Boolean soonExpirationWarning = false;
    public static Boolean lessThanMinQuantityInventoryWarning = false;
    public static Boolean lessThanDefiniteQuantityInventoryWarning = false;
    public static Double warningQuantity = 0.0;
    public static Integer duration = 1;
    public static Integer durationType = 1;
    public List<String> emailList = new ArrayList<>();

//    @Scheduled(fixedDelay = 5)
    public List<String> getInventoryWarning(){
        List<String> result = new ArrayList<>();
        List<StockEntity> stockEntityList = new ArrayList<>();
        if (inventoryWarning){
            if(lessThanMinQuantityInventoryWarning) {
                List<StockEntity> stockEntityList1 = stockRepository.findAllByRemainQuantityLessThanMinQuantity();
                stockEntityList.addAll(stockEntityList1);
                for (StockEntity s : stockEntityList) {
                    WarningEntity warningEntity = new WarningEntity();
                    warningEntity.setWarningCode(
                        "CB" +
                            String.format(
                                "%07d",
                                (warningRepository.count() > 0 ? warningRepository.findTopByOrderByIdDesc().getId() : 0) + 1
                            ));
                    warningEntity.setWarningType(2);
                    warningEntity.setContent("Hàng hóa " + s.getProductCode() + " đang dưới mức tối thiểu " + s.getMinQuantity() + " " + s.getUom() + ". Vui lòng kiểm tra và xử lý.");
                    warningEntity.setStatus(0);
                    warningRepository.save(warningEntity);
                    DashboardWarningDTO dto = new DashboardWarningDTO();
                    dto.setWarningCode(warningEntity.getWarningCode());
                    dto.setWarningTime(warningEntity.getCreatedAt().atZone(ZoneId.of("Asia/Ho_Chi_Minh")).toLocalDateTime().toString());
                    dto.setMessage(warningEntity.getContent());
                    dto.setType(warningEntity.getWarningType());
                    dto.setIsRead(warningEntity.getIsRead());
                    result.add(new Gson().toJson(dto));
                }
            }
            if (lessThanDefiniteQuantityInventoryWarning) {
                List<StockEntity> stockEntityList2 = stockRepository.findAllByRemainQuantityLessThan(warningQuantity);
                stockEntityList.addAll(stockEntityList2);
                for (StockEntity s : stockEntityList) {
                    WarningEntity warningEntity = new WarningEntity();
                    warningEntity.setWarningCode(
                        "CB" +
                            String.format(
                                "%07d",
                                (warningRepository.count() > 0 ? warningRepository.findTopByOrderByIdDesc().getId() : 0) + 1
                            ));
                    warningEntity.setWarningType(2);
                    warningEntity.setContent("Hàng hóa " + s.getProductCode() + " đang dưới mức " + WarningService.warningQuantity + " " + s.getUom() + ". Vui lòng kiểm tra và xử lý.");
                    warningEntity.setStatus(0);
                    warningRepository.save(warningEntity);
                    DashboardWarningDTO dto = new DashboardWarningDTO();
                    dto.setWarningCode(warningEntity.getWarningCode());
                    dto.setWarningTime(warningEntity.getCreatedAt().atZone(ZoneId.of("Asia/Ho_Chi_Minh")).toLocalDateTime().toString());
                    dto.setMessage(warningEntity.getContent());
                    dto.setType(warningEntity.getWarningType());
                    dto.setIsRead(warningEntity.getIsRead());
                    result.add(new Gson().toJson(dto));
                }
            }
        }
        return result;
    }
//    @Scheduled(fixedDelay = 5)
    public List<String> getExpirationWarning(){
        List<String> result = new ArrayList<>();
        if (!expirationWarning) return result;
        StockAtDashboardDTO stockAtDashboardDTO = new StockAtDashboardDTO();
        PageFilterInput<StockAtDashboardDTO> input = new PageFilterInput<>();
        input.setFilter(stockAtDashboardDTO);
        if (duration != 0) {
            input.getFilter().setExpiredDate2(Utils.startOfDay(Instant.now()).plus(Duration.ofDays( duration * durationType )));
        } else {
            input.getFilter().setExpiredDate2(Utils.startOfDay(Instant.now()));
        }
        Page<StockAtDashboardDTO> page = stockCustomRepositorty.getStockForDashboard(input, Pageable.unpaged());
        for (StockAtDashboardDTO s : page.getContent()) {
            if (s.getExpiredDate() != null && s.getExpiredDate().isAfter(Utils.endOfDay(Instant.now())) && soonExpirationWarning) {
                WarningEntity warningEntity = new WarningEntity();
                warningEntity.setWarningCode(
                    "CB" +
                    String.format(
                        "%07d",
                        (warningRepository.count() > 0 ? warningRepository.findTopByOrderByIdDesc().getId() : 0) + 1
                    ));
                warningEntity.setWarningType(1);
                warningEntity.setContent(s.getGrnCode() + " Hàng hóa " + s.getProductCode() + " sắp hết hạn vào ngày " + Utils.instantToLocalDate(s.getExpiredDate()) + ". Vui lòng kiểm tra và xử lý.");
                warningEntity.setStatus(0);
                warningRepository.save(warningEntity);
                DashboardWarningDTO dto = new DashboardWarningDTO();
                dto.setWarningCode(warningEntity.getWarningCode());
                dto.setWarningTime(warningEntity.getCreatedAt().atZone(ZoneId.of("Asia/Ho_Chi_Minh")).toLocalDateTime().toString());
                dto.setMessage(warningEntity.getContent());
                dto.setType(warningEntity.getWarningType());
                dto.setIsRead(warningEntity.getIsRead());
                result.add(new Gson().toJson(dto));
            }
            if (s.getExpiredDate() != null && !s.getExpiredDate().isAfter(Utils.endOfDay(Instant.now())) && expirationWarning){
                WarningEntity warningEntity = new WarningEntity();
                warningEntity.setWarningCode(
                    "CB" +
                        String.format(
                            "%07d",
                            (warningRepository.count() > 0 ? warningRepository.findTopByOrderByIdDesc().getId() : 0) + 1
                        ));
                warningEntity.setWarningType(1);
                warningEntity.setContent(s.getGrnCode() + " Hàng hóa " + s.getProductCode() + " đã quá hạn vào ngày " + Utils.instantToLocalDate(s.getExpiredDate()) + ". Vui lòng kiểm tra và xử lý.");
                warningEntity.setStatus(0);
                warningRepository.save(warningEntity);
                DashboardWarningDTO dto = new DashboardWarningDTO();
                dto.setWarningCode(warningEntity.getWarningCode());
                dto.setWarningTime(warningEntity.getCreatedAt().atZone(ZoneId.of("Asia/Ho_Chi_Minh")).toLocalDateTime().toString());
                dto.setMessage(warningEntity.getContent());
                dto.setType(warningEntity.getWarningType());
                dto.setIsRead(warningEntity.getIsRead());
                result.add(new Gson().toJson(dto));
            }
        }
        return result;
    }
    @Scheduled(cron = "0 0 0 * * ?")
    public List<String> getWarningForDashboard(){
        List<String> result = new ArrayList<>();
        List<String> expirationWarningList = getExpirationWarning();
        List<String> inventoryWarningList = getInventoryWarning();
        if (systemWarning) {
            result.addAll(expirationWarningList);
            result.addAll(inventoryWarningList);
        }
        if (emailWarning) {
            expirationWarningList.forEach(item -> {
                sendWarningMail(item,"Cảnh báo NVL hết hạn", emailList);
            });
            inventoryWarningList.forEach(item -> {
                sendWarningMail(item, "Cảnh báo tồn kho NVL", emailList);
            });
        }
        if (result.isEmpty()) {
            result.add("");
        }
        System.err.println(result.size());
        return result;
    }
    public PageResponse<List<WarningDTO>> getWarningList(PageFilterInput<WarningDTO> input) {
        Pageable pageable = input.getPageSize() == 0
            ? Pageable.unpaged()
            : PageRequest.of(input.getPageIndex(), input.getPageSize());
        Page<WarningDTO> page = warningRepository.getAll(input, pageable);
        return new PageResponse<List<WarningDTO>>().data(page.getContent()).dataCount(page.getTotalElements()).success();
    }
    public CommonResponse readWarning(Integer id) {
        WarningEntity warningEntity = warningRepository.findById(id).orElse(null);
        if (warningEntity == null) throw new CustomException(HttpStatus.NOT_FOUND,"record.notfound");
        warningEntity.setIsRead(true);
        warningEntity.setStatus(2);
        warningRepository.save(warningEntity);
        return new CommonResponse().success();
    }
    public CommonResponse configWarning(WarningConfigurationInfoDTO warningConfigurationInfoDTO) {
        WarningService.emailWarning = warningConfigurationInfoDTO.getEmailWarning();
        WarningService.systemWarning = warningConfigurationInfoDTO.getSystemWarning();
        WarningService.inventoryWarning = warningConfigurationInfoDTO.getInventoryWarning();
        WarningService.expirationWarning = warningConfigurationInfoDTO.getExpirationWarning();
        WarningService.soonExpirationWarning = warningConfigurationInfoDTO.getSoonExpirationWarning();
        WarningService.lessThanMinQuantityInventoryWarning = warningConfigurationInfoDTO.getLessThanMinQuantityInventoryWarning();
        WarningService.lessThanDefiniteQuantityInventoryWarning = warningConfigurationInfoDTO.getLessThanDefiniteQuantityInventoryWarning();
        WarningService.warningQuantity = warningConfigurationInfoDTO.getWarningQuantity();
        WarningService.duration = warningConfigurationInfoDTO.getDuration();
        WarningService.durationType = warningConfigurationInfoDTO.getDurationType();
        return new CommonResponse();
    }
    public void sendWarningMail(String content, String subject, List<String> emailList){
        DataMailDTO dataMail = new DataMailDTO();
        String[] t = new String[emailList.size()];
        t = emailList.toArray(t);
        dataMail.setTo(t);
        dataMail.setSubject(subject);
        Map<String, Object> props = new HashMap<>();
        props.put("content", content);
        dataMail.setProps(props);
        String[] cc = new String[emailList.size()];
        cc = emailList.toArray(cc);
        dataMail.setCc(cc);
        dataMail.setContent(content);
        mailConfig.loginAndSendNotification(dataMail);
    }

    public PageResponse<List<WarningDTO>> getWarningListNow(PageFilterInput<WarningDTO> input) {
        Pageable pageable = input.getPageSize() == 0
            ? Pageable.unpaged()
            : PageRequest.of(input.getPageIndex(), input.getPageSize());

        QWarningEntity qWarningEntity = QWarningEntity.warningEntity;
        JPAQuery<WarningDTO> query = new JPAQueryFactory(entityManager)
            .select(
                new QWarningDTO(
                    qWarningEntity.id,
                    qWarningEntity.warningCode,
                    qWarningEntity.content,
                    qWarningEntity.warningType,
                    qWarningEntity.status,
                    qWarningEntity.isRead,
                    qWarningEntity.createdAt
                )
            )
            .from(qWarningEntity);

        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(qWarningEntity.isActive.isTrue());

        LocalDate today = LocalDate.now();
        ZoneId zone = ZoneId.systemDefault();

        Instant startOfDay = today.atStartOfDay(zone).toInstant();
        Instant endOfDay = today.plusDays(1).atStartOfDay(zone).toInstant();

        booleanBuilder.and(qWarningEntity.createdAt.between(startOfDay, endOfDay));

        query.where(booleanBuilder);

        if (pageable.isPaged()) {
            query.offset(pageable.getOffset());
            query.limit(pageable.getPageSize());
        }

        List<WarningDTO> warnings = query.fetch();
        long total = query.fetchCount();

        return new PageResponse<List<WarningDTO>>()
            .data(warnings)
            .dataCount(total)
            .success();

    }

    public ResponseEntity<?> billQuantity(BillQuantityDTO dto) {
        BillQuantityDTO result = new BillQuantityDTO();

        Integer grnPoQuantity = grnRepository.countGrnPo(dto.getStartAt(), dto.getEndAt());
        Integer grnTpQuantity = grnRepository.countGrnTp(dto.getStartAt(), dto.getEndAt());
        Integer grnOtherQuantity = grnRepository.countGrnOther(dto.getStartAt(), dto.getEndAt());
        Integer gdnNvlQuantity = gdnRepository.countGDNNvl(dto.getStartAt(), dto.getEndAt());
        Integer gdnOtherQuantity = gdnRepository.countGDNOther(dto.getStartAt(), dto.getEndAt());
        Integer auditQuantity = inventoryFormRepository.countAudit();

        result.setAuditQuantity(auditQuantity);
        result.setGrnPoQuantity(grnPoQuantity);
        result.setGrnTpPoQuantity(grnTpQuantity);
        result.setGrnOtherQuantity(grnOtherQuantity);
        result.setGdnNvlQuantity(gdnNvlQuantity);
        result.setGdnOtherQuantity(gdnOtherQuantity);
        result.setAuditQuantity(auditQuantity);

        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().isOk(true).message("Thành công").data(result));
    }
}
