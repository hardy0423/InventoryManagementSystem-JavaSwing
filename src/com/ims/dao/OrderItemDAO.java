package com.ims.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import com.ims.model.OrderItem;

public class OrderItemDAO {

    public void addOrderItem(OrderItem item) {
        String sql = "INSERT INTO order_items (order_id, product_id, quantity) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, item.getOrderId());
            ps.setInt(2, item.getProductId());
            ps.setInt(3, item.getQuantity());

            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<OrderItem> getItemsByOrderId(int orderId) {
        List<OrderItem> items = new ArrayList<>();
        String sql = "SELECT * FROM order_items WHERE order_id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                items.add(
                        new OrderItem(
                                rs.getInt("id"),
                                rs.getInt("order_id"),
                                rs.getInt("product_id"),
                                rs.getInt("quantity")
                        )
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return items;
    }
}