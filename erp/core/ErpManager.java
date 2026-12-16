package erp.core;

import erp.core.exception.*;
import java.io.*;
import java.util.List;

/**
 * The façade of the ERP core: the single entry point through which the
 * application interacts with the domain.
 */
public class ErpManager {

    // The object doing all the actual work.
    private Erp _erp = new Erp();
    private String _filename = null;

    /** Constructor without arguments for App.java. */
    public ErpManager() { }

    /**
     * Getter function to check ErpManager dirty flag to see if methods
     * changed something and now app needs saving.
     * @return true if something changed, false otherwise.
     */
    public boolean isModified() {
        return _erp.isModified();
    }

    /**
     * Check if there's already any file associeated with.
     * @return true if there is, false otherwise.
     */
    public boolean hasFileAssociation() {
        return _filename != null && !_filename.isBlank();
    }

    /**
    * Saves the serialized application's state into the file associated to the current Erp
    * application
    *
    * @throws FileNotFoundException if for some reason the file cannot be created or opened.
    * @throws MissingFileAssociationException if the current library does not have a file.
    * @throws IOException if there is some error while serializing the state of the network to disk.
    **/
    public void save() throws MissingFileAssociationException, IOException {

        if (!isModified()) {    //nothing to save
            return;
        }
        if (!hasFileAssociation()) {
            throw new MissingFileAssociationException();
        }

        // assures the logic behind saving in the RAM memory
        try (ObjectOutputStream out = new ObjectOutputStream(
                                    new BufferedOutputStream(
                                    new FileOutputStream(_filename)))) {
            // writes Object Erp into disk
            out.writeObject(_erp);
            _erp.setModified(false);
        }
    }


    /**
    * Saves the serialized application's state into the specified file. The current Erp
    * application is associated to this file.
    *
    * @param filename the name of the file;
    * @throws IOException if there is some error while serializing the state of the network to disk;
    * @throws MissingFileAssociationException if for some reason the file cannot be created or opened.
    **/
    public void saveAs(String filename) throws IOException, MissingFileAssociationException {
        _filename = filename;
        save();
    }

    /**
    * Loads the previously serialized application's state as set it as the current Erp application.
    *
    * @param filename name of the file containing the serialized application's state to load.
    * @throws UnavailableFileException if the specified file does not exist or there is
    *         an error while processing this file.
    **/
    public void load(String filename) throws UnavailableFileException {
        try (ObjectInputStream in = new ObjectInputStream(
                                    new BufferedInputStream(
                                    new FileInputStream(filename)))) {
            _erp = (Erp) in.readObject();
            _filename = filename;
            _erp.setModified(false);
        } catch (IOException | ClassNotFoundException e) {
            throw new UnavailableFileException(filename); //exception added
        }
    }

    /**
    * Read text input file and initializes the current application (which should be empty)
    * with the domain entities representeed in the import file.
    *
    * @param datafile name of the text input file
    * @throws ImportFileException if some error happens during the processing of the import file.
    */
    public void importFile(String filename) throws ImportFileException {
        try {
            new Parser(this).parseFile(filename);
        } catch (IOException | UnrecognizedEntryException e) {
            throw new ImportFileException(filename, e);
        }
        // The start state doesn't count as changes in system
        _erp.setModified(false);
    }

    /**
     * Returns a Product object from the system, sends to Erp.
     *
     * @param id The id of the Product to show.
     * @throws UnknownProductException If no Product is found with given id;
     *
     * @return The Product object associated with the given id.
     */
    public String showProduct(int id) throws UnknownProductException {
        return _erp.getProduct(id).toString();
    }

    /**
     * Shows a list of all Products in the system, sorted by name, sends to Erp.
     * @return A list of all Products in the system in String format;
     */
    public List<String> showProducts() {
        return _erp.getProducts().stream().map(Product::toString).toList();
    }

    /**
     * Registers an ImportedProduct, sends to Erp.
     *
     * @param name A name/description for the product;
     * @param basePrice Base price for the product;
     * @param category A given category from ProductCategory enumerate;
     * @param baseDeliveryTime Expected base delivery time as an int;
     * @param country The country of the ImportedProduct;
     * @param tax The tax percentage of the given country.
     *
     * @return id The id of the new company ImportedProduct Registered.
     */
    public int registerImportedProduct(String name, int basePrice, ProductCategory category,
                                        int baseDeliveryTime, String country, double tax)
                                        throws InvalidProductException {

        int id = _erp.registerImportedProduct(name, basePrice, category, baseDeliveryTime, country, tax);
        _erp.setModified(true);
        return id;

    }

