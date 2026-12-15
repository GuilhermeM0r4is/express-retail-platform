package erp.core;

import erp.core.exception.*;
import java.io.IOException;
import java.io.Serializable;
import java.util.Comparator;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** The whole ERP system: holds all the state and the domain logic. */
class Erp implements Serializable {

    @java.io.Serial
    private static final long serialVersionUID = 202608261200L;

    private boolean _modified;   // dirty flag that assures app changes

    /* we decided to use hashmaps, as most other methods look for ids too, so we can save
       up time, using O(1) searches rather than O(n) during the search loops */
    private final Map<Integer, Company> _companies = new HashMap<>();
    private final Map<Integer, Product> _products = new HashMap<>();
    private final Map<String, Client> _clients = new HashMap<>();
    private final Map<Integer, Purchase> _purchases = new TreeMap<>();
    private final Map<String, ShippingRate> _rates = new LinkedHashMap<>();

    // used for advancing or showing the date
    private final Date _date = new Date();

    // the ids of all companies, products, etc to keep the serializable logic
    private int _nextCompanyId = 1;
    private int _nextProductId = 1;
    private int _nextPurchaseId = 1;

    /**
     * Class Constructor, is and will stay empty as all the needed
     * variables are already initialized by their own.
     */
    public Erp() {}

    /**
     * Checks if the erp has a been modified.
     * @returns true if there are changes to save, false otherwise;
     */
    public boolean isModified() {
        return _modified;
    }

    /**
     * Sets the modified value as the boolean given.
     * @param set A true or false flag to change modified value;
     */
    public void setModified(boolean set) {
        _modified = set;
    }

    /**
    * Read text input file at the beginning of the program and populates the
    * the state of this application with the domain entities represented in the text file.
    *
    * @param filename name of the text input file to process
    *
    * @throws UnrecognizedEntryException if some entry is not correct
    * @throws IOException if there is an IO erro while processing the text file
    */
    void importFile(String filename) throws UnrecognizedEntryException, IOException {
        //FIXME not sure if we can or should have something here, Erp isnt supposed to work with
        //      file imports, however prof left this method still here for some reason?
    }

    /**
     * Registers an ImportedProduct from the given parameters.
     *
     * @param name A name/description for the product;
     * @param basePrice Base price for the product;
     * @param category A given category from ProductCategory enumerate;
     * @param baseDeliveryTime Expected base delivery time as an int;
     * @param country The country of the ImportedProduct;
     * @param tax The tax percentage of the given country.
     *
     * @throws DuplicateProductException in case of duplicated Product in system.
     */
    public int registerImportedProduct(String name, int basePrice, ProductCategory category,
                                        int baseDeliveryTime, String country, double tax)
                                        throws InvalidProductException {

        if (name == null || name.isBlank() || basePrice <= 0 || baseDeliveryTime < 0
            || country == null || country.isBlank() || tax < 0) {
            throw new InvalidProductException(name);
        }

        ImportedProduct impP = new ImportedProduct(_nextProductId++, name, category, basePrice,
                                                   baseDeliveryTime, tax, country);
        _products.put(impP.getId(), impP);
        return impP.getId();
    }

    /**
     * Registers a NationalProduct from the given parameters.
     *
     * @param name A name/description for the product;
     * @param basePrice Base price for the product;
     * @param category A given category from ProductCategory enumerate;
     * @param baseDeliveryTime Expected base delivery time as an int;
     *
     * @throws DuplicateProductException in case of duplicated Product in system.
     */
    public int registerNationalProduct(String name, int basePrice,
                                        ProductCategory category, int baseDeliveryTime)
                                        throws InvalidProductException {

        if (name == null || name.isBlank() || basePrice <= 0 || baseDeliveryTime < 0) {
            throw new InvalidProductException(name);
        }

        NationalProduct natP = new NationalProduct(_nextProductId++, name, category, basePrice, baseDeliveryTime);
        _products.put(natP.getId(), natP);
        return natP.getId();
    }

    /**
     * Returns a Product object from the system, given its id.
     *
     * @param id The id of the Product to show.
     * @return The Product object associated with the given id.
     *
     * @throws UnknownProductException If no Product is found with given id;
     */
    public Product getProduct(int id) throws UnknownProductException {
        Product product = _products.get(id);
        if (product == null) {
            throw new UnknownProductException(id);
        }
        return product;
    }

