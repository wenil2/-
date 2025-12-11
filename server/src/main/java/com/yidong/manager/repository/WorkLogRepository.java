package com.yidong.manager.repository;

import com.yidong.manager.entity.WorkLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface WorkLogRepository extends JpaRepository<WorkLog, Integer> {

    Optional<WorkLog> findByUserIdAndWorkDate(Integer userId, LocalDate workDate);
    long countByWorkDate(LocalDate workDate);
    long countByUserIdAndWorkDate(Integer userId, LocalDate workDate);

    @Query("SELECT DISTINCT wl FROM WorkLog wl JOIN FETCH wl.user u LEFT JOIN FETCH wl.entries e " +
            "WHERE (:userId IS NULL OR u.id = :userId) " +
            "AND (:phone IS NULL OR u.phone = :phone) " +
            "AND (:dateFrom IS NULL OR wl.workDate >= :dateFrom) " +
            "AND (:dateTo IS NULL OR wl.workDate <= :dateTo) " +
            "AND (:locationKeyword IS NULL OR LOWER(e.locationLabel) LIKE LOWER(CONCAT('%', :locationKeyword, '%')))")
    Page<WorkLog> search(@Param("userId") Integer userId,
                         @Param("phone") String phone,
                         @Param("dateFrom") LocalDate dateFrom,
                         @Param("dateTo") LocalDate dateTo,
                         @Param("locationKeyword") String locationKeyword,
                         Pageable pageable);
}
