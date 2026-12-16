package erp.core;

import java.io.Serializable;
import java.util.List;

/**
 * How a purchase is split into orders. A new strategy is a new subclass,
 * registered in StrategyCatalog: the basket and the orders never change.
 */
public abstract class SplitStrategy implements Serializable {

    @java.io.Serial
    private static final long serialVersionUID = 202608261200L;

    /**
     * The key of the strategy (UNICA)
     * 
     * @return the key.
     */
    public abstract String getName();

    /**
     * Splits the lines of a purchase into groups, one group per order.
     * 
     * @param items the lines of the purchase (never empty).
     * @return the groups of lines.
     */
    abstract List<List<OrderItem>> split(List<OrderItem> items);

    /**
     * Returns the key of the strategy.
     * 
     * @return the key.
     */
    @Override
    public String toString() {
        return getName();
    }
}
