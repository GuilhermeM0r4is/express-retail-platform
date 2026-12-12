package erp.core;

import java.io.Serializable;

/**
 * Using one of the drawing patterns we can easily create the whole notification system for it to be
 * edited in the future, adding new sub-notifications and assuring easy connection to the client system
 * Strategy: The client can deliver the notification to its given current strategy;
 * Observer: Erp can track System -> Client, showing notifications for any delivery event.
 */
public class Notification implements Serializable {

    @java.io.Serial
    private static final long serialVersionUID = 202608261200L;

    private final String _message;

    /**
     * Builds a notification, assuring the correct message is displayed.
     * @param order An order associated to the event;
     * @param today true if the delivery is today (ENTREGUE), false if it's tomorrow (ENTREGA_AMANHA)
     */
    public Notification(Order order, boolean today) {
        String delivery = today ? "ENTREGUE" : "ENTREGA_AMANHA";
        _message = delivery + ": " + order.toString();
    }

    @Override
    public String toString() {
        return _message;
    }
}
