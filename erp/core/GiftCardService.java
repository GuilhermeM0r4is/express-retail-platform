package erp.core;

/** Gift card service: CARTAO_OFERTA, 1 euro and no extra days. */
public class GiftCardService extends ExtraService {
 
    @java.io.Serial
    private static final long serialVersionUID = 202608261200L;
 
    /** Class constructor. */
    public GiftCardService() {
        super("CARTAO_OFERTA", 1, 0);
    }
}
 