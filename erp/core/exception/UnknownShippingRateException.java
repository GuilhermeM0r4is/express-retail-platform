package erp.core.exception;
 
// Thrown when a key does not match any known entity of this kind
public class UnknownShippingRateException extends Exception {
 
    @java.io.Serial
    private static final long serialVersionUID = 202608261200L;
 
    private final String _key;
 
    /**
     * Class constructor.
     * 
     * @param key the unknown key.
     */
    public UnknownShippingRateException(String key) {
        super("Modalidade de transporte desconhecida: " + key);
        _key = key;
    }
 
    /**
     * Getter for the unknown key.
     * 
     * @return the key.
     */
    public String getKey() {
        return _key;
    }
}
 