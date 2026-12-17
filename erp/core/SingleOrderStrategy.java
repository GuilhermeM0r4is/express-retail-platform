package erp.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Single order strategy makes every line go in a single order.
 */
public class SingleOrderStrategy extends SplitStrategy {

    @java.io.Serial
    private static final long serialVersionUID = 202608261200L;

    @Override
    public String getName() {
        return "UNICA";
    }

    @Override
    List<List<OrderItem>> split(List<OrderItem> items) {
        List<List<OrderItem>> groups = new ArrayList<>();
        groups.add(new ArrayList<>(items));
        return groups;
    }
}
