package erp.core.exception;
 
// Thrown when there is no purchase with the given id
public class UnknownPurchaseException extends Exception {
 
    @java.io.Serial
    private static final long serialVersionUID = 202608261200L;
 
    private final int _id;
 
    /**
     * Class constructor.
     * 
     * @param id the unknown purchase id.
     */
    public UnknownPurchaseException(int id) {
        super("Compra desconhecida: " + id);
        _id = id;
    }
 
    /**
     * Getter for the unknown id.
     * 
     * @return the id.
     */
    public int getId() {
        return _id;
    }
}
 