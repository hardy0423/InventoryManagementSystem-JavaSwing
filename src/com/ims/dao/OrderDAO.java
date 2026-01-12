package com.ims.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import com.ims.model.Order;

public class OrderDAO {

    public int addOrder(Order order) {
        String sql = "INSERT INTO orders (customer_id, order_date) VALUES (?, ?)";
        int generatedId = -1;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, order.getCustomerId());
            ps.setDate(2, new java.sql.Date(order.getOrderDate().getTime()));
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                generatedId = rs.getInt(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return generatedId;
    }

    public List<Order> getAllOrders() {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                orders.add(
                        new Order(
                                rs.getInt("id"),
                                rs.getInt("customer_id"),
                                rs.getDate("order_date")
                        )
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return orders;
    }

    public void deleteOrder(int id) {
        String sql = "DELETE FROM orders WHERE id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}