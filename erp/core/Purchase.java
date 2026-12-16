package erp.core;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * The system keeps a record of all purchases. Each purchase is identified by a
 * purchase number, which is assigned automatically and incrementally. A purchase is
 * always made by a single customer from a single company on a specific date, and
 * is made of one or more orders.
 */
public class Purchase implements Serializable {

    @java.io.Serial
    private static final long serialVersionUID = 202608261200L;

    /** Orders by expected delivery date, then by the first product id. */
    private static final Comparator<Order> DISPLAY_ORDER =
            Comparator.comparingInt(Order::getDeliveryDate)
                      .thenComparingInt(Order::getFirstProductId);

    private final int _id;
    private final int _date;
    private final Client _client;
    private final Company _company;
    private final List<Order> _orders;

    /**
     * Class constructor.
     *
     * @param id the purchase id;
     * @param date the date of the purchase;
     * @param client the client that made the purchase;
     * @param company the purchase's company;
     * @param orders the orders the purchase was split into;
     */
    Purchase(int id, int date, Client client, Company company, List<Order> orders) {
        _id = id;
        _date = date;
        _client = client;
        _company = company;
        _orders = new ArrayList<>(orders);
        _orders.sort(DISPLAY_ORDER);
    }

    /**
     * Getter for the purchase id.
     * 
     * @return the id;
     */
    public int getId() {
        return _id;
    }

    /**
     * Getter for the purchase date.
     * 
     * @return the date;
     */
    public int getDate() {
        return _date;
    }

    /**
     * Getter for the client that made the purchase.
     * 
     * @return the client;
     */
    public Client getClient() {
        return _client;
    }

    /**
     * Getter for the purchase's company.
     * 
     * @return the company;
     */
    public Company getCompany() {
        return _company;
    }

    /**
     * Total cost of the items, over all orders.
     * 
     * @return the items cost.
     */
    public double getItemsCost() {
        double total = 0;
        for (Order order : _orders) {
            total += order.getItemsCost();
        }
        return total;
    }

    /**
     * Total cost of the orders (processing, shipping and services).
     * 
     * @return the orders cost.
     */
    public double getOrdersCost() {
        double total = 0;
        for (Order order : _orders) {
            total += order.getCost();
        }
        return total;
    }

    /**
     * Total cost of the purchase (items plus orders).
     * 
     * @return the total cost of the purchase.
     */
    public double getTotalCost() {
        return getItemsCost() + getOrdersCost();
    }

    /**
     * Short format:
     * id - email - idEmpresa - data - total itens - custo encomendas - custo total.
     * 
     * @return the formatted string representation of the purchase.
     */
    @Override
    public String toString() {
        return _id + " - " + _client.getEmail() + " - " + _company.getId() + " - " + _date
                + " - " + String.format(Locale.US, "%.2f", getItemsCost())
                + " - " + String.format(Locale.US, "%.2f", getOrdersCost())
                + " - " + String.format(Locale.US, "%.2f", getTotalCost());
    }

    /**
     * Detailed format: the short format followed by every order in detail,
     * sorted by expected delivery date and then by first product id.
     * 
     * @return the detailed representation of the purchase.
     */
    String toDetailedString() {
        StringBuilder sb = new StringBuilder(toString());
        for (Order order : _orders) {
            sb.append('\n').append(order.toDetailedString());
        }
        return sb.toString();
    }

    /**
     * Checks all deliveries of this purchase.
     * 
     * @param currentDate The current date to check for delivery;
     */
    public void checkDeliveries(int currentDate) {
        for (Order order : _orders) {
            order.checkDelivery(currentDate, _client);
        }
    }
}
