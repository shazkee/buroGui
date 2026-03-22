package User;

import config.OrderManager;
import config.Session;
import config.config;
import javax.swing.JOptionPane;

public class userOrders extends javax.swing.JFrame {

    private boolean accessGranted;

    public userOrders() {
        initComponents();
        accessGranted = Session.ensureAccess(this, "User");
        if (!accessGranted) {
            return;
        }

        loadOrders();
        setupSelection();
    }

    @Override
    public void setVisible(boolean b) {
        if (b && !accessGranted) {
            return;
        }
        if (b && accessGranted) {
            loadOrders();
            ordersTable.clearSelection();
            orderItemsTable.setModel(new javax.swing.table.DefaultTableModel());
            statusLabel.setText("Select an order to view its items.");
        }
        super.setVisible(b);
    }

    private void setupSelection() {
        ordersTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }

            int row = ordersTable.getSelectedRow();
            if (row < 0) {
                orderItemsTable.setModel(new javax.swing.table.DefaultTableModel());
                statusLabel.setText("Select an order to view its items.");
                return;
            }

            String orderNo = getSelectedOrderNo(false);
            if (orderNo == null) {
                return;
            }

            loadOrderItems(orderNo);
            statusLabel.setText("Viewing order " + orderNo + ".");
        });
    }

    private void loadOrders() {
        config con = new config();
        String sql = "SELECT o_order_no AS 'Order No', o_total AS Total, o_status AS Status, o_created_at AS 'Created At' "
                + "FROM tbl_order WHERE o_username = ? ORDER BY o_id DESC";
        con.displayData(sql, ordersTable, Session.getUsername());
    }

    private void loadOrderItems(String orderNo) {
        config con = new config();
        String sql = "SELECT p_name AS Product, p_price AS Price, qty AS Quantity, subtotal AS Subtotal "
                + "FROM tbl_order_item WHERE o_order_no = ?";
        con.displayData(sql, orderItemsTable, orderNo);
    }

    private String getSelectedOrderNo(boolean showMessage) {
        int row = ordersTable.getSelectedRow();
        if (row < 0) {
            if (showMessage) {
                JOptionPane.showMessageDialog(this, "Select an order from the table first.");
            }
            return null;
        }
        return ordersTable.getValueAt(row, 0).toString();
    }

    private String getSelectedOrderStatus() {
        int row = ordersTable.getSelectedRow();
        if (row < 0) {
            return null;
        }
        return ordersTable.getValueAt(row, 2).toString();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        panelHome = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        panelProduct = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        panelOrders = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        panelProfile = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        panelLogout = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        refreshBtn = new javax.swing.JButton();
        cancelBtn = new javax.swing.JButton();
        statusLabel = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        ordersTable = new javax.swing.JTable();
        jLabel7 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        orderItemsTable = new javax.swing.JTable();
        jLabel9 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 102, 102));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Picture2.png"))); // NOI18N
        jPanel1.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, -10, -1, -1));

        panelHome.setBackground(new java.awt.Color(255, 102, 102));
        panelHome.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                panelHomeMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                panelHomeMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                panelHomeMouseExited(evt);
            }
        });
        panelHome.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel4.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        jLabel4.setText("Home");
        panelHome.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 10, -1, 20));

        jPanel1.add(panelHome, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 30, 90, 40));

        panelProduct.setBackground(new java.awt.Color(255, 102, 102));
        panelProduct.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                panelProductMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                panelProductMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                panelProductMouseExited(evt);
            }
        });
        panelProduct.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel2.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        jLabel2.setText("Product");
        panelProduct.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, -1));

        jPanel1.add(panelProduct, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 30, 90, 40));

        panelOrders.setBackground(new java.awt.Color(0, 153, 255));
        panelOrders.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                panelOrdersMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                panelOrdersMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                panelOrdersMouseExited(evt);
            }
        });
        panelOrders.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel8.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        jLabel8.setText("Orders");
        panelOrders.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 10, -1, -1));

        jPanel1.add(panelOrders, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 30, 90, 40));

        panelProfile.setBackground(new java.awt.Color(255, 102, 102));
        panelProfile.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                panelProfileMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                panelProfileMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                panelProfileMouseExited(evt);
            }
        });
        panelProfile.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel5.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        jLabel5.setText("Profile");
        panelProfile.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 10, -1, -1));

        jPanel1.add(panelProfile, new org.netbeans.lib.awtextra.AbsoluteConstraints(520, 30, 90, 40));

        panelLogout.setBackground(new java.awt.Color(255, 102, 102));
        panelLogout.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                panelLogoutMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                panelLogoutMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                panelLogoutMouseExited(evt);
            }
        });
        panelLogout.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 5, 5));

        jLabel6.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        jLabel6.setText("Logout");
        panelLogout.add(jLabel6);

        jPanel1.add(panelLogout, new org.netbeans.lib.awtextra.AbsoluteConstraints(680, 30, 90, 40));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 850, 90));

        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel3.setFont(new java.awt.Font("Times New Roman", 1, 30)); // NOI18N
        jLabel3.setText("My Orders");
        jPanel2.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 10, -1, -1));

        refreshBtn.setText("Refresh");
        refreshBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                refreshBtnActionPerformed(evt);
            }
        });
        jPanel2.add(refreshBtn, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 50, 90, 30));

        cancelBtn.setText("Cancel Order");
        cancelBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cancelBtnActionPerformed(evt);
            }
        });
        jPanel2.add(cancelBtn, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 50, 120, 30));

        statusLabel.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        statusLabel.setText("Select an order to view its items.");
        jPanel2.add(statusLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 90, 780, 20));

        ordersTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(ordersTable);

        jPanel2.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 140, 810, 120));

        jLabel7.setFont(new java.awt.Font("Times New Roman", 1, 16)); // NOI18N
        jLabel7.setText("Orders");
        jPanel2.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 115, -1, -1));

        orderItemsTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane2.setViewportView(orderItemsTable);

        jPanel2.add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 300, 810, 90));

        jLabel9.setFont(new java.awt.Font("Times New Roman", 1, 16)); // NOI18N
        jLabel9.setText("Order Items");
        jPanel2.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 275, -1, -1));

        getContentPane().add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 90, 850, 410));

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void panelHomeMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelHomeMouseClicked
        userDashboard ud = new userDashboard();
        ud.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_panelHomeMouseClicked

    private void panelHomeMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelHomeMouseEntered
        panelHome.setBackground(new java.awt.Color(0, 153, 255));
    }//GEN-LAST:event_panelHomeMouseEntered

    private void panelHomeMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelHomeMouseExited
        panelHome.setBackground(new java.awt.Color(255, 102, 102));
    }//GEN-LAST:event_panelHomeMouseExited

    private void panelProductMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelProductMouseClicked
        userProduct up = new userProduct();
        up.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_panelProductMouseClicked

    private void panelProductMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelProductMouseEntered
        panelProduct.setBackground(new java.awt.Color(0, 153, 255));
    }//GEN-LAST:event_panelProductMouseEntered

    private void panelProductMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelProductMouseExited
        panelProduct.setBackground(new java.awt.Color(255, 102, 102));
    }//GEN-LAST:event_panelProductMouseExited

    private void panelOrdersMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelOrdersMouseClicked
        loadOrders();
        ordersTable.clearSelection();
        orderItemsTable.setModel(new javax.swing.table.DefaultTableModel());
        statusLabel.setText("Orders refreshed.");
    }//GEN-LAST:event_panelOrdersMouseClicked

    private void panelOrdersMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelOrdersMouseEntered
        panelOrders.setBackground(new java.awt.Color(0, 153, 255));
    }//GEN-LAST:event_panelOrdersMouseEntered

    private void panelOrdersMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelOrdersMouseExited
        panelOrders.setBackground(new java.awt.Color(0, 153, 255));
    }//GEN-LAST:event_panelOrdersMouseExited

    private void panelProfileMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelProfileMouseClicked
        userProfile up = new userProfile();
        up.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_panelProfileMouseClicked

    private void panelProfileMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelProfileMouseEntered
        panelProfile.setBackground(new java.awt.Color(0, 153, 255));
    }//GEN-LAST:event_panelProfileMouseEntered

    private void panelProfileMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelProfileMouseExited
        panelProfile.setBackground(new java.awt.Color(255, 102, 102));
    }//GEN-LAST:event_panelProfileMouseExited

    private void panelLogoutMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelLogoutMouseClicked
        Session.logout(this);
    }//GEN-LAST:event_panelLogoutMouseClicked

    private void panelLogoutMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelLogoutMouseEntered
        panelLogout.setBackground(new java.awt.Color(0, 153, 255));
    }//GEN-LAST:event_panelLogoutMouseEntered

    private void panelLogoutMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelLogoutMouseExited
        panelLogout.setBackground(new java.awt.Color(255, 102, 102));
    }//GEN-LAST:event_panelLogoutMouseExited

    private void refreshBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_refreshBtnActionPerformed
        loadOrders();
        ordersTable.clearSelection();
        orderItemsTable.setModel(new javax.swing.table.DefaultTableModel());
        statusLabel.setText("Orders refreshed.");
    }//GEN-LAST:event_refreshBtnActionPerformed

    private void cancelBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cancelBtnActionPerformed
        String orderNo = getSelectedOrderNo(true);
        if (orderNo == null) {
            return;
        }

        String currentStatus = getSelectedOrderStatus();
        if (!"Pending".equalsIgnoreCase(currentStatus)) {
            JOptionPane.showMessageDialog(this, "Only pending orders can be cancelled.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Cancel order " + orderNo + "?",
                "Confirm Cancel",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String message = OrderManager.cancelOrder(orderNo);
        if (message != null) {
            JOptionPane.showMessageDialog(this, message);
            return;
        }

        JOptionPane.showMessageDialog(this, "Order " + orderNo + " cancelled successfully.");
        loadOrders();
        loadOrderItems(orderNo);
        statusLabel.setText("Cancelled order " + orderNo + ".");
    }//GEN-LAST:event_cancelBtnActionPerformed

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new userOrders().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton cancelBtn;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable orderItemsTable;
    private javax.swing.JTable ordersTable;
    private javax.swing.JPanel panelHome;
    private javax.swing.JPanel panelLogout;
    private javax.swing.JPanel panelOrders;
    private javax.swing.JPanel panelProduct;
    private javax.swing.JPanel panelProfile;
    private javax.swing.JButton refreshBtn;
    private javax.swing.JLabel statusLabel;
    // End of variables declaration//GEN-END:variables
}
