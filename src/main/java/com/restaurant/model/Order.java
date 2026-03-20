package com.restaurant.model;

import java.time.LocalDateTime;
import java.util.List;

public class Order {
    private int id;
    private int customerId;
    private String customerName;
    private String customerAddress;
    private List<OrderItem> items;
    private double totalAmount;
    private String status; // PENDING, CONFIRMED, PREPARING, OUT_FOR_DELIVERY, DELIVERED, CANCELLED
    private String paymentMethod; // ONLINE, CASH
    private String paymentStatus; // PAID, PENDING
    private LocalDateTime orderTime;
    private LocalDateTime deliveryTime;
    private String deliveryPersonName;

    public Order() {}

    public Order(int customerId, String customerName, String customerAddress,
                 List<OrderItem> items, double totalAmount, String paymentMethod) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.customerAddress = customerAddress;
        this.items = items;
        this.totalAmount = totalAmount;
        this.paymentMethod = paymentMethod;
        this.status = "PENDING";
        this.paymentStatus = paymentMethod.equals("ONLINE") ? "PAID" : "PENDING";
        this.orderTime = LocalDateTime.now();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getCustomerAddress() { return customerAddress; }
    public void setCustomerAddress(String customerAddress) { this.customerAddress = customerAddress; }
    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    public LocalDateTime getOrderTime() { return orderTime; }
    public void setOrderTime(LocalDateTime orderTime) { this.orderTime = orderTime; }
    public LocalDateTime getDeliveryTime() { return deliveryTime; }
    public void setDeliveryTime(LocalDateTime deliveryTime) { this.deliveryTime = deliveryTime; }
    public String getDeliveryPersonName() { return deliveryPersonName; }
    public void setDeliveryPersonName(String deliveryPersonName) { this.deliveryPersonName = deliveryPersonName; }

    public String getStatusEmoji() {
        return switch (status) {
            case "PENDING" -> "⏳";
            case "CONFIRMED" -> "✅";
            case "PREPARING" -> "👨‍🍳";
            case "OUT_FOR_DELIVERY" -> "🚴";
            case "DELIVERED" -> "✔️";
            case "CANCELLED" -> "❌";
            default -> "❓";
        };
    }
}
