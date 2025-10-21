package com.childenglish.service;

import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class NotificationService {

    /**
     * 发送学习提醒
     */
    public void sendLearningReminder(Long userId, String message) {
        // 模拟发送通知
        System.out.println("发送学习提醒给用户 " + userId + ": " + message);
    }

    /**
     * 发送进度通知给家长
     */
    public void sendProgressToParent(Long parentId, Long childId, String progress) {
        String message = String.format("您的孩子完成了学习任务，进度: %s", progress);
        sendLearningReminder(parentId, message);
    }

    /**
     * 发送系统通知
     */
    public void sendSystemNotification(Long userId, String title, String content) {
        // 模拟系统通知
        System.out.println("发送系统通知给用户 " + userId + ": " + title + " - " + content);
    }
}