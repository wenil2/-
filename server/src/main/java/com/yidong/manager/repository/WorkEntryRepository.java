package com.yidong.manager.repository;

import com.yidong.manager.entity.WorkEntry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkEntryRepository extends JpaRepository<WorkEntry, Integer> {
}
