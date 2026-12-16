package erp.app.basket;

import erp.core.Basket;
import erp.core.ErpManager;
import erp.core.exception.UnknownServiceException;
import pt.tecnico.uilib.menus.CommandException;

/**
 * Adds an extra service to the purchase. Services combine, and may repeat.
 */
class DoAddService extends BasketCommand {

  DoAddService(ErpManager manager, Basket basket) {
    super(Label.ADD_SERVICE, manager, basket);
    addOptionField("service", Prompt.serviceToAdd(), options(manager.services()));
  }

  @Override
  protected final void execute() throws CommandException {
    try {
      _manager.addService(_receiver, optionField("service"));
    } catch (UnknownServiceException e) {
      // cannot happen, the options come from the domain itself
      throw new IllegalStateException(e);
    }
  }
}
