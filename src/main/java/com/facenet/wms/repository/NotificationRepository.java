package com.facenet.wms.repository;

import com.facenet.wms.domain.NotificationEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificationRepository extends JpaRepository<NotificationEntity, Integer> {
    @Query("SELECT n FROM NotificationEntity n WHERE n.isActive = true ORDER BY n.isRead, n.createdAt DESC")
    List<NotificationEntity> findAll();

//    @Query("SELECT n FROM NotificationEntity n WHERE n.type = :type AND n.isActive = true ORDER BY n.isRead, n.createdAt DESC")
//    List<NotificationEntity> findAllByTypeAndIsActive(@Param("type") Integer type);

    @Query("SELECT n FROM NotificationEntity n WHERE n.isActive = true AND n.isRead = :status")
    List<NotificationEntity> findAllByStatus(@Param("status") Boolean status);

    NotificationEntity findByIdAndIsActiveTrue(Integer id);

    @Query("SELECT n FROM NotificationEntity n WHERE n.id <= :first AND n.isActive = true ORDER BY n.isRead, n.createdAt DESC")
    List<NotificationEntity> findAllByIdSmallerThanFirst(@Param("first") Integer first);

    List<NotificationEntity> findAllByIdLessThanAndReceiverAndIsActiveTrueOrderByCreatedAtDesc(Integer id, String receiver);


    List<NotificationEntity> findAllByReceiverIgnoreCaseAndIsActiveTrueOrderByCreatedAtDesc(String receiver);

    List<NotificationEntity> findAllByReceiverAndIsActiveIsTrueOrderByCreatedAtDesc(String receiver);

    @Query(value = "select * from wms_notification n where n.is_active = true and n.is_read = true and n.created_at <= date(DATE_ADD(CURDATE() , INTERVAL -7 DAY))", nativeQuery = true)
    List<NotificationEntity> getOldNotificationList();
}
