package erp.app.basket;

import erp.app.exception.NotEnoughInventoryException;
import erp.core.Basket;
import erp.core.ErpManager;
import erp.core.exception.InsufficientInventoryException;
import pt.tecnico.uilib.menus.CommandException;

/**
 * Turns the basket into a purchase, shows it, and closes the menu.
 *
 * <p>Only offered once the basket has lines and a modality. If some product ran
 * out since it was added, the checkout fails without any effect and the menu
 * stays open, so the basket can be fixed and checked out again.</p>
 */
class DoCheckout extends BasketCommand {

  DoCheckout(ErpManager manager, Basket basket) {
    super(true, Label.CHECKOUT, manager, basket, Basket::canCheckout);
  }

  @Override
  protected final void execute() throws CommandException {
    try {
      _display.popup(_manager.checkout(_receiver));
    } catch (InsufficientInventoryException e) {
      // CHECK LATER o que a exception recebe
      throw new NotEnoughInventoryException(e.getProductId());
    }
  }
}
