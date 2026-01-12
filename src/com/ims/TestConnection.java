package com.ims;

import java.sql.Connection;

import com.ims.dao.DBConnection;

public class TestConnection {
    public static void main(String[] args) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            System.out.println("Connexion OK !");
        } else {
            System.out.println("Connexion échouée !");
        }
    }
}