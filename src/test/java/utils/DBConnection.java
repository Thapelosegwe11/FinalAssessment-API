package utils;

import commons.Routes;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import static org.hamcrest.Matchers.notNullValue;

public class DBConnection {

     public static Connection getConnection() throws SQLException {

         String dbURL = Routes.DB_URL;
         String dbUsername = Routes.DB_USERNAME;
         String dbPassword = Routes.DB_PASSWORD;

         return DriverManager.getConnection(dbURL,dbUsername,dbPassword);
     }

     public static void insertUserDetails(String email, String password) throws SQLException {
         try (Connection connection = getConnection()){
             String sql = "INSERT INTO DoNotTouch (email, password) VALUES (?, ?)";
             try (var ps = connection.prepareStatement(sql)){
                 ps.setString(1, email);
                 ps.setString(2, password);
                 ps.executeUpdate();

             }
         }
     }

}
