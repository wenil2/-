package com.yidong.manager.repository;

import com.yidong.manager.entity.Location;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LocationRepository extends JpaRepository<Location, Integer> {

    List<Location> findByParentIdAndActiveTrue(Integer parentId);

    List<Location> findByActiveTrueOrderByDisplayOrderAsc();

    @Query("SELECT l FROM Location l WHERE l.active = true AND LOWER(l.name) LIKE LOWER(CONCAT('%', :keyword, '%')) ORDER BY l.displayOrder")
    List<Location> searchByKeyword(@Param("keyword") String keyword);

    List<Location> findByLevelAndActiveTrue(String level);
}
