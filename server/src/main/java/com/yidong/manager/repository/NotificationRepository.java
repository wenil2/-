package com.yidong.manager.repository;

import com.yidong.manager.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Integer> {
    List<Notification> findByRecipientIdOrderByCreatedAtDesc(Integer recipientId);
    long countByReadFlag(boolean readFlag);
    long countByRecipientIdAndReadFlag(Integer recipientId, boolean readFlag);
}
