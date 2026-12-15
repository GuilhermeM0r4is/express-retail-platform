package erp.core;
 
import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
 
/**
 * The system keeps a registation of all clients, they display thier identifier(email), their
 * name and total amount spent in purchases.
 */
public class Client implements Serializable {
 
    @java.io.Serial
    private static final long serialVersionUID = 202608261200L;
 
    //attributes
    private final String _name;
    private final String _email;
    private double _totalSpent = 0.0;
    private final Map<Integer, Basket> _baskets = new HashMap<>();
    private NotificationDelivery _notificationDelivery = new DefaultNotificationDelivery();
 
    /**
     * Class constructor.
     * @param name String containing the name of the client;
     * @param email String containing the id of the client;
     */
    public Client(String name, String email) {
        _name = name;
        _email = email;
    }
 
    /**
     * Getter for the clients name.
     * @return the client's name;
     */
    public String getName() {
        return _name;
    }
 
    /**
     * Getter for the client's email address.
     * @return the client's email;
     */
    public String getEmail() {
        return _email;
    }
 
    /**
     * Getter for the total amount spent by the client in purchases.
     * @return the total amount spent;
     */
    public double getTotalSpent() {
        return _totalSpent;
    }
 
    /**
     * Debits the client with the total cost of a finished purchase.
     * @param amount the amount to add to the total spent;
     */
    void addSpent(double amount) {
        _totalSpent += amount;
    }
 
    /**
     * Returns a string representation of the client formatted as:
     * email - name - totalSpent.
     * @return the formatted string representation of the client;
     */
    @Override
    public String toString() {
        return _email + " - " + _name + " - " + String.format(Locale.ROOT, "%.2f", _totalSpent);
    }
 
    /**
     * Checks whether the client already has a basket associated with the given company.
     * @param company the company to check for an existing basket;
     * @return true if a basket exists for the company, false otherwise;
     */
    boolean hasBasketFor(Company company) {
        return _baskets.containsKey(company.getId());
    }
 
    /**
     * Getter for the basket through a company.
     * @param company the basket company;
     * @return the basket from the designated company;
     */
    Basket getBasketFor(Company company) {
        return _baskets.computeIfAbsent(company.getId(), id -> new Basket(this, company));
    }
 
    /**
     * Allows changes in notification mechanism in the future.
     * @param delivery A given delivery the client has;
     */
    public void setNotificationDelivery(NotificationDelivery delivery) {
        if (delivery != null) {
            _notificationDelivery = delivery;
        }
    }
 
    /**
     * Called by ErpManager when there's a delivery event.
     * @param notification A notification to deliver;
     */
    public void notify(Notification notification) {
        _notificationDelivery.deliver(notification);
    }
 
    /**
     * Shows all notifications a client has, clearing them afterwards like intended.
     * @return A list of Notifications the client has;
     */
    public List<Notification> getNotifications() {
        return _notificationDelivery.getAndClearNotifications();
    }
}
 