package services;

import entities.orders.Carport;
import entities.orders.Order;
import entities.orders.PartsList;
import entities.users.Customer;
import entities.materials.Material;
import entities.users.User;
import enums.OrderStatus;
import enums.UserType;
import exceptions.DatabaseException;
import exceptions.IllegalUserDataException;
import persistence.ConnectionPool;
import persistence.MaterialMapper;
import persistence.OrderMapper;
import persistence.PartsListMapper;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

public class OrderService {

    // Grænseværdier (cm)
    private static final int MIN_WIDTH = 240;
    private static final int MAX_WIDTH = 600;
    private static final int MIN_HEIGHT = 200;
    private static final int MAX_HEIGHT = 250;
    private static final int MIN_LENGTH = 240;
    private static final int MAX_LENGTH = 780;
    private static final double MIN_MARGIN = 0.20;
    private static final double MAX_MARGIN = 0.40;

    private final ConnectionPool connectionPool;
    private final OrderMapper orderMapper;
    private final PartsListMapper partsListMapper;
    private final MaterialMapper materialMapper;

    public OrderService(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
        this.orderMapper = new OrderMapper(connectionPool);
        this.partsListMapper = new PartsListMapper(connectionPool);
        this.materialMapper = new MaterialMapper(connectionPool);
    }

    //Carportens mål skal ligge inden for grænserne.
    // Hvis ikke kastes der en IllegalUserDataException til controlleren og vises til brugeren.
    public void sizeValidation(int length, int width, int height) {
        if (width < MIN_WIDTH || width > MAX_WIDTH) {
            throw new IllegalUserDataException("Bredden må ikke være under " + MIN_WIDTH + "cm eller overstige " + MAX_WIDTH + "cm");
        }
        if (height < MIN_HEIGHT || height > MAX_HEIGHT) {
            throw new IllegalUserDataException("Højden må ikke være under " + MIN_HEIGHT + "cm eller overstige " + MAX_HEIGHT + "cm");
        }
        if (length < MIN_LENGTH || length > MAX_LENGTH) {
            throw new IllegalUserDataException("Længden må ikke være under " + MIN_LENGTH + "cm eller overstige " + MAX_LENGTH + "cm");
        }
    }

    //Opretter en bestilling: gemmer carporten så den får et id, kobler carporten og kunde til orderen, gemmer ordren.
    public Order createOrder(int length, int width, int height, Customer customer) throws DatabaseException {
        Carport carport = new Carport(length, width, height);

        // 1. Hent materialer og beregn styklisten
        List<Material> materials = materialMapper.getAllMaterials();
        PartsList partsList;
        try {
            PartsListCalculator calculator = new PartsListCalculator(materials);
            partsList = calculator.calculate(carport);
        } catch (IllegalStateException e) {
            throw new DatabaseException("Kunne ikke beregne materialer til carporten. Prøv igen senere.", e.getMessage());
        }

        carport.setPartsList(partsList);

        // 2. Sæt kostpris og standard salgspris (40 % dækningsgrad -> kostpris / 0.60)
        double costPrice = Math.round(partsList.getTotalPrice() * 100.0) / 100.0;
        double defaultSalesPrice = Math.round((costPrice / 0.60) * 100.0) / 100.0;

        Order order = new Order(0, LocalDateTime.now(), OrderStatus.NEW);
        order.setCarport(carport);
        order.setCustomer(customer);
        order.setCostPrice(costPrice);
        order.setTotalPrice(defaultSalesPrice);

        // 3. Gem carport, ordre og styklistelinjer i databasen
        orderMapper.createCarport(carport);
        orderMapper.createOrder(order);
        partsListMapper.createPartsListLines(carport.getCarportId(), partsList);

        return order;
    }

    //Henter alle ordrer, der tilhører en bestemt kunde
    public List<Order> getOrdersByCustomerId(int customerId) throws DatabaseException {
        return orderMapper.getOrdersByCustomerId(customerId);
    }