    /**
     * Registers a NationalProduct, sends to Erp.
     *
     * @param name A name/description for the product;
     * @param basePrice Base price for the product;
     * @param category A given category from ProductCategory enumerate;
     * @param baseDeliveryTime Expected base delivery time as an int;
     *
     * @return id The id of the new company ImportedProduct Registered.
     */
    public int registerNationalProduct(String name, int basePrice,
                                        ProductCategory category, int baseDeliveryTime)
                                        throws InvalidProductException {

        int id = _erp.registerNationalProduct(name, basePrice, category, baseDeliveryTime);
        _erp.setModified(true);
        return id;
    }

    /**
     * Returns the product search criteria offered by the domain, sends to Erp.
     * @return the available search criteria.
     */
    public String[] searchCriteria() {
        return _erp.searchCriteria();
    }

    /**
    * Performs a search for all products inside system based on criterion type and a
    * given term, sends to Erp.
    *
    * @param criterion Type of three possible criterions to search for;
    * @param term A given String that we assure it's equal to the Product criterion.
    *
    * @returns A List containing all products using the toString() showcase.
    */
    public List<String> searchProducts(String criterion, String term) {
        return _erp.searchProducts(criterion, term).stream().map(Product::toString).toList();
    }

    /**
     * Registers a new Company by its name, sends to Erp.
     * @param name A name to give to the new company.
     * @return id The new registered Company Id.
     */
    public int registerCompany(String name) throws InvalidCompanyException {
        int id = _erp.registerCompany(name);
        _erp.setModified(true);
        return id;
    }

    /**
     * Returns a Company object from the system, sends to Erp.
     *
     * @param id The identifier of the company to show.
     * @throws UnknownCompanyException If no company is found with given id;
     *
     * @return The Company object associated with the given id.
     */
    public String showCompany(int id) throws UnknownCompanyException {
        return _erp.getCompany(id).toString();
    }

    /**
     * Shows a list of all companies in the system, sorted by name, sends to Erp.
     * @return A list of all companies in the system in String format;
     */
    public List<String> showCompanies() {
        return _erp.getCompanies().stream().map(Company::toString).toList();
    }

    /**
     * Shows a list of all clients in a company, sends to Erp.
     * @return A list of all clients inside a company in the system in String format;
     * @throws UnknownCompanyException if the company with given id doesn't exist in system.
     */
    public List<String> showCompanyClients(int id) throws UnknownCompanyException {
        return _erp.getCompanyClients(id).stream().map(Client::toString).toList();
    }

    /**
     * Shows a list of all products in a company, sends to Erp.
     * @return A list of all products inside a company in the system;
     * @throws UnknownCompanyException if the company with given id doesn't exist in system.
     */
    public List<String> showCompanyProducts(int id) throws UnknownCompanyException {
        return _erp.getCompanyProducts(id).stream().map(SuppliedProduct::toString).toList();
    }

    /**
     * Registers a Client into the system, sends to Erp.
     *
     * @param name The name of the client to register;
     * @param email The email of the client to register;
     */
    public void registerClient(String name, String email) throws InvalidClientException,
                                DuplicateClientException {
        _erp.registerClient(name, email);
        _erp.setModified(true);
    }

    /**
     * Returns a Client object from the system, given its email, sends to Erp.
     * @param email The email of the client to retrieve;
     * @return The Client object associated with the given email;
     */
    public String showClient(String email) throws UnknownClientException {
        return _erp.getClient(email).toString();
    }

    /**
     * Returns a list of all clients in the system, sorted by name and email, sends to Erp.
     * @return A list of all clients in the system;
     */
    public List<String> showClients() {
        return _erp.getClients().stream().map(Client::toString).toList();
    }

    /**
     * Gets a list of all client notifications by a given email.
     * @param email A id of a client to search for;
     * @return A list of all client notifications;
     * @throws UnknownClientException if the client is not found.
     */
    public List<String> showClientNotifications(String email) throws UnknownClientException {
        List<Notification> notifications = _erp.getClientNotifications(email);

        if (!notifications.isEmpty()) {
            _erp.setModified(true);     // Reading notifications clears them from system
        }
        return notifications.stream().map(Notification::toString).toList();
    }

