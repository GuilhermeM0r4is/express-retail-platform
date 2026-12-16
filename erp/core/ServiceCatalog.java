package erp.core;

import erp.core.exception.UnknownServiceException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * The extra services the system offers, by key. Adding a new service is one
 * new subclass of ExtraService plus one register(...) line here: neither the
 * orders nor the existing services change.
 *
 * The catalog is static (it is code, not state), so it is not serialized and is
 * always available after loading a saved file.
 */
final class ServiceCatalog {

    private static final Map<String, Supplier<ExtraService>> SERVICES = new LinkedHashMap<>();

    static {
        register(GiftWrapService::new);
        register(GiftCardService::new);
    }

    // No instances, this is a utility class
    private ServiceCatalog() { }

    /**
     * Registers a service factory under the key of the service it creates.
     * 
     * @param factory creates new instances of the service.
     */
    static void register(Supplier<ExtraService> factory) {
        SERVICES.put(factory.get().getName(), factory);
    }

    /**
     * The keys of all available services, in registration order.
     * 
     * @return the list of keys.
     */
    static List<String> keys() {
        return List.copyOf(SERVICES.keySet());
    }

    /**
     * Creates the service with the given key.
     * 
     * @param key the service key (e.g. EMBRULHO).
     * @return a new instance of the service.
     * @throws UnknownServiceException if there is no service with that key.
     */
    static ExtraService create(String key) throws UnknownServiceException {
        Supplier<ExtraService> factory = SERVICES.get(key);
        if (factory == null) {
            throw new UnknownServiceException(key);
        }
        return factory.get();
    }
}
