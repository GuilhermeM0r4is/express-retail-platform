package erp.core.exception;

// The company does not offer this product
public class UnsuppliedProductException extends Exception {

    @java.io.Serial
    private static final long serialVersionUID = 202608261200L;

    private final int _productId;

    /**
     * Class constructor
     * 
     * @param productId the id of the product.
     */
    public UnsuppliedProductException(int productId) {
        super("A empresa não disponibiliza o produto: " + productId);
        _productId = productId;
    }

    /**
     * Getter for the product id.
     * 
     * @return the product id.
     */
    public int getProductId() {
        return _productId;
    }
}
