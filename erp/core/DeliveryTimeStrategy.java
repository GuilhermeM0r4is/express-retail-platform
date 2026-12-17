package erp.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Delivery Time Strategy lines whose product has a base delivery time up to the average go
 * together in one order; each line above the average goes in its own order.
 */
public class DeliveryTimeStrategy extends SplitStrategy {

    @java.io.Serial
    private static final long serialVersionUID = 202608261200L;

    @Override
    public String getName() {
        return "PRAZO";
    }

    @Override
    List<List<OrderItem>> split(List<OrderItem> items) {
        double sum = 0;
        for (OrderItem item : items) {
            sum += item.getBaseDeliveryTime();
        }
        double average = sum / items.size();

        List<List<OrderItem>> groups = new ArrayList<>();
        List<OrderItem> together = new ArrayList<>();
        for (OrderItem item : items) {
            if (item.getBaseDeliveryTime() <= average) {
                together.add(item);
            } else {
                List<OrderItem> alone = new ArrayList<>();
                alone.add(item);
                groups.add(alone);
            }
        }
        if (!together.isEmpty()) {     // never empty in practice, the minimum is <= average
            groups.add(together);
        }
        return groups;
    }
}
