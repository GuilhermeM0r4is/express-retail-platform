package erp.core;

import erp.core.exception.InsufficientInventoryException;
import erp.core.exception.ProductNotInBasketException;
import erp.core.exception.UnsuppliedProductException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

// Basket, now finally done (hopefully compiles)
/**
 * A client's shopping basket at one company: what it intends to buy, and how it
 * wants the purchase split and shipped. Until checkout, the basket has no effect
 * on the rest of the system: it reserves no inventory and fixes no prices.
 */
public class Basket implements Serializable {

    @java.io.Serial
    private static final long serialVersionUID = 202608261200L;

    private final Client _client;
    private final Company _company;
    private final Map<Integer, BasketItem> _items = new TreeMap<>();     // sorted by product id
    private SplitStrategy _splitStrategy = new SingleOrderStrategy();
    private ShippingRate _modality;                                        // null = not chosen yet
    private final List<ExtraService> _services = new ArrayList<>();

    /**
     * Class constructor.
     *
     * @param client the client that owns this basket.
     * @param company the company associated with this basket.
     */
    public Basket(Client client, Company company) {
        _client = client;
        _company = company;
    }

    /**
     * Getter for the id of the basket's company.
     *
     * @return the company id.
     */
    public int getCompanyId() {
        return _company.getId();
    }

    /**
     * Adds (positive) or removes (negative) units of a product.
     *
     * @param product the product to change.
     * @param quantity the units to add or remove.
     * @return the resulting quantity (0 if the product was removed).
     * @throws UnsuppliedProductException if the company does not supply the product.
     * @throws ProductNotInBasketException if the product is not in the basket and
     *         the quantity is not positive.
     * @throws InsufficientInventoryException if the company has fewer units than the
     *         resulting quantity.
     */
    int update(Product product, int quantity) throws UnsuppliedProductException,
            ProductNotInBasketException, InsufficientInventoryException {

        BasketItem item = _items.get(product.getId());

        if (item == null) {
            SuppliedProduct supplied = _company.getSuppliedProduct(product);
            if (supplied == null) {
                throw new UnsuppliedProductException(product.getId());
            }
            if (quantity <= 0) {
                throw new ProductNotInBasketException(product.getId());
            }
            if (quantity > supplied.getUnits()) {
                throw new InsufficientInventoryException(product.getId());
            }
            _items.put(product.getId(), new BasketItem(supplied, quantity));
            return quantity;
        }

        int total = item.getQuantity() + quantity;
        if (total <= 0) {                   // removing is always accepted
            _items.remove(product.getId());
            return 0;
        }
        if (quantity > 0 && total > item.getSupplied().getUnits()) {
            throw new InsufficientInventoryException(product.getId());
        }
        item.update(quantity);
        return total;
    }

    /**
     * Sets the split strategy.
     * @param strategy the new strategy.
     */
    void setSplitStrategy(SplitStrategy strategy) {
        _splitStrategy = strategy;
    }

    /**
     * Sets the shipping modality.
     * @param modality the new modality.
     */
    void setModality(ShippingRate modality) {
        _modality = modality;
    }

    /**
     * Adds an extra service (services may repeat).
     *
     * @param service the service to add.
     */
    void addService(ExtraService service) {
        _services.add(service);
    }

    /**
     * Checks whether this basket is eligible for checkout: it has at least one
     * line and a modality was chosen.
     *
     * @return true if checkout is allowed, false otherwise.
     */
    public boolean canCheckout() {
        return !_items.isEmpty() && _modality != null;
    }

    /**
     * Total of the items at the company's current prices.
     * @return the items cost.
     */
    double getItemsCost() {
        double total = 0;
        for (BasketItem item : _items.values()) {
            total += item.getCost();
        }
        return total;
    }

    /**
     * Transport description: SEM_TRANSPORTE while there is no modality,
     * otherwise the modality followed by the services (e.g. EXPRESSO+EMBRULHO).
     *
     * @return the transport description.
     */
    private String transportDescription() {
        if (_modality != null) {
            return _modality.describe(_services);
        }

        String description = "SEM TRANSPORTE";
        for (int i = _services.size() - 1; i >= 0; i--) {
            description += "+" + _services.get(i).getName();
        }
        return description;
    }

    /**
     * Returns the basket: a summary line, then one indented line per product:
     * email - idEmpresa - estratégia - transporte - preço total dos itens.
     * @return the formatted string representation of the basket.
     */
    @Override
    public String toString() {
        String result = _client.getEmail() + " - " + _company.getId() + " - " + _splitStrategy + " - "
                      + transportDescription() + " - " + String.format(Locale.US, "%.2f", getItemsCost());

        for (BasketItem item : _items.values()) {
            result += "\n  " + item;
        }
        return result;
    }

    /**
     * Turns the basket into a purchase. Either everything happens or nothing does:
     * all lines are validated before anything is changed.
     *
     * @param currentDate the current date (the date of the purchase).
     * @param purchaseId the id of the new purchase.
     * @return the new purchase.
     * @throws InsufficientInventoryException if the company no longer has enough
     *         units of some product (the basket is left unchanged).
     */
    Purchase checkout(int currentDate, int purchaseId) throws InsufficientInventoryException {
        if (!canCheckout()) {      // the menu hides the option, so this is a programming error
            throw new IllegalStateException("O cabaz não pode ser finalizado.");
        }

        // 1. validate everything before changing anything
        for (BasketItem item : _items.values()) {
            if (!item.hasEnoughStock()) {
                throw new InsufficientInventoryException(item.getProduct().getId());
            }
        }

        // 2. fix the prices in the lines
        List<OrderItem> lines = new ArrayList<>();
        for (BasketItem item : _items.values()) {
            lines.add(new OrderItem(item.getProduct(), item.getQuantity(), item.getUnitPrice()));
        }

        // 3. and 4. split into orders, each with the modality and the services
        List<Order> orders = new ArrayList<>();
        for (List<OrderItem> group : _splitStrategy.split(lines)) {
            orders.add(new Order(purchaseId, currentDate, group, _modality, _services));
        }
        Purchase purchase = new Purchase(purchaseId, currentDate, _client, _company, orders);

        // 5. effects: inventory, client debit, company record
        for (BasketItem item : _items.values()) {
            SuppliedProduct supplied = item.getSupplied();
            supplied.update(-item.getQuantity(), supplied.getFactor());
        }
        _client.addSpent(purchase.getTotalCost());
        _company.addPurchase(purchase);

        // 6. empty the basket: nothing carries over to the next purchase
        _items.clear();
        _modality = null;
        _services.clear();
        _splitStrategy = new SingleOrderStrategy();

        return purchase;
    }
}
