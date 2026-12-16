package erp.core.exception;

/** Exemplares insuficientes do produto. */
public class InsufficientInventoryException extends Exception {

    @java.io.Serial
    private static final long serialVersionUID = 202608261200L;

    private final int _productId;

    /**
     * Class constructor.
     * @param productId the id of the product.
     */
    public InsufficientInventoryException(int productId) {
        super("Exemplares insuficientes do produto: " + productId);
        _productId = productId;
    }

    /**
     * Getter for the product id.
     * @return the product id.
     */
    public int getProductId() {
        return _productId;
    }
}
