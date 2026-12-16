package erp.core;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * An order resulting from a purchase: some of its lines, sent under one shipping
 * modality with its own extra services. Cost and delivery date depend only on
 * the abstractions ShippingRate and ExtraService, so new modalities or services
 * need no changes here.
 */
public class Order implements Serializable {

    @java.io.Serial
    private static final long serialVersionUID = 202608261200L;

    /** Processing fee charged when the items are worth up to this value. */
    private static final double FREE_PROCESSING_THRESHOLD = 50;
    private static final int PROCESSING_FEE = 5;

    private final int _purchaseId;
    private final List<OrderItem> _items;
    private final ShippingRate _modality;
    private final List<ExtraService> _services;
    private final int _deliveryDate;
    private boolean _delivered = false;

    /**
     * Class constructor. The delivery date is computed once, here.
     *
     * @param purchaseId the id of the purchase this order belongs to.
     * @param purchaseDate the date of the purchase.
     * @param items the lines of this order.
     * @param modality the shipping modality.
     * @param services the extra services, in the order they were added.
     */
    Order(int purchaseId, int purchaseDate, List<OrderItem> items,
          ShippingRate modality, List<ExtraService> services) {
        _purchaseId = purchaseId;
        _items = new ArrayList<>(items);
        _items.sort(Comparator.comparingInt(OrderItem::getProductId));
        _modality = modality;
        _services = new ArrayList<>(services);    // each order keeps its own services
        _deliveryDate = purchaseDate + getBaseDeliveryTime()
                + _modality.getShippingTime() + getServicesTime();
    }

    /**
     * The base delivery time of the order: the largest among its products.
     * 
     * @return the base delivery time, in days.
     */
    int getBaseDeliveryTime() {
        int max = 0;
        for (OrderItem item : _items) {
            max = Math.max(max, item.getBaseDeliveryTime());
        }
        return max;
    }

    /**
     * Total extra time added by the services.
     * 
     * @return the extra time, in days.
     */
    private int getServicesTime() {
        int total = 0;
        for (ExtraService service : _services) {
            total += service.getProcessingTime();
        }
        return total;
    }

    /**
     * Sum of the costs of the lines of this order.
     * 
     * @return the items cost.
     */
    double getItemsCost() {
        double total = 0;
        for (OrderItem item : _items) {
            total += item.getCost();
        }
        return total;
    }

    /**
     * Processing cost: 5 euros, or zero if the items are worth more than 50 euros.
     * 
     * @return the processing cost.
     */
    int getProcessingCost() {
        return getItemsCost() > FREE_PROCESSING_THRESHOLD ? 0 : PROCESSING_FEE;
    }

    /**
     * Cost of the order: processing, plus shipping, plus every extra service.
     * 
     * @return the cost of the order.
     */
    double getCost() {
        int total = getProcessingCost() + _modality.getCost();
        for (ExtraService service : _services) {
            total += service.getCost();
        }
        return total;
    }

    /**
     * Getter for the expected delivery date.
     * 
     * @return the expected delivery date.
     */
    public int getDeliveryDate() {
        return _deliveryDate;
    }

    /**
     * Whether the order has already been delivered.
     * 
     * @return true if delivered.
     */
    public boolean isDelivered() {
        return _delivered;
    }

    /**
     * Id of the product in the first line, used to break ties when sorting orders.
     * 
     * @return the first product id.
     */
    int getFirstProductId() {
        return _items.get(0).getProductId();
    }

    /**
     * Header of the order: idCompra - transporte - data prevista - custo.
     * 
     * @return the header.
     */
    private String header() {
        return _purchaseId + " - " + _modality.describe(_services) + " - " + _deliveryDate
                + " - " + String.format(Locale.US, "%.2f", getCost());
    }

    /**
     * Short format, also used by the notifications:
     * idCompra - transporte - data prevista - custo - ids dos produtos.
     * 
     * @return the short representation of the order.
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(header());
        for (OrderItem item : _items) {
            sb.append(" - ").append(item.getProductId());
        }
        return sb.toString();
    }

    /**
     * Detailed format: the header followed by one indented line per product.
     * 
     * @return the detailed representation of the order.
     */
    String toDetailedString() {
        StringBuilder sb = new StringBuilder(header());
        for (OrderItem item : _items) {
            sb.append("\n  ").append(item);
        }
        return sb.toString();
    }

    /**
     * Checks if the delivery generates a notification in currentDate.
     * 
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
