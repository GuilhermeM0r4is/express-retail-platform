package erp.core;

import erp.core.exception.UnknownStrategyException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * The split strategies the system offers, by key. Adding a strategy is one new
 * subclass of SplitStrategy plus one register(...) line here.
 */
final class StrategyCatalog {

    private static final Map<String, Supplier<SplitStrategy>> STRATEGIES = new LinkedHashMap<>();

    static {
        register(SingleOrderStrategy::new);
        register(DeliveryTimeStrategy::new);
    }

    /** No instances: this is a utility class. */
    private StrategyCatalog() { }

    /**
     * Registers a strategy factory under the key of the strategy it creates.
     * 
     * @param factory creates new instances of the strategy.
     */
    static void register(Supplier<SplitStrategy> factory) {
        STRATEGIES.put(factory.get().getName(), factory);
    }

    /**
     * The keys of all available strategies, in registration order.
     * 
     * @return the list of keys.
     */
    static List<String> keys() {
        return List.copyOf(STRATEGIES.keySet());
    }

    /**
     * Creates the strategy with the given key.
     * 
     * @param key the strategy key (e.g. PRAZO).
     * @return a new instance of the strategy.
     * @throws UnknownStrategyException if there is no strategy with that key.
     */
    static SplitStrategy create(String key) throws UnknownStrategyException {
        Supplier<SplitStrategy> factory = STRATEGIES.get(key);
        if (factory == null) {
            throw new UnknownStrategyException(key);
        }
        return factory.get();
    }
}
