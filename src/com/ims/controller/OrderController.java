package com.ims.controller;

import java.util.List;

import com.ims.dao.OrderDAO;
import com.ims.dao.OrderItemDAO;
import com.ims.model.Order;
import com.ims.model.OrderItem;

public class OrderController {

    private OrderDAO orderDAO;
    private OrderItemDAO orderItemDAO;

    public OrderController() {
        this.orderDAO = new OrderDAO();
        this.orderItemDAO = new OrderItemDAO();
    }

    // Créer une commande + retourner son ID
    public int createOrder(Order order) {
        return orderDAO.addOrder(order);
    }

    public void addOrderItem(OrderItem item) {
        orderItemDAO.addOrderItem(item);
    }

    public List<Order> getAllOrders() {
        return orderDAO.getAllOrders();
    }

    public List<OrderItem> getOrderItems(int orderId) {
        return orderItemDAO.getItemsByOrderId(orderId);
    }

    public void deleteOrder(int orderId) {
        orderDAO.deleteOrder(orderId);
    }
}