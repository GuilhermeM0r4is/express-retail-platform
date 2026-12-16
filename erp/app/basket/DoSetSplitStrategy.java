package erp.app.basket;

import erp.core.Basket;
import erp.core.ErpManager;
import erp.core.exception.UnknownStrategyException;
import pt.tecnico.uilib.menus.CommandException;

/**
 * Chooses how the purchase will be split into orders.
 */
class DoSetSplitStrategy extends BasketCommand {

  DoSetSplitStrategy(ErpManager manager, Basket basket) {
    super(Label.SET_SPLIT_STRATEGY, manager, basket);
    addOptionField("strategy", Prompt.splitStrategy(), options(manager.splitStrategies()));
  }

  @Override
  protected final void execute() throws CommandException {
    try {
      _manager.setSplitStrategy(_receiver, optionField("strategy"));
    } catch (UnknownStrategyException e) {
      // cannot happen, the options come from the domain itself
      throw new IllegalStateException(e);
    }
  }
}
