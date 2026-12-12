package erp.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Implements the Default Notification that a client can have, assures the destructive logic
 * of how a notification can only be shown once
 */
public class DefaultNotificationDelivery implements NotificationDelivery {

    @java.io.Serial
    private static final long serialVersionUID = 202608261200L;

    private final List<Notification> _notifications = new ArrayList<>();

    @Override
    public void deliver(Notification notification) {
        _notifications.add(notification);
    }

    @Override
    public List<Notification> getAndClearNotifications() {
        List<Notification> copy = new ArrayList<>(_notifications);
        _notifications.clear();
        return copy;
    }
}