    //Henter én bestemt ordre, hvis den tilhører den angivne kunde
    public Order getOrderByIdAndCustomerId(int orderId, int customerId) throws DatabaseException {
        return orderMapper.getOrderByIdAndCustomerId(orderId, customerId);
    }

    //Styklisten til en ordre (US-8 sælger, US-13 kunde efter betaling)
    public PartsList getPartsList(int carportId) throws DatabaseException {
        return partsListMapper.getPartsListByCarportId(carportId);
    }

    // US-7: Henter en ordre ud fra ordre-id'et til sælger og admin
    public Order getOrderById(int orderId) throws DatabaseException {
        return orderMapper.getOrderById(orderId);
    }

    // US-7: Tilknytter sælgeren til ordren. Returnerer false, hvis ordren allerede er taget
    public boolean takeOrder(int orderId, int sellerId) throws DatabaseException {
        return orderMapper.assignSeller(orderId, sellerId);
    }

    // Henter sælgerens egne ordrer
    public List<Order> getOrdersBySellerId(int sellerId) throws DatabaseException {
        return orderMapper.getOrdersBySellerId(sellerId);
    }

    // Henter ordrer uden en tilknyttet sælger
    public List<Order> getUnassignedOrders() throws DatabaseException {
        return orderMapper.getUnassignedOrders();
    }

    // Henter alle ordrer
    public List<Order> getAllOrders() throws DatabaseException {
        return orderMapper.getAllOrders();
    }

    // US11: Annullerer en ordre, hvis den må annulleres
    public boolean cancelOrder(int orderId, int customerId) throws DatabaseException {

        // Henter kun ordren, hvis den tilhører kunden
        Order order = orderMapper.getOrderByIdAndCustomerId(orderId, customerId);

        // Ordren findes ikke eller tilhører ikke kunden
        if (order == null) {
            return false;
        }

        // Betalte ordrer må ikke annulleres
        if (order.getIsPaid()) {
            return false;
        }

        // Kun disse ordrestatusser må annulleres
        if (order.getStatus() != OrderStatus.NEW &&
                order.getStatus() != OrderStatus.PROCESSING &&
                order.getStatus() != OrderStatus.PENDING &&
                order.getStatus() != OrderStatus.ACCEPTED) {
            return false;
        }

        // Ændrer ordrestatus til annulleret i databasen
        return orderMapper.cancelOrder(orderId, customerId);
    }

    // --- US 9 : Send tilbud ---
    public void offerValidation(OrderStatus status, double price){
        if(status != OrderStatus.PROCESSING){
            throw new IllegalUserDataException("Tilbud kan kun sendes når orderen er under behandling");
        }
        if(price <= 0){
            throw new IllegalUserDataException("Salgsprisen skal være større end 0");
        }
    }

