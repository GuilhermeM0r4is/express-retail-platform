package erp.core;

import java.io.Serializable;
import java.util.List;

/**
 * The interface of the Strategy pattern for Notifications, it's the
 * base role for any mechanism of sending notifications
 */
public interface NotificationDelivery extends Serializable {

    // delivers a notification given
    void deliver(Notification notification);

    // notifications can only be shown once, then a client has no notifications
    List<Notification> getAndClearNotifications();
}
