package com.yidong.manager.repository;

import com.yidong.manager.entity.Project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProjectRepository extends JpaRepository<Project, Integer> {

    Optional<Project> findByProjectCode(String projectCode);

    List<Project> findByActiveTrueOrderByCreatedAtDesc();

    List<Project> findByStatusAndActiveTrue(String status);

    @Query("SELECT p FROM Project p WHERE p.active = true " +
           "AND (:status IS NULL OR p.status = :status) " +
           "AND (:keyword IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(p.projectCode) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Project> search(@Param("status") String status,
                         @Param("keyword") String keyword,
                         Pageable pageable);

    @Query("SELECT p FROM Project p WHERE p.active = true AND p.status != 'PENDING_APPROVAL' " +
           "AND LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) ORDER BY p.name")
    List<Project> searchForSelection(@Param("keyword") String keyword);
}
