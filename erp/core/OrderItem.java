package erp.core;

import java.io.Serializable;
import java.util.Locale;

// Deleted old PurchaseLine and now OrderItem substitutes it
/**
 * A line of an order: a product, a quantity and the unit price fixed when the
 * basket was checked out. Later changes to prices never affect it.
 */
class OrderItem implements Serializable {

    @java.io.Serial
    private static final long serialVersionUID = 202608261200L;

    private final Product _product;
    private final int _quantity;
    private final double _price;

    /**
     * Class constructor.
     * 
     * @param product the purchased product.
     * @param quantity the number of units purchased.
     * @param price the unit price fixed at checkout.
     */
    OrderItem(Product product, int quantity, double price) {
        _product = product;
        _quantity = quantity;
        _price = price;
    }

    /**
     * Getter for the purchased product
     * .
     * @return the product.
     */
    Product getProduct() {
        return _product;
    }

    /**
     * Getter for the product id, used to sort lines and orders.
     * 
     * @return the product id.
     */
    int getProductId() {
        return _product.getId();
    }

    /**
     * Getter for the quantity.
     * 
     * @return the quantity.
     */
    int getQuantity() {
        return _quantity;
    }

    /**
     * Getter for the unit price fixed at checkout.
     * 
     * @return the unit price.
     */
    double getPrice() {
        return _price;
    }

    /**
     * Base delivery time of the product of this line.
     * 
     * @return the base delivery time, in days.
     */
    int getBaseDeliveryTime() {
        return _product.getBaseDeliveryTime();
    }

    /**
     * Cost of the line (unit price times quantity).
     * 
     * @return the cost of the line.
     */
    double getCost() {
        return _price * _quantity;
    }

    /**
     * Returns the line formatted as: id - name - quantity - unit price - cost.
     * 
     * @return the formatted line.
     */
    @Override
    public String toString() {
        return _product.getId() + " - " + _product.getName() + " - " + _quantity + " - "
                + String.format(Locale.US, "%.2f", _price) + " - "
                + String.format(Locale.US, "%.2f", getCost());
    }
}
