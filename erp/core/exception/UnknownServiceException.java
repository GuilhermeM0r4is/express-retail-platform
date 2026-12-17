package erp.core.exception;
 
// Thrown when a key does not match any known entity of this kind
public class UnknownServiceException extends Exception {
 
    @java.io.Serial
    private static final long serialVersionUID = 202608261200L;
 
    private final String _key;
 
    /**
     * Class constructor.
     * 
     * @param key the unknown key.
     */
    public UnknownServiceException(String key) {
        super("Serviço adicional desconhecido: " + key);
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
 