    /**
     * Returns a list of all Products in system, orderer by id.
     * @return A list of all Products in system.
     */
    public List<Product> getProducts() {
        return _products.values().stream()
            .sorted(Comparator.comparing(Product::getId))
            .toList();
    }

    /**
     * Searches a criteria given in the String[] that ProductSearchCriterion options shows.
     * @returns String[] with all the option Names inside the criterias;
     */
    public String[] searchCriteria() {
        return ProductSearchCriterion.optionNames();
    }

    /**
     * Searches through the products by the given criterionName looking for a specific term,
     * checking if it matches, and if so adding to a list of products.
     *
     * @param criterionName One of the criterions inside the ProductSearchCriterion enum;
     * @param term A specific term to look for in one of the possible categories;
     *
     * @returns A List containing all products using the toString() showcase.
     */
    public List<Product> searchProducts(String criterionName, String term) {
        ProductSearchCriterion criterion = ProductSearchCriterion.valueOf(criterionName.toUpperCase());

        return _products.values().stream()
            .filter(p -> criterion.matches(p, term))
            .sorted(Comparator.comparing(Product::getId))
            .toList();
    }

    /**
     * Registers a new Company by its name, updating the hashmap.
     * @param name A name to give to the new company.
     * @returns the id of the company created.
     */
    public int registerCompany(String name) throws InvalidCompanyException {

        if (name == null || name.isBlank()) {
            throw new InvalidCompanyException(name);
        }

        Company c = new Company(_nextCompanyId++, name);
        _companies.put(c.getId(), c);
        return c.getId();
    }

    /**
     * Returns a Company object from the system, given its id.
     *
     * @param id Identifier of the company to look for.
     * @return The Company object associated with the given id.
     *
     * @throws UnknownCompanyException If no company is found with given id;
     */
    public Company getCompany(int id) throws UnknownCompanyException {
        Company company = _companies.get(id);
        if (company == null) {
            throw new UnknownCompanyException(id);
        }
        return company;
    }

    /**
     * Returns a list of all companies in system, orderer by id.
     * @return A list of all companies in system.
     */
    public List<Company> getCompanies() {
        return _companies.values().stream()
            .sorted(Comparator.comparing(Company::getId))
            .toList();
    }

    /**
     * Shows a list of all clients in a company.
     *
     * @return A list of all clients inside a company in the system;
     * @throws UnknownCompanyException if the company with given id doesn't exist in system.
     */
    public List<Client> getCompanyClients(int id) throws UnknownCompanyException {
        Company company = _companies.get(id);
        if (company == null) {
            throw new UnknownCompanyException(id);
        }
        return company.getClients().stream()
            .sorted(Comparator.comparing(Client::getEmail))
            .toList();
    }

    /**
     * Shows a list of all products in a company.
     *
     * @return A list of all products inside a company in the system;
     * @throws UnknownCompanyException if the company with given id doesn't exist in system.
     */
    public List<SuppliedProduct> getCompanyProducts(int id) throws UnknownCompanyException {

        return getCompany(id).getSuppliedProducts().stream()
            .sorted(Comparator.comparing((SuppliedProduct sp) -> sp.getProduct().getId()))
            .toList();
}

    /**
     * Registers a Client into the system.
     *
     * @param name The name of the client to register;
     * @param email The email of the client to register;
     *
     * @throws InvalidClientException If the name or email is invalid, or if a client with
     *         the same email already exists.
     */
    public void registerClient(String name, String email) throws InvalidClientException,
                                DuplicateClientException {

        if (name == null || name.isBlank() || email == null || email.isBlank()) {
            throw new InvalidClientException(email);
        }
        if (_clients.containsKey(email)) {
            throw new DuplicateClientException(email);
        }
        _clients.put(email, new Client(name, email));
    }

    /**
     * Returns a Client object from the system, given its email.
     *
     * @param email The email of the client to retrieve;
     * @return The Client object associated with the given email.
     *
     * @throws UnknownClientException If no client is found with the given email;
     */
    public Client getClient(String email) throws UnknownClientException {
        Client c = _clients.get(email);
        if (c == null) {
            throw new UnknownClientException(email);
        }
        return c;
    }

