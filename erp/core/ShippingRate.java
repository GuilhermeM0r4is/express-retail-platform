package erp.core;

import java.io.Serializable;
import java.util.List;

/**
 * A shipping modality (NORMAL, EXPRESSO, ...): the name of a service level, with
 * a fee and a transport time. The values come from the import file (RATE lines)
 * and never from the code, so a new modality needs no code changes.
 */
public class ShippingRate implements Serializable {

    @java.io.Serial
    private static final long serialVersionUID = 202608261200L;

    private final String _modality;
    private final int _cost;
    private final int _shippingTime;

    /**
     * Class constructor.
     * 
     * @param modality the name of the modality (e.g. NORMAL).
     * @param cost the shipping fee, in euros.
     * @param shippingTime the transport time, in days.
     */
    ShippingRate(String modality, int cost, int shippingTime) {
        _modality = modality;
        _cost = cost;
        _shippingTime = shippingTime;
    }

    /**
     * Getter for the modality name.
     * 
     * @return the modality name.
     */
    public String getModality() {
        return _modality;
    }

    /**
     * Getter for the shipping fee.
     * 
     * @return the fee, in euros.
     */
    int getCost() {
        return _cost;
    }

    /**
     * Getter for the transport time.
     * 
     * @return the transport time, in days.
     */
    int getShippingTime() {
        return _shippingTime;
    }

    /**
     * Builds the transport description used by baskets and orders: the modality
     * followed by the keys of the services, in the reverse order in which they
     * were added (e.g. EXPRESSO+EMBRULHO+CARTAO_OFERTA).
     *
     * @param services the services, in the order they were added.
     * @return the transport description.
     */
    String describe(List<ExtraService> services) {
        StringBuilder sb = new StringBuilder(_modality);
        for (int i = services.size() - 1; i >= 0; i--) {
            sb.append('+').append(services.get(i).getName());
        }
        return sb.toString();
    }

    /**
     * Returns the modality name.
     * 
     * @return the modality name.
     */
    @Override
    public String toString() {
        return _modality;
    }
}
