package services;

import entities.orders.Order;
import persistence.OrderMapper;

import java.util.List;

public class OrderService {

    private final OrderMapper orderMapper;

    public OrderService(OrderMapper orderMapper) {
        this.orderMapper = orderMapper;
    }

    public List<Order> getOrdersByCustomerId(int customerId) {
        return orderMapper.getOrdersByCustomerId(customerId);
    }

    public Order getOrderByIdAndCustomerId(int orderId, int customerId) {
        return orderMapper.getOrderByIdAndCustomerId(orderId, customerId);
    }
}