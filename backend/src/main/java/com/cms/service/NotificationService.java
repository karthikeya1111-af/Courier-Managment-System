package com.cms.service;

import com.cms.dto.response.NotificationResponse;
import com.cms.entity.Notification;

import java.util.List;

public interface NotificationService {
    Notification create(Long userId, String message, String type);
    List<NotificationResponse> getForUser(String username);
    void markAllAsRead(String username);
}
