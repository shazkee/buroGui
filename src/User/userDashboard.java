package User;

import config.CartManager;
import config.Session;
import config.config;
import java.awt.Color;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

/**
 *
 * @author Nino
 */
public class userDashboard extends javax.swing.JFrame {

    private boolean accessGranted;
    private boolean dashboardBuilt;
    private JLabel welcomeLabel;
    private JLabel productsValueLabel;
    private JLabel cartValueLabel;
    private JLabel ordersValueLabel;
    private JLabel pendingValueLabel;
    private JTable recentOrdersTable;
    private JScrollPane recentOrdersScroll;

    /**
     * Creates new form userDashboars
     */
    public userDashboard() {
        initComponents();
        accessGranted = Session.ensureAccess(this, "User");
        if (!accessGranted) {
            return;
        }
        setupDashboardWidgets();
        loadDashboardData();
    }

    @Override
    public void setVisible(boolean b) {
        if (b && !accessGranted) {
            return;
        }
        if (b && accessGranted) {
            loadDashboardData();
        }
        super.setVisible(b);
    }

    private void setupDashboardWidgets() {
        if (dashboardBuilt) {
            return;
        }

        jLabel3.setVisible(false);

        welcomeLabel = new JLabel("Welcome");
        welcomeLabel.setFont(new java.awt.Font("Times New Roman", 1, 24));
        getContentPane().add(welcomeLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 110, 360, 30));

        productsValueLabel = createStatCard("Available Products", 30, 160);
        cartValueLabel = createStatCard("Cart Items", 220, 160);
        ordersValueLabel = createStatCard("My Orders", 410, 160);
        pendingValueLabel = createStatCard("Pending Orders", 600, 160);

