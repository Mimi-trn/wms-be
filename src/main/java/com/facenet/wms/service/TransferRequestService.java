package com.facenet.wms.service;

import com.facenet.wms.domain.*;
import com.facenet.wms.repository.*;
import com.facenet.wms.repository.custom.StockCustomRepositorty;
import com.facenet.wms.repository.custom.TransferRequestRepositoryCustom;
import com.facenet.wms.service.dto.*;
import com.facenet.wms.service.dto.request.PageFilterInput;
import com.facenet.wms.service.dto.request.TransferRequestRequest;
import com.facenet.wms.service.dto.response.CommonResponse;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQuery;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TransferRequestService {

    private final TransferRequestRepository transferRequestRepository;

    private final StockCustomRepositorty stockCustomRepositorty;
    private final StockLocationRepository stockLocationRepository;

    private final ItemTransferRepository itemTransferRepository;
    private final ItemTransferService itemTransferService;
    private final LocationItemTransferRepository locationItemTransferRepository;
    private final WtrRepository wtrRepository;

    @Autowired
    private EntityManager entityManager;

    private final TransferRequestRepositoryCustom transferRequestRepositoryCustom;

    @Transactional
    public ResponseEntity<?> create(TransferRequestRequest transferRequestRequest) {
        if (!transferRequestRequest.isValid()) {
            return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new CommonResponse<>().isOk(false).message("Item list, from warehouse code, to warehouse code cannot be empty"));
        }

        TransferRequestDTO transferRequestDTO = transferRequestRequest.getTransferRequestDTO();
        String transferRequestCode =
            "YCCK-FCIM-" +
            String.format(
                "%07d",
                (transferRequestRepository.count() > 0 ? transferRequestRepository.findTopByOrderByIdDesc().getId() : 0) + 1
            );

        itemTransferService.createListItemTransfer(transferRequestCode, transferRequestRequest.getItems());
        transferRequestRepository.save(
            new TransferRequestEntity(
                transferRequestDTO.getFromWarehouseCode(),
                transferRequestDTO.getToWarehouseCode(),
                transferRequestDTO.getTransferDate(),
                transferRequestDTO.getReceivedDate(),
                transferRequestDTO.getSender(),
                transferRequestDTO.getReceiver(),
                transferRequestDTO.getNote(),
                transferRequestDTO.getWtrTypeId(),
                transferRequestCode,
                transferRequestDTO.getCreatedBy(),
                1
            )
        );
        return ResponseEntity.status(HttpStatus.OK).body(new CommonResponse<>().success("Thêm mới yêu cầu chuyển kho thành công"));
    }

    @Transactional
    public Page<TransferRequestDTO> getAllTransferRequest(PageFilterInput<TransferRequestFilterDTO> input) {
        return transferRequestRepositoryCustom.getAllTransferRequests(input, input.getPageable());
    }

    @Transactional
    public ResponseEntity<CommonResponse> getTransferRequestDetail(String transferRequestCode) {
        // lấy transfer request theo mã
        QTransferRequestEntity qTransferRequestEntity = QTransferRequestEntity.transferRequestEntity;
        JPAQuery<TransferRequestDTO> query = new JPAQuery<>(entityManager);
        query
            .select(
                new QTransferRequestDTO(
                    qTransferRequestEntity.id,
                    qTransferRequestEntity.isActive,
                    qTransferRequestEntity.createdBy,
                    qTransferRequestEntity.createdAt,
                    qTransferRequestEntity.updatedBy,
                    qTransferRequestEntity.updatedAt,
                    qTransferRequestEntity.transferRequestCode,
                    qTransferRequestEntity.fromWarehouseCode,
                    qTransferRequestEntity.toWarehouseCode,
                    qTransferRequestEntity.sender,
                    qTransferRequestEntity.receiver,
                    qTransferRequestEntity.note,
                    qTransferRequestEntity.wtrType,
                    qTransferRequestEntity.wtrTypeId,
                    qTransferRequestEntity.transferDate,
                    qTransferRequestEntity.receiveDate,
                    qTransferRequestEntity.status
                )
            )
            .from(qTransferRequestEntity);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder
            .and(qTransferRequestEntity.transferRequestCode.eq(transferRequestCode))
            .and(qTransferRequestEntity.isActive.isTrue());

        TransferRequestDTO transferRequestDTO = query.where(booleanBuilder).fetchOne();

        // lấy danh sách item của ycck
        if (transferRequestDTO != null) {
            QItemTransferEntity qItemTransferEntity = QItemTransferEntity.itemTransferEntity;
            JPAQuery<ItemTransferDTO> itemQuery = new JPAQuery<>(entityManager);
            itemQuery
                .select(
                    new QItemTransferDTO(
                        qItemTransferEntity.id,
                        qItemTransferEntity.itemCode,
                        qItemTransferEntity.itemName,
                        qItemTransferEntity.fromWarehouseCode,
                        qItemTransferEntity.toWarehouseCode,
                        qItemTransferEntity.uom,
                        qItemTransferEntity.requestQuantity,
                        qItemTransferEntity.openQuantity,
                        qItemTransferEntity.transferedQuantity,
                        qItemTransferEntity.actualQuantity
                    )
                )
                .from(qItemTransferEntity);
            BooleanBuilder builder = new BooleanBuilder();
            builder.and(qItemTransferEntity.transferRequestCode.eq(transferRequestCode)).and(qItemTransferEntity.isActive.isTrue());
            transferRequestDTO.setItemTransferList(itemQuery.where(builder).fetch());
        }

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new CommonResponse().isOk(true).message("Lấy dữ liệu thành công").data(transferRequestDTO));
    }

    @Transactional
    public CommonResponse<?> rejectTransferRequest(String transferRequestCode) {
        // Lấy yêu cầu chuyển kho theo mã
        TransferRequestEntity transferRequestEntity = transferRequestRepository.findByTransferRequestCodeAndIsActiveTrue(
            transferRequestCode
        );
        if (transferRequestEntity == null) {
            return new CommonResponse<>().isOk(false).message("Yêu cầu chuyển kho không tồn tại");
        }

        // chuyển trạng thái ycck
        transferRequestEntity.setStatus(2);
        transferRequestRepository.save(transferRequestEntity);

        return new CommonResponse<>().success("Yêu cầu chuyển kho đã bị từ chối thành công");
    }
}
