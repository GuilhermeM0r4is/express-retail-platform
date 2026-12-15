package erp.core;
 
/** Gift wrap service: EMBRULHO, 2 euros and 1 extra day. */
public class GiftWrapService extends ExtraService {
 
    @java.io.Serial
    private static final long serialVersionUID = 202608261200L;
 
    /** Class constructor. */
    public GiftWrapService() {
        super("EMBRULHO", 2, 1);
    }
}
 