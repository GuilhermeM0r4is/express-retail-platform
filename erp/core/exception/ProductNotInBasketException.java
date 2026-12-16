package erp.core.exception;

/** O produto não está no cabaz. */
public class ProductNotInBasketException extends Exception {

    @java.io.Serial
    private static final long serialVersionUID = 202608261200L;

    private final int _productId;

    /**
     * Class constructor.
     * @param productId the id of the product.
     */
    public ProductNotInBasketException(int productId) {
        super("O produto não está no cabaz: " + productId);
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
