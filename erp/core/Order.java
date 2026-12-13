package erp.core;

import java.io.Serializable;

public class Order {

    @java.io.Serial
    private static final long serialVersionUID = 202608261200L;

    // TO-DO FIXME AND IMPLEMENT THE REST OF ATTRIBUTES AND METHODS

    // attributes
    private int _deliveryDate;
    private boolean _delivered = false;

    /**
     * Checks if the delivery generates a notification in currentDate
     * @param currentDate Actual system date;
     * @param client Client owner of the delivery in question;
     */
    public void checkDelivery(int currentDate, Client client) {
        if (_delivered) {
            return; // already delivered, no notification needed
        }

        if (currentDate == _deliveryDate - 1) {
            client.notify(new Notification(this, false)); // ENTREGA_AMANHA
        }
        else if (currentDate >= _deliveryDate) {
            _delivered = true;
            client.notify(new Notification(this, true)); // ENTREGUE
        }
    }
}
