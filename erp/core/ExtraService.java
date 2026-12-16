package erp.core;

import java.io.Serializable;

/**
 * An additional service that can be applied to an order (gift wrap, gift card, ...).
 * Each service adds a cost and an extra time to the order. Orders only see this
 * abstraction, so a new service is a new subclass (registered in ServiceCatalog)
 * and changes neither the orders nor the existing services.
 */
public abstract class ExtraService implements Serializable {

    @java.io.Serial
    private static final long serialVersionUID = 202608261200L;

    private final String _name;
    private final int _cost;
    private final int _processingTime;

    /**
     * Class constructor, used by the concrete services.
     * 
     * @param name the unique key of the service (e.g. EMBRULHO).
     * @param cost the extra cost, in euros.
     * @param processingTime the extra time, in days.
     */
    protected ExtraService(String name, int cost, int processingTime) {
        _name = name;
        _cost = cost;
        _processingTime = processingTime;
    }

    /**
     * Getter for the service key.
     * 
     * @return the key of the service.
     */
    public String getName() {
        return _name;
    }

    /**
     * Extra cost this service adds to an order. Subclasses may override it.
     * 
     * @return the extra cost, in euros.
     */
    int getCost() {
        return _cost;
    }

    /**
     * Extra time this service adds to an order. Subclasses may override it.
     * 
     * @return the extra time, in days.
     */
    int getProcessingTime() {
        return _processingTime;
    }

    /**
     * Returns the key of the service.
     * 
     * @return the key of the service.
     */
    @Override
    public String toString() {
        return _name;
    }
}