    /**
     * Returns a list of all clients in the system, sorted by name and email.
     * @return A list of all clients in the system;
     */
    public List<Client> getClients() {
        return _clients.values().stream()
            .sorted(Comparator
                    .comparing(Client::getName, String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(Client::getEmail, String.CASE_INSENSITIVE_ORDER))
            .toList();
    }

    /**
     * Gets a list of all client notifications by a given email.
     * @param email A id of a client to search for;
     * @return A list of all client notifications;
     */
    public List<Notification> getClientNotifications(String email) throws UnknownClientException {
        return getClient(email).getNotifications();
    }

    /**
     * Returns the basket of a client at a company, creating it empty if it does not exist yet.
     *
     * @param clientId  the id (email) of the client;
     * @param companyId the id of the company;
     *
     * @throws UnknownClientException  if there is no such client;
     * @throws UnknownCompanyException if there is no such company;
     */
    Basket getBasket(String clientId, int companyId)
            throws UnknownClientException, UnknownCompanyException {
        Client client = getClient(clientId);
        Company company = getCompany(companyId);
        return client.getBasketFor(company);
    }

    /**
     * Returns a condition check to see if A client has a basket for a given company.
     *
     * @param clientId the id (email) of the client;
     * @param companyId the id of the company;
     *
     * @throws UnknownClientException  if there is no such client;
     * @throws UnknownCompanyException if there is no such company;
     */
    boolean hasBasket(String clientId, int companyId)
                    throws UnknownClientException, UnknownCompanyException {
        Client client = getClient(clientId);
        Company company = getCompany(companyId);
        return client.hasBasketFor(company);
    }

    /**
    * Updates a stock with the parameters, updating product quantities, and the given
    * company factor for the product sell price.
    *
    * @param companyId Id to the company we want to change stock information;
    * @param productId Id to the product we want to change the stock from;
    * @param units Amount of items to change in the given product;
    * @param factor A new factor value to give to the company for this product.
    *
    * @throws UnknownCompanyException if the company Id couldn't be found in system;
    * @throws UnknownProductException if the productId couldn't be found in system;
    * @throws InventoryChangeFailedException if something failed and changeInventory() returned false.
    */
    public void updateStock(int companyId, int productId, int units, double factor)
        throws UnknownCompanyException, UnknownProductException, InventoryChangeFailedException {

        Company company = _companies.get(companyId);
        Product product = _products.get(productId);

        if (company == null) {
            throw new UnknownCompanyException(companyId);
        }
        if (product == null) {
            throw new UnknownProductException(productId);
        }
        if (!company.changeInventory(product, units, factor)) {
            throw new InventoryChangeFailedException();
        }
    }

    /**
     * Returns the current date.
     */
    int currentDate() {
        return _date.getCurrentDate();
    }

    /** Advances a day while sending notifications to all purchases registered */
    private void nextDay() {
        _date.advanceDate();
        int today = _date.getCurrentDate();

        for (Purchase purchase: _purchases.values()) {
            purchase.checkDeliveries(today);
        }
    }

    /**
     * Advances N days, one day at a time, does nothing if days are negative since it can only advance.
     * Returns true if it advanced.
     * @param days the days to advance the current date;
    */
    boolean advanceDate(int days) {
        if (days <= 0)
            return false;
        for (int i = 0; i < days; i++)
            nextDay();
        return true;
    }

    /**
     * Registers a Shipping Rate from the given parameters.
     *
     * @param
     */
    public void registerShippingRate() {
        _rates.put(modality, new ShippingRate(modality, cost, days));
    }

    /**
     * Returns a list of all shipping modalities in the system.
     *
     * @param
     */
    List<String> getModalities() { 
        return List.copyOf(_rates.keySet()); 
    }

    /**
     * Returns a list of all shipping rates in the system.
     *
     * @param
     */
    List<String> getServices() { 
        return ServiceCatalog.keys(); 
    }

    /**
     * Creates a new ExtraService instance based on the given key.
     *
     * @param key The key of the service to create.
     * @return The created ExtraService instance.
     * @throws UnknownServiceException If the service key is not recognized.
     */
    ExtraService createService(String key) throws UnknownServiceException {
        return ServiceCatalog.create(key);
    } 


    /**
     * Returns the purchase id.
     * 
     * @param
     */
    Purchase getPurchase(int id) throws UnknownPurchaseException {
        Purchase p = _purchases.get(id);
        if (p == null) throw new UnknownPurchaseException(id);
        return p;
    }

    /**
     * Returns a list of all purchases values.
     * 
     * @param
     */
    List<Purchase> getPurchases() { 
        return List.copyOf(_purchases.values()); 
    }
}
