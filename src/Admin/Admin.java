
package Admin;

import config.Session;
import config.config;
import java.awt.Color;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

public class Admin extends javax.swing.JFrame {

    private boolean accessGranted;
    private boolean dashboardBuilt;
    private JLabel welcomeLabel;
    private JLabel usersValueLabel;
    private JLabel approvedValueLabel;
    private JLabel productsValueLabel;
    private JLabel pendingOrdersValueLabel;
    private JTable recentOrdersTable;
    private JScrollPane recentOrdersScroll;

    public Admin() {
        initComponents();
        accessGranted = Session.ensureAccess(this, "Admin");
        if (!accessGranted) {
            return;
        }
        setupDashboardWidgets();
        loadUserProfile();
        loadDashboardData();
    }

    @Override
    public void setVisible(boolean b) {
        if (b && !accessGranted) {
            return;
        }
        if (b && accessGranted) {
            loadUserProfile();
            loadDashboardData();
        }
        super.setVisible(b);
    }

    private void setupDashboardWidgets() {
        if (dashboardBuilt) {
            return;
        }

        jLabel9.setVisible(false);

        welcomeLabel = new JLabel("Admin Overview");
        welcomeLabel.setFont(new java.awt.Font("Times New Roman", 1, 24));
        jPanel2.add(welcomeLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 80, 360, 30));

        usersValueLabel = createStatCard("Registered Users", 210, 250);
        approvedValueLabel = createStatCard("Approved Users", 360, 250);
        productsValueLabel = createStatCard("Products", 510, 250);
        pendingOrdersValueLabel = createStatCard("Pending Orders", 660, 250);

