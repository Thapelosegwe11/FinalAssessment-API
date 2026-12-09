package utils;

import commons.Routes;

import java.sql.*;

import static org.hamcrest.Matchers.notNullValue;

public class DBConnection {
    
    public static String emailFromDB;
    public static String passwordFromDB;

     public static Connection getConnection() throws SQLException {

         String dbURL = Routes.DB_URL;
         String dbUsername = Routes.DB_USERNAME;
         String dbPassword = Routes.DB_PASSWORD;

         return DriverManager.getConnection(dbURL,dbUsername,dbPassword);
     }

     public static void insertUserDetails(String email, String password) throws SQLException {
         try (Connection connection = getConnection()){
             try (PreparedStatement ps = connection.prepareStatement
                     ("INSERT INTO DoNotTouch (email, password) VALUES (?, ?)", PreparedStatement.RETURN_GENERATED_KEYS)){
                 ps.setString(1, email);
                 ps.setString(2, password);
                 ps.executeUpdate();
                 
                 try (ResultSet generatedKeys = ps.getGeneratedKeys()){
                     if (generatedKeys.next()){
                         System.out.println("Generated Keys: " + generatedKeys.getString(1));
                            }
                    }
                 } catch (SQLException e){
                 System.out.println("Error inserting values: " + e.getMessage());
             }
         }
     }
     
     public static void getUserDetails(String userEmail) throws  SQLException {
         try (Connection connection = getConnection()){
             try (PreparedStatement ps = connection.prepareStatement("SELECT * FROM DoNotTouch WHERE email = ? ")){
                 ps.setString(1, userEmail);
                 try (ResultSet resultSet = ps.executeQuery()){
                     while (resultSet.next()){
                          emailFromDB = resultSet.getString("email");
                          passwordFromDB = resultSet.getString("password");
                         System.out.println("Email from DB: " + emailFromDB + ", Password from DB: " + passwordFromDB);
                     }
                 }
             }catch (SQLException e){
                 System.out.println("Error executing query: " + e.getMessage());
             }
             
         }
     } 

}
