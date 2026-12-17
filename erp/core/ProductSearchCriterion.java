package erp.core;

/**
 * An enum strategy that allows to use match method from product for each type of
 * criterion and check if it matches, such as NOME, CATEGORIA and ORIGEM,
 */
public enum ProductSearchCriterion {
    NOME {
        @Override
        public boolean matches(Product product, String term) {
            return product.getName().equalsIgnoreCase(term);
        }
    },
    CATEGORIA {
        @Override
        public boolean matches(Product product, String term) {
            return product.getCategory().name().equalsIgnoreCase(term);
        }
    },
    ORIGEM {
        @Override
        public boolean matches(Product product, String term) {
            return product.matchesOrigin(term);
        }
    };

    public abstract boolean matches(Product product, String term);

    /**
     * Returns the names of the criterions without having to make big changes in
     * Erp or ErpManager, returning a String with all the options to be used and later
     * on added and switched.
     * 
     * @param returns String[] with all the criterion options;
     */
    public static String[] optionNames() {
        ProductSearchCriterion[] values = values();
        String[] names = new String[values.length];

        for (int i = 0; i < values.length; i++) {
            names[i] = values[i].name();
        }
        return names;
    }
}
