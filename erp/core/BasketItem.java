package erp.core;

import java.io.Serializable;
import java.util.Locale;

/**
 * One line of a basket: a product supplied by the basket's company and the
 * quantity the client intends to buy. The prices shown are always the company's
 * current selling price; they are only fixed when the basket is checked out.
 */
public class BasketItem implements Serializable {

    @java.io.Serial
    private static final long serialVersionUID = 202608261200L;

    private final SuppliedProduct _supplied;
    private int _quantity;

    /**
     * Class constructor.
     * 
     * @param supplied the company's supply entry for the product.
     * @param quantity the initial quantity of the item.
     */
    public BasketItem(SuppliedProduct supplied, int quantity) {
        _supplied = supplied;
        _quantity = quantity;
    }

    /**
     * Getter for the company's supply entry of this item.
     * 
     * @return the supplied product.
     */
    SuppliedProduct getSupplied() {
        return _supplied;
    }

    /**
     * Getter for the product of this item.
     * 
     * @return the product.
     */
    Product getProduct() {
        return _supplied.getProduct();
    }

    /**
     * Getter for the item quantity.
     * 
     * @return the quantity.
     */
    int getQuantity() {
        return _quantity;
    }

    /**
     * Updates the item quantity by adding the given delta.
     * 
     * @param q the quantity delta to add (may be positive or negative).
     * @return the updated quantity.
     */
    int update(int q) {
        _quantity += q;
        return _quantity;
    }

    /**
     * Checks whether the company still has enough units for this item.
     * 
     * Used at checkout, since the basket never reserves inventory.
     * @return true if the company has at least the quantity in the basket.
     */
    boolean hasEnoughStock() {
        return _quantity <= _supplied.getUnits();
    }

    /**
     * Current selling price of the product at the basket's company.
     * 
     * @return the unit price (already rounded by SuppliedProduct).
     */
    double getUnitPrice() {
        return _supplied.price();
    }

    /**
     * Computes the total cost of this item (unit price multiplied by quantity).
     * 
     * @return the total cost of the item.
     */
    double getCost() {
        return getUnitPrice() * _quantity;
    }

    /**
     * Returns a string representation of the item formatted as:
     * 
     * id - name - quantity - unit price - cost.
     * @return the formatted string representation of the basket item.
     */
    @Override
    public String toString() {
        Product p = getProduct();
        return p.getId() + " - " + p.getName() + " - " + _quantity + " - "
                + String.format(Locale.US, "%.2f", getUnitPrice()) + " - "
                + String.format(Locale.US, "%.2f", getCost());
    }
}