        JLabel recentLabel = new JLabel("Recent Orders");
        recentLabel.setFont(new java.awt.Font("Times New Roman", 1, 20));
        getContentPane().add(recentLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 275, 180, 25));

        recentOrdersTable = new JTable();
        recentOrdersTable.setRowHeight(24);
        recentOrdersScroll = new JScrollPane(recentOrdersTable);
        recentOrdersScroll.setBorder(BorderFactory.createLineBorder(new Color(210, 210, 210)));
        getContentPane().add(recentOrdersScroll, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 310, 740, 160));

        dashboardBuilt = true;
    }

    private JLabel createStatCard(String title, int x, int y) {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(new Color(210, 210, 210)));
        card.setLayout(null);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new java.awt.Font("Times New Roman", 1, 16));
        titleLabel.setBounds(15, 12, 150, 24);
        card.add(titleLabel);

        JLabel valueLabel = new JLabel("0");
        valueLabel.setFont(new java.awt.Font("Times New Roman", 1, 26));
        valueLabel.setForeground(new Color(255, 102, 102));
        valueLabel.setBounds(15, 42, 150, 32);
        card.add(valueLabel);

        getContentPane().add(card, new org.netbeans.lib.awtextra.AbsoluteConstraints(x, y, 170, 90));
        return valueLabel;
    }

    private void loadDashboardData() {
        if (!accessGranted || !dashboardBuilt) {
            return;
        }

        welcomeLabel.setText("Welcome, " + Session.getFullName());
        productsValueLabel.setText(String.valueOf(fetchCount(
                "SELECT COUNT(*) FROM tbl_product WHERE p_status = 'Available' AND p_stock > 0"
        )));
        cartValueLabel.setText(String.valueOf(CartManager.getTotalQuantity()));
        ordersValueLabel.setText(String.valueOf(fetchCount(
                "SELECT COUNT(*) FROM tbl_order WHERE o_username = ?",
                Session.getUsername()
        )));
        pendingValueLabel.setText(String.valueOf(fetchCount(
                "SELECT COUNT(*) FROM tbl_order WHERE o_username = ? AND o_status = 'Pending'",
                Session.getUsername()
        )));

        config con = new config();
        con.displayData(
                "SELECT o_order_no AS 'Order No', o_total AS Total, o_status AS Status, o_created_at AS 'Created At' "
                + "FROM tbl_order WHERE o_username = ? ORDER BY o_id DESC LIMIT 8",
                recentOrdersTable,
                Session.getUsername()
        );
    }

    private int fetchCount(String sql, Object... params) {
        try (Connection conn = config.connectDB();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            for (int i = 0; i < params.length; i++) {
                pst.setObject(i + 1, params[i]);
            }

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (Exception e) {
            System.out.println("Dashboard stats error: " + e.getMessage());
        }
        return 0;
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        panelHome = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        panelProduct = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        panelProfile = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        panelOrders = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        panelLogout = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();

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

        jPanel1.add(panelProfile, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 30, 90, 40));

        panelOrders.setBackground(new java.awt.Color(255, 102, 102));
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

        jPanel1.add(panelOrders, new org.netbeans.lib.awtextra.AbsoluteConstraints(520, 30, 90, 40));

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

        jLabel6.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        jLabel6.setText("Logout");
        panelLogout.add(jLabel6);

        jPanel1.add(panelLogout, new org.netbeans.lib.awtextra.AbsoluteConstraints(680, 30, 90, 40));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 800, 90));

        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Picture1.png"))); // NOI18N
        jLabel3.setText("jLabel3");
        getContentPane().add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(270, 190, 220, 190));

        setSize(new java.awt.Dimension(816, 539));
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void panelHomeMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelHomeMouseEntered
        panelHome.setBackground(new java.awt.Color(0, 153, 255)); // Hover text color (blue)
       // jLabel12.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
    }//GEN-LAST:event_panelHomeMouseEntered

    private void panelHomeMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelHomeMouseExited
        panelHome.setBackground(new java.awt.Color(255,102,102));
        
    }//GEN-LAST:event_panelHomeMouseExited

    private void panelProductMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelProductMouseEntered
         panelProduct.setBackground(new java.awt.Color(0, 153, 255));
    }//GEN-LAST:event_panelProductMouseEntered

    private void panelProductMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelProductMouseExited
        panelProduct.setBackground(new java.awt.Color(255,102,102));
    }//GEN-LAST:event_panelProductMouseExited

    private void panelProfileMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelProfileMouseEntered
        panelProfile.setBackground(new java.awt.Color(0, 153, 255));
    }//GEN-LAST:event_panelProfileMouseEntered

    private void panelProfileMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelProfileMouseExited
        panelProfile.setBackground(new java.awt.Color(255,102,102));
    }//GEN-LAST:event_panelProfileMouseExited

    private void panelLogoutMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelLogoutMouseEntered
        panelLogout.setBackground(new java.awt.Color(0, 153, 255));
    }//GEN-LAST:event_panelLogoutMouseEntered

    private void panelLogoutMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelLogoutMouseExited
        panelLogout.setBackground(new java.awt.Color(255,102,102));
    }//GEN-LAST:event_panelLogoutMouseExited

    private void panelProfileMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelProfileMouseClicked
        userProfile up = new userProfile();
        up.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_panelProfileMouseClicked

    private void panelHomeMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelHomeMouseClicked
        loadDashboardData();
    }//GEN-LAST:event_panelHomeMouseClicked

    private void panelLogoutMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelLogoutMouseClicked
        Session.logout(this);
    }//GEN-LAST:event_panelLogoutMouseClicked

    private void panelProductMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelProductMouseClicked
       userProduct upr = new userProduct();
       upr.setVisible(true);
       this.dispose();
    }//GEN-LAST:event_panelProductMouseClicked

    private void panelOrdersMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelOrdersMouseClicked
        userOrders orders = new userOrders();
        orders.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_panelOrdersMouseClicked

    private void panelOrdersMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelOrdersMouseEntered
        panelOrders.setBackground(new java.awt.Color(0, 153, 255));
    }//GEN-LAST:event_panelOrdersMouseEntered

    private void panelOrdersMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelOrdersMouseExited
        panelOrders.setBackground(new java.awt.Color(255,102,102));
    }//GEN-LAST:event_panelOrdersMouseExited

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(userDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(userDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(userDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(userDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new userDashboard().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel panelHome;
    private javax.swing.JPanel panelLogout;
    private javax.swing.JPanel panelOrders;
    private javax.swing.JPanel panelProduct;
    private javax.swing.JPanel panelProfile;
    // End of variables declaration//GEN-END:variables
}
