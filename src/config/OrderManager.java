package config;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class OrderManager {

    private OrderManager() {
    }

    public static String completeOrder(String orderNo) {
        return updateOrderStatus(orderNo, "Completed");
    }

    public static String cancelOrder(String orderNo) {
        return updateOrderStatus(orderNo, "Cancelled");
    }

    private static String updateOrderStatus(String orderNo, String newStatus) {
        if (orderNo == null || orderNo.trim().isEmpty()) {
            return "Invalid order number.";
        }

        try (Connection conn = config.connectDB()) {
            if (conn == null) {
                return "Unable to connect to the database.";
            }

            conn.setAutoCommit(false);

            try {
                String currentStatus = fetchCurrentStatus(conn, orderNo);
                if (currentStatus == null) {
                    conn.rollback();
                    return "Order not found.";
                }

                if ("Completed".equalsIgnoreCase(newStatus)) {
                    String validationMessage = validateCompletion(currentStatus);
                    if (validationMessage != null) {
                        conn.rollback();
                        return validationMessage;
                    }

                    if (!saveOrderStatus(conn, orderNo, "Completed")) {
                        conn.rollback();
                        return "Unable to complete the order.";
                    }
                } else if ("Cancelled".equalsIgnoreCase(newStatus)) {
                    String validationMessage = validateCancellation(currentStatus);
                    if (validationMessage != null) {
                        conn.rollback();
                        return validationMessage;
                    }

                    String restoreMessage = restoreOrderStock(conn, orderNo);
                    if (restoreMessage != null) {
                        conn.rollback();
                        return restoreMessage;
                    }

                    if (!saveOrderStatus(conn, orderNo, "Cancelled")) {
                        conn.rollback();
                        return "Unable to cancel the order.";
                    }
                } else {
                    conn.rollback();
                    return "Unsupported order status update.";
                }

                conn.commit();
                return null;
            } catch (Exception e) {
                conn.rollback();
                return "Order update error: " + e.getMessage();
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (Exception e) {
            return "Order update error: " + e.getMessage();
        }
    }

    private static String fetchCurrentStatus(Connection conn, String orderNo) throws Exception {
        String sql = "SELECT o_status FROM tbl_order WHERE o_order_no = ?";

        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, orderNo);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("o_status");
                }
            }
        }

        return null;
    }

    private static String validateCompletion(String currentStatus) {
        if ("Completed".equalsIgnoreCase(currentStatus)) {
            return "Order is already completed.";
        }

        if ("Cancelled".equalsIgnoreCase(currentStatus)) {
            return "Cancelled orders cannot be completed.";
        }

        if (!"Pending".equalsIgnoreCase(currentStatus)) {
            return "Only pending orders can be completed.";
        }

        return null;
    }

    private static String validateCancellation(String currentStatus) {
        if ("Cancelled".equalsIgnoreCase(currentStatus)) {
            return "Order is already cancelled.";
        }

        if ("Completed".equalsIgnoreCase(currentStatus)) {
            return "Completed orders cannot be cancelled.";
        }

        if (!"Pending".equalsIgnoreCase(currentStatus)) {
            return "Only pending orders can be cancelled.";
        }

        return null;
    }

    private static String restoreOrderStock(Connection conn, String orderNo) throws Exception {
        String itemSql = "SELECT p_id, qty FROM tbl_order_item WHERE o_order_no = ?";
        String stockSql = "UPDATE tbl_product SET p_stock = p_stock + ?, p_status = 'Available' WHERE p_id = ?";

        boolean hasItems = false;

        try (PreparedStatement itemPst = conn.prepareStatement(itemSql);
             PreparedStatement stockPst = conn.prepareStatement(stockSql)) {

            itemPst.setString(1, orderNo);

            try (ResultSet rs = itemPst.executeQuery()) {
                while (rs.next()) {
                    hasItems = true;
                    stockPst.setInt(1, rs.getInt("qty"));
                    stockPst.setInt(2, rs.getInt("p_id"));

                    if (stockPst.executeUpdate() == 0) {
                        return "Unable to restore stock for one of the order items.";
                    }
                }
            }
        }

        if (!hasItems) {
            return "Order has no items to restore.";
        }

        return null;
    }

    private static boolean saveOrderStatus(Connection conn, String orderNo, String status) throws Exception {
        String sql = "UPDATE tbl_order SET o_status = ? WHERE o_order_no = ?";

        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, status);
            pst.setString(2, orderNo);
            return pst.executeUpdate() > 0;
        }
    }
}
