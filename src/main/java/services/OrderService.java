package services;

import entities.orders.Order;
import exceptions.DatabaseException;
import persistence.ConnectionPool;
import persistence.OrderMapper;

import java.util.List;

public class OrderService {

    private final ConnectionPool connectionPool;
    private final OrderMapper orderMapper;

    public OrderService(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
        this.orderMapper = new OrderMapper(connectionPool);
    }

    //Henter alle ordrer, der tilhører en bestemt kunde
    public List<Order> getOrdersByCustomerId(int customerId) throws DatabaseException {
        return orderMapper.getOrdersByCustomerId(customerId);
    }

    //Henter én bestemt ordre, hvis den tilhører den angivne kunde
    public Order getOrderByIdAndCustomerId(int orderId, int customerId) throws DatabaseException {
        return orderMapper.getOrderByIdAndCustomerId(orderId, customerId);
    }

    //Henter alle ordrer til sælgerens ordreoversigt
    public List<Order> getAllOrders() throws DatabaseException {
        return orderMapper.getAllOrders();
    }
}
