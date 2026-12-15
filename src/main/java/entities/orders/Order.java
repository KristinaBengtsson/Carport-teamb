package entities.orders;

import entities.users.Customer;
import entities.users.Seller;
import enums.OrderStatus;

import java.time.LocalDateTime;

public class Order {
    private int orderId;
    private Customer customer;
    private Seller seller;
    private Carport carport;
    private OrderStatus status;
    private Double totalPrice;
    private LocalDateTime date;
    private double costPrice;
    private boolean isPaid;
    private String sellerNote;


    public Order(int orderId, LocalDateTime date, Double totalPrice, OrderStatus status, Carport carport, Seller seller, Customer customer) {
        this.orderId = orderId;
        this.date = date;
        this.totalPrice = totalPrice;
        this.status = status;
        this.carport = carport;
        this.seller = seller;
        this.customer = customer;
    }

    public Order(int orderId, LocalDateTime date, OrderStatus status) {
        this.orderId = orderId;
        this.date = date;
        this.status = status;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public Double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(Double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public Carport getCarport() {
        return carport;
    }

    public void setCarport(Carport carport) {
        this.carport = carport;
    }

    public Seller getSeller() {
        return seller;
    }

    public void setSeller(Seller seller) {
        this.seller = seller;
    }

    public double getCostPrice() { return costPrice; }

    public void setCostPrice(double costPrice) { this.costPrice = costPrice; }

    public boolean getIsPaid() {
        return isPaid;
    }

    public void setIsPaid(boolean isPaid) {
        this.isPaid = isPaid;
    }
    
    public String getSellerNote(){
        return sellerNote;
    }
    public void setSellerNote(String sellerNote){
        this.sellerNote = sellerNote;
    }
}
