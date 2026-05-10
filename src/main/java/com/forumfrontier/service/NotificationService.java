package com.forumfrontier.service;

import com.forumfrontier.model.*;
import com.forumfrontier.model.Thread;
import com.forumfrontier.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {

    @Autowired private NotificationRepository notificationRepository;
    @Autowired private SimpMessagingTemplate messagingTemplate;

    @Async
    public void notifyNewReply(Post post) {
        User threadAuthor = post.getThread().getAuthor();
        if (threadAuthor.getId().equals(post.getAuthor().getId())) return;

        Notification notification = new Notification();
        notification.setUser(threadAuthor);
        notification.setTitle("New Reply");
        notification.setMessage(post.getAuthor().getUsername() + " replied to your thread: " + post.getThread().getTitle());
        notification.setType(Notification.NotificationType.NEW_REPLY);
        notification.setReferenceId(post.getThread().getId());
        notification.setReferenceType("THREAD");
        notificationRepository.save(notification);
        sendWebSocketNotification(threadAuthor.getId(), notification);
    }

    @Async
    public void notifyThreadLiked(Thread thread, User liker) {
        if (thread.getAuthor().getId().equals(liker.getId())) return;

        Notification notification = new Notification();
        notification.setUser(thread.getAuthor());
        notification.setTitle("Thread Liked");
        notification.setMessage(liker.getUsername() + " liked your thread: " + thread.getTitle());
        notification.setType(Notification.NotificationType.THREAD_LIKED);
        notification.setReferenceId(thread.getId());
        notification.setReferenceType("THREAD");
        notificationRepository.save(notification);
        sendWebSocketNotification(thread.getAuthor().getId(), notification);
    }

    @Async
    public void notifyPostLiked(Post post, User liker) {
        if (post.getAuthor().getId().equals(liker.getId())) return;

        Notification notification = new Notification();
        notification.setUser(post.getAuthor());
        notification.setTitle("Post Liked");
        notification.setMessage(liker.getUsername() + " liked your post.");
        notification.setType(Notification.NotificationType.POST_LIKED);
        notification.setReferenceId(post.getId());
        notification.setReferenceType("POST");
        notificationRepository.save(notification);
        sendWebSocketNotification(post.getAuthor().getId(), notification);
    }

    @Async
    public void notifyAnswerAccepted(Post post) {
        Notification notification = new Notification();
        notification.setUser(post.getAuthor());
        notification.setTitle("Answer Accepted! 🎉");
        notification.setMessage("Your answer was marked as accepted in: " + post.getThread().getTitle());
        notification.setType(Notification.NotificationType.ANSWER_ACCEPTED);
        notification.setReferenceId(post.getThread().getId());
        notification.setReferenceType("THREAD");
        notificationRepository.save(notification);
        sendWebSocketNotification(post.getAuthor().getId(), notification);
    }

    @Async
    public void notifyNewThread(Thread thread) {
        // Notify about new announcements
        if (thread.getType() == Thread.ThreadType.ANNOUNCEMENT) {
            Notification notification = new Notification();
            notification.setUser(thread.getAuthor());
            notification.setTitle("Announcement Posted");
            notification.setMessage("New announcement: " + thread.getTitle());
            notification.setType(Notification.NotificationType.ANNOUNCEMENT);
            notification.setReferenceId(thread.getId());
            notification.setReferenceType("THREAD");
            notificationRepository.save(notification);
        }
    }

    public List<Notification> getUserNotifications(User user) {
        return notificationRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public List<Notification> getUnreadNotifications(User user) {
        return notificationRepository.findByUserAndReadFalseOrderByCreatedAtDesc(user);
    }

    public long getUnreadCount(User user) {
        return notificationRepository.countByUserAndReadFalse(user);
    }

    public void markAllAsRead(User user) {
        notificationRepository.markAllAsRead(user);
    }

    public void markAsRead(Long notificationId) {
        notificationRepository.findById(notificationId).ifPresent(n -> {
            n.setRead(true);
            notificationRepository.save(n);
        });
    }

    private void sendWebSocketNotification(Long userId, Notification notification) {
        messagingTemplate.convertAndSendToUser(
            userId.toString(),
            "/queue/notifications",
            notification
        );
    }
}
