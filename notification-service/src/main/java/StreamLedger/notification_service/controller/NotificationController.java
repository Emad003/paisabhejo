package StreamLedger.notification_service.controller;

import StreamLedger.notification_service.entity.Notification;
import StreamLedger.notification_service.repository.NotificationRepository;
import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationRepository notifications;

    public NotificationController(NotificationRepository notifications) {
        this.notifications = notifications;
    }

    @GetMapping
    public List<Notification> mine(@AuthenticationPrincipal Jwt jwt) {
        return notifications.findTop10ByUserIdOrderByIdDesc(Long.valueOf(jwt.getSubject()));
    }
}