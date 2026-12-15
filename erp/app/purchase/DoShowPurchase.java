package erp.app.purchase;
 
import erp.app.exception.UnknownPurchaseKeyException;
import erp.core.ErpManager;
import erp.core.exception.UnknownPurchaseException;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
 
/**
 * Shows a purchase followed by each of its orders in detail.
 */
class DoShowPurchase extends Command<ErpManager> {
 
  DoShowPurchase(ErpManager receiver) {
    super(Label.SHOW_PURCHASE, receiver);
    addIntegerField("purchaseId", Prompt.purchaseId());
  }
 
  @Override
  protected final void execute() throws CommandException {
    int purchaseId = integerField("purchaseId");
    try {
      _display.popup(_receiver.showPurchase(purchaseId));
    } catch (UnknownPurchaseException e) {
      throw new UnknownPurchaseKeyException(purchaseId);
    }
  }
}
 