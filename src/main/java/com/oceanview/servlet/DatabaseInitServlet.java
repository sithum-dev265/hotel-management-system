package com.oceanview.servlet;

import com.oceanview.util.DatabaseConnection;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.Statement;

@WebListener
public class DatabaseInitServlet implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        System.out.println("=== Initializing Ocean View Resort Database ===");
        // Register observer
        com.oceanview.pattern.ReservationNotificationObserver.getInstance().addObserver(new com.oceanview.pattern.AuditLogObserver());
        com.oceanview.model.HotelManagementSystem.getInstance().start();
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement st = conn.createStatement()) {

            // Users table
            st.executeUpdate("CREATE TABLE IF NOT EXISTS users (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "username VARCHAR(50) UNIQUE NOT NULL," +
                "password VARCHAR(255) NOT NULL," +
                "email VARCHAR(100) UNIQUE NOT NULL," +
                "full_name VARCHAR(100) NOT NULL," +
                "role ENUM('ADMIN','STAFF','GUEST') DEFAULT 'GUEST'," +
                "active BOOLEAN DEFAULT TRUE," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

            // Guests table
            st.executeUpdate("CREATE TABLE IF NOT EXISTS guests (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "name VARCHAR(100) NOT NULL," +
                "address TEXT," +
                "contact_number VARCHAR(20)," +
                "email VARCHAR(100)," +
                "nic_number VARCHAR(20)," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

            // Rooms table
            st.executeUpdate("CREATE TABLE IF NOT EXISTS rooms (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "room_number VARCHAR(10) UNIQUE NOT NULL," +
                "room_type ENUM('STANDARD','DELUXE','SUITE','OCEAN_VIEW','FAMILY') NOT NULL," +
                "price_per_night DECIMAL(10,2) NOT NULL," +
                "status ENUM('AVAILABLE','OCCUPIED','MAINTENANCE') DEFAULT 'AVAILABLE'," +
                "capacity INT DEFAULT 2," +
                "amenities TEXT," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

            // Reservations table
            st.executeUpdate("CREATE TABLE IF NOT EXISTS reservations (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "reservation_number VARCHAR(20) UNIQUE NOT NULL," +
                "check_in_date DATE NOT NULL," +
                "check_out_date DATE NOT NULL," +
                "number_of_nights INT NOT NULL," +
                "total_bill DECIMAL(12,2) NOT NULL," +
                "tax_amount DECIMAL(10,2) DEFAULT 0," +
                "discount_amount DECIMAL(10,2) DEFAULT 0," +
                "status ENUM('PENDING','CONFIRMED','CHECKED_IN','CHECKED_OUT','CANCELLED') DEFAULT 'CONFIRMED'," +
                "guest_id INT NOT NULL," +
                "room_id INT NOT NULL," +
                "user_id INT NOT NULL," +
                "special_requests TEXT," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "FOREIGN KEY (guest_id) REFERENCES guests(id)," +
                "FOREIGN KEY (room_id) REFERENCES rooms(id)," +
                "FOREIGN KEY (user_id) REFERENCES users(id))");

            // Insert default admin if not exists
            try {
                String hashed = BCrypt.hashpw("Admin@123", BCrypt.gensalt(12));
                st.executeUpdate("INSERT IGNORE INTO users (username, password, email, full_name, role) " +
                    "VALUES ('admin', '" + hashed + "', 'admin@oceanviewresort.lk', 'System Administrator', 'ADMIN')");

                String staffHash = BCrypt.hashpw("Staff@123", BCrypt.gensalt(12));
                st.executeUpdate("INSERT IGNORE INTO users (username, password, email, full_name, role) " +
                    "VALUES ('staff01', '" + staffHash + "', 'staff@oceanviewresort.lk', 'Reception Staff', 'STAFF')");
            } catch (Exception e) { /* already exists */ }

            // Insert default rooms if empty
            try {
                java.sql.ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM rooms");
                rs.next();
                if (rs.getInt(1) == 0) {
                    String[][] rooms = {
                        {"101","STANDARD"},{"102","STANDARD"},{"103","STANDARD"},{"104","STANDARD"},
                        {"201","DELUXE"},{"202","DELUXE"},{"203","DELUXE"},
                        {"301","OCEAN_VIEW"},{"302","OCEAN_VIEW"},
                        {"401","SUITE"},{"402","SUITE"},
                        {"501","FAMILY"},{"502","FAMILY"}
                    };
                    double[] prices = {8500, 8500, 8500, 8500, 15000, 15000, 15000, 20000, 20000, 25000, 25000, 18000, 18000};
                    int[] caps = {2,2,2,2,2,2,2,2,2,4,4,5,5};
                    String[] amenities = {
                        "AC, TV, WiFi, Hot Water","AC, TV, WiFi, Hot Water","AC, TV, WiFi, Hot Water","AC, TV, WiFi, Hot Water",
                        "AC, Smart TV, WiFi, Minibar, Bathtub","AC, Smart TV, WiFi, Minibar, Bathtub","AC, Smart TV, WiFi, Minibar, Bathtub",
                        "AC, Smart TV, WiFi, Minibar, Ocean View Balcony","AC, Smart TV, WiFi, Minibar, Ocean View Balcony",
                        "AC, Smart TV, WiFi, Minibar, Jacuzzi, Living Room","AC, Smart TV, WiFi, Minibar, Jacuzzi, Living Room",
                        "AC, TV, WiFi, Extra Beds, Family Amenities","AC, TV, WiFi, Extra Beds, Family Amenities"
                    };
                    for (int i = 0; i < rooms.length; i++) {
                        st.executeUpdate("INSERT IGNORE INTO rooms (room_number, room_type, price_per_night, capacity, amenities) VALUES ('" +
                            rooms[i][0] + "','" + rooms[i][1] + "'," + prices[i] + "," + caps[i] + ",'" + amenities[i] + "')");
                    }
                }
            } catch (Exception e) { System.err.println("Room init: " + e.getMessage()); }

            // Audit logs table
            st.executeUpdate("CREATE TABLE IF NOT EXISTS audit_logs (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "user_id INT DEFAULT 0," +
                "action VARCHAR(100) NOT NULL," +
                "details TEXT," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

            System.out.println("=== Database Initialized Successfully ===");
        } catch (Exception e) {
            System.err.println("DB Init Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