    /**
     * Returns the information that the basket currently contains about it's client and company.
     *
     * @param clientId the id of the client;
     * @param companyId the company id;
     */
    public Basket getBasket(String clientId, int companyId)
        throws UnknownClientException, UnknownCompanyException {
        boolean existed = _erp.hasBasket(clientId, companyId);
        Basket basket = _erp.getBasket(clientId, companyId);
        if (!existed) {
            _erp.setModified(true);
        }
        return basket;
    }

    /**
    * Updates a stock with the parameters, sends to Erp.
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
        _erp.updateStock(companyId, productId, units, factor);
        _erp.setModified(true);
    }

    /** Returns the current date. */
    public int currentDate() {
        return _erp.currentDate();
    }

    /**
     * Advances N days, one day at a time, does nothing if days are negative since it can only advance.
     * @param days the days to advance the current date;
     */
    public void advanceDate(int days) {
        if (_erp.advanceDate(days)) {
            _erp.setModified(true);
        }
    }

    /**
     * Registers a shipping modality (used by the Parser for RATE lines).
     * 
     * @param modality the name of the modality;
     * @param cost the shipping fee;
     * @param days the transport time, in days;
     */
    void registerShippingRate(String modality, int cost, int days) {
        _erp.registerShippingRate(modality, cost, days);
        _erp.setModified(true);
    }

    // ---------------------------------------------------------------- basket

    /**
     * The split strategies a basket can use.
     * 
     * @return the strategy keys;
     */
    public List<String> splitStrategies() {
        return _erp.getSplitStrategies();
    }

    /**
     * The modalities with a rate defined.
     * 
     * @return the modality names;
     */
    public List<String> modalities() {
        return _erp.getModalities();
    }

    /**
     * The extra services a basket can add.
     * 
     * @return the service keys;
     */
    public List<String> services() {
        return _erp.getServices();
    }

    /**
     * Changes the quantity of a product in a basket.
     *
     * @param basket the basket;
     * @param productId the id of the product;
     * @param amount the units to add (positive) or remove (negative);
     * @return the resulting quantity (0 if the product was removed);
     */
    public int changeBasketProduct(Basket basket, int productId, int amount)
            throws UnknownProductException, UnsuppliedProductException,
                   ProductNotInBasketException, InsufficientInventoryException {
        int quantity = _erp.changeBasketProduct(basket, productId, amount);
        _erp.setModified(true);
        return quantity;
    }

    /**
     * Sets the split strategy of a basket.
     * 
     * @param basket the basket;
     * @param strategy the strategy key;
     */
    public void setSplitStrategy(Basket basket, String strategy) throws UnknownStrategyException {
        _erp.setSplitStrategy(basket, strategy);
        _erp.setModified(true);
    }

    /**
     * Sets the shipping modality of a basket.
     * 
     * @param basket the basket;
     * @param modality the modality name;
     */
    public void setModality(Basket basket, String modality) throws UnknownShippingRateException {
        _erp.setModality(basket, modality);
        _erp.setModified(true);
    }

    /**
     * Adds an extra service to a basket.
     * 
     * @param basket the basket;
     * @param service the service key;
     */
    public void addService(Basket basket, String service) throws UnknownServiceException {
        _erp.addService(basket, service);
        _erp.setModified(true);
    }

    /**
     * Shows a basket: its summary line followed by its lines.
     * 
     * @param basket the basket;
     * @return the basket in text form;
     */
    public String showBasket(Basket basket) {
        return basket.toString();
    }

    /**
     * Turns a basket into a purchase.
     * 
     * @param basket the basket;
     * @return the new purchase, in the detailed format;
     * @throws InsufficientInventoryException if some product ran out (no effect);
     */
    public String checkout(Basket basket) throws InsufficientInventoryException {
        Purchase purchase = _erp.checkout(basket);
        _erp.setModified(true);
        return purchase.toDetailedString();
    }

    // ---------------------------------------------------------------- purchases

    /**
     * Shows a purchase in detail, with its orders.
     * 
     * @param id the purchase id;
     * @return the purchase in the detailed format;
     * @throws UnknownPurchaseException if there is no such purchase;
     */
    public String showPurchase(int id) throws UnknownPurchaseException {
        return _erp.getPurchase(id).toDetailedString();
    }

    /**
     * Shows all purchases, sorted by id, in the short format.
     * 
     * @return the purchases;
     */
    public List<String> showPurchases() {
        return _erp.getPurchases().stream().map(Purchase::toString).toList();
    }
}