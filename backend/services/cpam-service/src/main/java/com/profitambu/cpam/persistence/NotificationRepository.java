package com.profitambu.cpam.persistence;

import com.profitambu.cpam.domain.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByStatus(String status);
    List<Notification> findByTenantId(String tenantId);
}
