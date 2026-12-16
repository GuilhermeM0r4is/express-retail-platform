package erp.app.basket;

import erp.app.exception.ProductNotSuppliedException;
import erp.app.exception.UnknownProductKeyException;
import erp.core.Basket;
import erp.core.ErpManager;
import erp.core.exception.InsufficientInventoryException;
import erp.core.exception.ProductNotInBasketException;
import erp.core.exception.UnknownProductException;
import erp.core.exception.UnsuppliedProductException;
import pt.tecnico.uilib.menus.CommandException;

/**
 * Changes the units of a product in the basket: a positive amount adds, a
 * negative one subtracts, and emptying a line removes the product altogether.
 * One command therefore covers the whole editing of a basket's contents.
 */
class DoChangeProduct extends BasketCommand {

  DoChangeProduct(ErpManager manager, Basket basket) {
    super(Label.CHANGE_PRODUCT, manager, basket);
    addIntegerField("productId", Prompt.productToChange());
    addIntegerField("amount", Prompt.amountToChange());
  }

  @Override
  protected final void execute() throws CommandException {
    int productId = integerField("productId");
    int amount = integerField("amount");
    try {
      int quantity = _manager.changeBasketProduct(_receiver, productId, amount);
      if (quantity == 0) {
        _display.popup(Message.productRemoved(productId));
      } else {
        _display.popup(Message.productChanged(productId, quantity));
      }
    } catch (UnknownProductException e) {
      throw new UnknownProductKeyException(productId);
    } catch (UnsuppliedProductException e) {
      // CHECK LATER o que a exception recebe
      throw new ProductNotSuppliedException(_receiver.getCompanyId(), productId);
    } catch (ProductNotInBasketException e) {
      _display.popup(Message.productNotInBasket(productId));
    } catch (InsufficientInventoryException e) {
      _display.popup(Message.notEnoughInventory(productId));
    }
  }
}