    //Sender tilbuddet: henter orderen for at kendes dens status -> tjekker reglerne ->
    // og beder mapperen gemme pris, note og status PENDING.
    public boolean sendOffer(int orderId, int sellerId, double salesPrice, String sellerNote) throws DatabaseException{
        Order order = orderMapper.getOrderById(orderId);
        if(order == null){
            return false;
        }
        offerValidation(order.getStatus(), salesPrice);
        validateSalesPrice(order.getCostPrice(), salesPrice);
        return orderMapper.sendOffer(salesPrice, sellerNote, orderId, sellerId);
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    //Dækningsgrad
    public double calculateMinSalesPrice(double costPrice) {
        return round2(costPrice / (1.0 - MIN_MARGIN)); // 20 % -> costPrice / 0.80
    }

    public double calculateMaxSalesPrice(double costPrice) {
        return round2(costPrice / (1.0 - MAX_MARGIN)); // 40 % -> costPrice / 0.60
    }

    public double calculateMarginPercent(double costPrice, double salesPrice) {
        if (salesPrice <= 0) {
            return 0.0;
        }
        return round2(((salesPrice - costPrice) / salesPrice) * 100.0);
    }

    public void validateSalesPrice(double costPrice, double salesPrice){
        if (costPrice <= 0) {
            throw new IllegalUserDataException("Kostprisen skal være større end 0 kr.");
        }
        double minPrice = calculateMinSalesPrice(costPrice);
        double maxPrice = calculateMaxSalesPrice(costPrice);

        if (salesPrice < minPrice || salesPrice > maxPrice) {
            String minText = String.format(Locale.forLanguageTag("da-DK"), "%.2f", minPrice);
            String maxText = String.format(Locale.forLanguageTag("da-DK"), "%.2f", maxPrice);
            throw new IllegalUserDataException("Salgsprisen skal have en avance mellem 20 % og 40 % (" + minText + " kr. - " + maxText + " kr.).");
        }
    }

    // AC5 og AC6. kun sælger eller admin kan ændre pris og kun når status er processing
    public boolean canEditPrice(Order order, User user) {
        if (order == null || user == null) {
            return false;
        }
        if (order.getStatus() != OrderStatus.PROCESSING) {
            return false;
        }
        if (user.getUserType() == UserType.ADMIN) {
            return true;
        }
        return order.getSeller() != null && order.getSeller().getUserId() == user.getUserId();
    }

    // Gemmer ny salgspris efter tjek af status, adgang og 20-40 % avance
    public boolean updateSalesPrice(int orderId, User user, double newSalesPrice) throws DatabaseException {
        Order order = orderMapper.getOrderById(orderId);
        if (order == null) {
            return false;
        }

        if (order.getStatus() != OrderStatus.PROCESSING) {
            throw new IllegalUserDataException("Prisen kan kun ændres, mens ordren er under behandling.");
        }

        if (!canEditPrice(order, user)) {
            throw new IllegalUserDataException("Kun den tilknyttede sælger eller admin kan ændre prisen.");
        }

        validateSalesPrice(order.getCostPrice(), newSalesPrice);

        return orderMapper.updateSalesPrice(orderId, round2(newSalesPrice));
    }
    // --- US 10 : Accepter/afvis tilbud
    public void offerResponseValidation(OrderStatus status){
        if(status != OrderStatus.PENDING){
            throw new IllegalUserDataException("Du kan kun svare på et tilbud, når en sælger har sendt det");
        }
    }

    // --- US 10: Accepterer tilbuddet
    //Hent ordren (kun hvis den er kunden egen) tjek at den har status PENDING og bed mapperen sætte status til ACCEPTED
    public boolean acceptOffer(int orderId, int customerId) throws DatabaseException{
        Order order = orderMapper.getOrderByIdAndCustomerId(orderId, customerId);
        if(order == null){
            return false;
        }
        offerResponseValidation(order.getStatus());
        return orderMapper.acceptOffer(orderId, customerId);
    }
    //Kunden afviser tilbuddet: tjek at den har status PENDING og sæt status til CANCELLED.
    public boolean rejectOffer(int orderId, int customerId) throws DatabaseException{
        Order order = orderMapper.getOrderByIdAndCustomerId(orderId, customerId);
        if(order == null){
            return false;
        }
        offerResponseValidation(order.getStatus());
        return orderMapper.rejectOffer(orderId, customerId);
    }
    //Kunden må kun betale, når tilbuddet er accepteret (ACCEPTED)
    public void paymentValidation(OrderStatus status){
        if(status != OrderStatus.ACCEPTED){
            throw new IllegalUserDataException("Du kan kun betale, når du har accepteret tilbuddet");
        }
    }
    //Kunden betaler: hent ordren, tjek reglen, bed mapperen sætte status COMPLETED
    public boolean payOrder(int orderId, int customerId) throws DatabaseException{
        Order order = orderMapper.getOrderByIdAndCustomerId(orderId, customerId);
        if(order == null){
            return false;
        }
        paymentValidation(order.getStatus());
        return orderMapper.payOrder(orderId, customerId);
    }

}