        JLabel recentLabel = new JLabel("Recent Orders");
        recentLabel.setFont(new java.awt.Font("Times New Roman", 1, 20));
        jPanel2.add(recentLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 350, 180, 24));

        recentOrdersTable = new JTable();
        recentOrdersTable.setRowHeight(22);
        recentOrdersScroll = new JScrollPane(recentOrdersTable);
        recentOrdersScroll.setBorder(BorderFactory.createLineBorder(new Color(210, 210, 210)));
        jPanel2.add(recentOrdersScroll, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 380, 590, 100));

        dashboardBuilt = true;
    }

    private JLabel createStatCard(String title, int x, int y) {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(new Color(210, 210, 210)));
        card.setLayout(null);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new java.awt.Font("Times New Roman", 1, 15));
        titleLabel.setBounds(10, 10, 130, 22);
        card.add(titleLabel);

        JLabel valueLabel = new JLabel("0");
        valueLabel.setFont(new java.awt.Font("Times New Roman", 1, 24));
        valueLabel.setForeground(new Color(255, 102, 102));
        valueLabel.setBounds(10, 38, 120, 28);
        card.add(valueLabel);

        jPanel2.add(card, new org.netbeans.lib.awtextra.AbsoluteConstraints(x, y, 135, 80));
        return valueLabel;
    }

    private void loadUserProfile() {
        String sql = "SELECT u_fname, u_email, u_role FROM tbl_user WHERE u_uname = ?";
        try (Connection conn = config.connectDB();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, Session.getUsername());
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                lbNameText.setText(rs.getString("u_fname"));
                lbEmailText.setText(rs.getString("u_email"));
                lbRoleText.setText(rs.getString("u_role"));
                welcomeLabel.setText("Welcome, " + rs.getString("u_fname"));
            } else {
                JOptionPane.showMessageDialog(this, "User not found!");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading profile: " + e.getMessage());
        }
    }

    private void loadDashboardData() {
        if (!accessGranted || !dashboardBuilt) {
            return;
        }

        usersValueLabel.setText(String.valueOf(fetchCount("SELECT COUNT(*) FROM tbl_user")));
        approvedValueLabel.setText(String.valueOf(fetchCount(
                "SELECT COUNT(*) FROM tbl_user WHERE u_status = 'Approve'"
        )));
        productsValueLabel.setText(String.valueOf(fetchCount("SELECT COUNT(*) FROM tbl_product")));
        pendingOrdersValueLabel.setText(String.valueOf(fetchCount(
                "SELECT COUNT(*) FROM tbl_order WHERE o_status = 'Pending'"
        )));

        config con = new config();
        con.displayData(
                "SELECT o_order_no AS 'Order No', o_customer_name AS Customer, o_total AS Total, o_status AS Status "
                + "FROM tbl_order ORDER BY o_id DESC LIMIT 6",
                recentOrdersTable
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
            System.out.println("Admin dashboard stats error: " + e.getMessage());
        }
        return 0;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel2 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        userBtn = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jPanel8 = new javax.swing.JPanel();
        userBtn1 = new javax.swing.JLabel();
        jPanel9 = new javax.swing.JPanel();
        userBtn2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        lbRole = new javax.swing.JLabel();
        lbName = new javax.swing.JLabel();
        lbEmail = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        lbNameText = new javax.swing.JLabel();
        lbRoleText = new javax.swing.JLabel();
        lbEmailText = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setBackground(new java.awt.Color(204, 204, 204));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel3.setBackground(new java.awt.Color(255, 102, 102));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/image1.png"))); // NOI18N
        jLabel1.setText("jLabel1");
        jPanel3.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 10, 130, 110));
        jPanel3.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 150, -1, -1));
        jPanel3.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 150, -1, -1));

        jPanel1.setBackground(new java.awt.Color(255, 102, 102));
        jPanel1.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        jPanel1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jPanel1MouseClicked(evt);
            }
        });
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        userBtn.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        userBtn.setText("Users");
        userBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                userBtnMouseClicked(evt);
            }
        });
        jPanel1.add(userBtn, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 10, 40, -1));

        jPanel3.add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 210, 100, 40));

        jPanel5.setBackground(new java.awt.Color(255, 102, 102));
        jPanel5.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        jPanel5.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jPanel5MouseEntered(evt);
            }
        });
        jPanel5.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel7.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        jLabel7.setText("Dashboard");
        jPanel5.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 10, 70, -1));

        jPanel3.add(jPanel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 150, 100, 40));

        jPanel6.setBackground(new java.awt.Color(255, 102, 102));
        jPanel6.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        jPanel6.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jPanel6MouseClicked(evt);
            }
        });
        jPanel6.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel5.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        jLabel5.setText("Logout");
        jPanel6.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 10, -1, -1));

        jPanel3.add(jPanel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 440, 100, 40));

        jPanel8.setBackground(new java.awt.Color(255, 102, 102));
        jPanel8.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        jPanel8.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jPanel8MouseClicked(evt);
            }
        });
        jPanel8.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        userBtn1.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        userBtn1.setText("Product");
        userBtn1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                userBtn1MouseClicked(evt);
            }
        });
        jPanel8.add(userBtn1, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 10, 50, -1));

        jPanel3.add(jPanel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 270, 100, 40));

        jPanel9.setBackground(new java.awt.Color(255, 102, 102));
        jPanel9.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        jPanel9.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jPanel9MouseClicked(evt);
            }
        });
        jPanel9.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        userBtn2.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        userBtn2.setText("Orders");
        userBtn2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                userBtn2MouseClicked(evt);
            }
        });
        jPanel9.add(userBtn2, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 10, 50, -1));

        jPanel3.add(jPanel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 330, 100, 40));

        jPanel2.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 190, 500));

        jLabel3.setFont(new java.awt.Font("Times New Roman", 1, 36)); // NOI18N
        jLabel3.setText("Admin Dashboard");
        jPanel2.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 10, -1, -1));

        jPanel4.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel6.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        jLabel6.setText("Dashboard");
        jPanel4.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 10, 70, 20));

        jPanel2.add(jPanel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 150, 100, 40));

        jLabel8.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/icons8-profile-100.png"))); // NOI18N
        jPanel2.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 120, 100, 110));

        lbRole.setFont(new java.awt.Font("Times New Roman", 1, 16)); // NOI18N
        lbRole.setText("Role:");
        jPanel2.add(lbRole, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 190, -1, -1));

        lbName.setFont(new java.awt.Font("Times New Roman", 1, 16)); // NOI18N
        lbName.setText("Name:");
        jPanel2.add(lbName, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 130, -1, -1));

        lbEmail.setFont(new java.awt.Font("Times New Roman", 1, 16)); // NOI18N
        lbEmail.setText("Email:");
        jPanel2.add(lbEmail, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 160, -1, -1));

        jPanel7.setBackground(new java.awt.Color(204, 204, 204));
        jPanel7.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel9.setFont(new java.awt.Font("Times New Roman", 1, 16)); // NOI18N
        jPanel7.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 60, 190, 20));

        lbNameText.setFont(new java.awt.Font("Times New Roman", 1, 16)); // NOI18N
        jPanel7.add(lbNameText, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 240, 20));

        lbRoleText.setFont(new java.awt.Font("Times New Roman", 1, 16)); // NOI18N
        jPanel7.add(lbRoleText, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 70, 190, 20));

        lbEmailText.setFont(new java.awt.Font("Times New Roman", 1, 16)); // NOI18N
        jPanel7.add(lbEmailText, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 40, 230, 20));

        jPanel2.add(jPanel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 120, 280, 100));

        getContentPane().add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 850, 500));

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void jPanel5MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel5MouseEntered

    }//GEN-LAST:event_jPanel5MouseEntered

    private void userBtnMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_userBtnMouseClicked
        admimUser au = new admimUser();
        au.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_userBtnMouseClicked

    private void jPanel1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel1MouseClicked
        admimUser au = new admimUser();
        au.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jPanel1MouseClicked

    private void jPanel6MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel6MouseClicked
        Session.logout(this);
    }//GEN-LAST:event_jPanel6MouseClicked

    private void userBtn1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_userBtn1MouseClicked
        adminProduct ap = new adminProduct();
        ap.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_userBtn1MouseClicked

    private void jPanel8MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel8MouseClicked
        adminProduct ap = new adminProduct();
        ap.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jPanel8MouseClicked

    private void userBtn2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_userBtn2MouseClicked
        adminOrders orders = new adminOrders();
        orders.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_userBtn2MouseClicked

    private void jPanel9MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel9MouseClicked
        adminOrders orders = new adminOrders();
        orders.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jPanel9MouseClicked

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
            java.util.logging.Logger.getLogger(Admin.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Admin.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Admin.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Admin.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Admin().setVisible(true);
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
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JLabel lbEmail;
    private javax.swing.JLabel lbEmailText;
    private javax.swing.JLabel lbName;
    private javax.swing.JLabel lbNameText;
    private javax.swing.JLabel lbRole;
    private javax.swing.JLabel lbRoleText;
    private javax.swing.JLabel userBtn;
    private javax.swing.JLabel userBtn1;
    private javax.swing.JLabel userBtn2;
    // End of variables declaration//GEN-END:variables
}
