/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package User;

import config.PasswordUtil;
import config.Session;
import config.config;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 *
 * @author Nino
 */
public class userProfile extends javax.swing.JFrame {

    private boolean accessGranted;

    /**
     * Creates new form userProfile
     */
    public userProfile() {
        initComponents();
        accessGranted = Session.ensureAccess(this, "User");
        if (!accessGranted) {
            return;
        }
        loadUserProfile();
    }

    @Override
    public void setVisible(boolean b) {
        if (b && !accessGranted) {
            return;
        }
        if (b && accessGranted) {
            loadUserProfile();
        }
        super.setVisible(b);
    }

    private void loadUserProfile() {
        String sql = "SELECT u_fname, u_email, u_role, u_status FROM tbl_user WHERE u_uname = ?";
        try (Connection conn = config.connectDB()) {
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Unable to connect to the database.");
                return;
            }

            try (PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setString(1, Session.getUsername());
                ResultSet rs = pst.executeQuery();

                if (rs.next()) {
                    lbNameText.setText(rs.getString("u_fname"));
                    lbEmailText.setText(rs.getString("u_email"));
                    lbRoleText.setText(rs.getString("u_role"));
                    lbStatusText.setText(rs.getString("u_status"));
                    lbOrdersText.setText(String.valueOf(fetchCount(
                            "SELECT COUNT(*) FROM tbl_order WHERE o_username = ?",
                            Session.getUsername()
                    )));
                } else {
                    JOptionPane.showMessageDialog(this, "User not found!");
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading profile: " + e.getMessage());
        }
    }

    private void showEditProfileDialog() {
        JTextField nameField = new JTextField(lbNameText.getText().trim());
        JTextField usernameField = new JTextField(Session.getUsername());
        JTextField emailField = new JTextField(lbEmailText.getText().trim());
        JPasswordField passwordField = new JPasswordField();
        JPasswordField confirmPasswordField = new JPasswordField();

        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        panel.add(new JLabel("Full Name"));
        panel.add(nameField);
        panel.add(new JLabel("Username"));
        panel.add(usernameField);
        panel.add(new JLabel("Email"));
        panel.add(emailField);
        panel.add(new JLabel("New Password (optional)"));
        panel.add(passwordField);
        panel.add(new JLabel("Confirm Password"));
        panel.add(confirmPasswordField);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Update Profile",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String newName = nameField.getText().trim();
        String newUsername = usernameField.getText().trim();
        String newEmail = emailField.getText().trim();
        String newPassword = new String(passwordField.getPassword()).trim();
        String confirmPassword = new String(confirmPasswordField.getPassword()).trim();

        if (newName.isEmpty() || newUsername.isEmpty() || newEmail.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all profile fields.");
            return;
        }

        if (!newEmail.endsWith("@gmail.com")) {
            JOptionPane.showMessageDialog(this, "Email must be a valid Gmail address.");
            return;
        }

        if (existsForOtherUser("u_uname", newUsername)) {
            JOptionPane.showMessageDialog(this, "Username already exists. Please choose another one.");
            return;
        }

        if (existsForOtherUser("u_email", newEmail)) {
            JOptionPane.showMessageDialog(this, "Email already exists. Please choose another one.");
            return;
        }

        if (!newPassword.isEmpty()) {
            if (newPassword.length() < 4) {
                JOptionPane.showMessageDialog(this, "Password must be at least 4 characters.");
                return;
            }

            if (!newPassword.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(this, "Password confirmation does not match.");
                return;
            }
        }

        String currentUsername = Session.getUsername();
        if (!saveProfileChanges(currentUsername, newName, newUsername, newEmail, newPassword)) {
            return;
        }

        Session.updateProfile(newName, newUsername, newEmail);
        loadUserProfile();
        JOptionPane.showMessageDialog(this, "Profile updated successfully.");
    }

    private boolean saveProfileChanges(String currentUsername, String newName, String newUsername, String newEmail, String newPassword) {
        String updateUserSql = newPassword.isEmpty()
                ? "UPDATE tbl_user SET u_fname = ?, u_uname = ?, u_email = ? WHERE u_uname = ?"
                : "UPDATE tbl_user SET u_fname = ?, u_uname = ?, u_email = ?, u_password = ? WHERE u_uname = ?";
        String updateOrdersSql = "UPDATE tbl_order SET o_username = ?, o_customer_name = ?, o_customer_email = ? WHERE o_username = ?";

        try (Connection conn = config.connectDB()) {
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Unable to connect to the database.");
                return false;
            }
            conn.setAutoCommit(false);

            try (PreparedStatement userPst = conn.prepareStatement(updateUserSql);
                 PreparedStatement orderPst = conn.prepareStatement(updateOrdersSql)) {

                userPst.setString(1, newName);
                userPst.setString(2, newUsername);
                userPst.setString(3, newEmail);

                if (newPassword.isEmpty()) {
                    userPst.setString(4, currentUsername);
                } else {
                    userPst.setString(4, PasswordUtil.hashPassword(newPassword));
                    userPst.setString(5, currentUsername);
                }

                int updatedRows = userPst.executeUpdate();
                if (updatedRows == 0) {
                    conn.rollback();
                    JOptionPane.showMessageDialog(this, "Profile update failed. Please try again.");
                    return false;
                }

                orderPst.setString(1, newUsername);
                orderPst.setString(2, newName);
                orderPst.setString(3, newEmail);
                orderPst.setString(4, currentUsername);
                orderPst.executeUpdate();

                conn.commit();
                return true;
            } catch (Exception e) {
                conn.rollback();
                JOptionPane.showMessageDialog(this, "Unable to update profile: " + e.getMessage());
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Profile update error: " + e.getMessage());
            return false;
        }
    }

    private boolean existsForOtherUser(String column, String value) {
        String sql = "SELECT 1 FROM tbl_user WHERE " + column + " = ? AND u_uname <> ?";

        try (Connection conn = config.connectDB()) {
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Unable to connect to the database.");
                return true;
            }

            try (PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setString(1, value);
                pst.setString(2, Session.getUsername());

                try (ResultSet rs = pst.executeQuery()) {
                    return rs.next();
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Profile validation error: " + e.getMessage());
            return true;
        }
    }

    private int fetchCount(String sql, Object... params) {
        try (Connection conn = config.connectDB()) {
            if (conn == null) {
                return 0;
            }

            try (PreparedStatement pst = conn.prepareStatement(sql)) {
                for (int i = 0; i < params.length; i++) {
                    pst.setObject(i + 1, params[i]);
                }

                try (ResultSet rs = pst.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Profile stats error: " + e.getMessage());
        }
        return 0;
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
        panelProfile = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        panelOrders = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        panelLogout = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        lbName = new javax.swing.JLabel();
        lbEmail = new javax.swing.JLabel();
        lbRole = new javax.swing.JLabel();
        lbStatus = new javax.swing.JLabel();
        lbOrders = new javax.swing.JLabel();
        editProfileButton = new javax.swing.JButton();
        lbStatusText = new javax.swing.JLabel();
        lbOrdersText = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        lbNameText = new javax.swing.JLabel();
        lbRoleText = new javax.swing.JLabel();
        lbEmailText = new javax.swing.JLabel();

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

        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/icons8-profile-100.png"))); // NOI18N
        jLabel7.setText("jLabel7");
        jPanel2.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 50, 100, 100));

        lbName.setFont(new java.awt.Font("Times New Roman", 1, 16)); // NOI18N
        lbName.setText("Name:");
        jPanel2.add(lbName, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 60, -1, -1));

        lbEmail.setFont(new java.awt.Font("Times New Roman", 1, 16)); // NOI18N
        lbEmail.setText("Email: ");
        jPanel2.add(lbEmail, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 90, -1, -1));

        lbRole.setFont(new java.awt.Font("Times New Roman", 1, 16)); // NOI18N
        lbRole.setText("Role:");
        jPanel2.add(lbRole, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 120, -1, -1));

        lbStatus.setFont(new java.awt.Font("Times New Roman", 1, 16)); // NOI18N
        lbStatus.setText("Status:");
        jPanel2.add(lbStatus, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 150, -1, -1));

        lbOrders.setFont(new java.awt.Font("Times New Roman", 1, 16)); // NOI18N
        lbOrders.setText("Orders:");
        jPanel2.add(lbOrders, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 180, -1, -1));

        editProfileButton.setFont(new java.awt.Font("Times New Roman", 1, 16)); // NOI18N
        editProfileButton.setText("Edit Profile");
        editProfileButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                editProfileButtonActionPerformed(evt);
            }
        });
        jPanel2.add(editProfileButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 190, 140, 35));

        lbStatusText.setFont(new java.awt.Font("Times New Roman", 1, 16)); // NOI18N
        jPanel2.add(lbStatusText, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 150, 180, 20));

        lbOrdersText.setFont(new java.awt.Font("Times New Roman", 1, 16)); // NOI18N
        jPanel2.add(lbOrdersText, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 180, 250, 20));

        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lbNameText.setFont(new java.awt.Font("Times New Roman", 1, 16)); // NOI18N
        jPanel3.add(lbNameText, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 200, 20));

        lbRoleText.setFont(new java.awt.Font("Times New Roman", 1, 16)); // NOI18N
        jPanel3.add(lbRoleText, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 70, 150, 20));

        lbEmailText.setFont(new java.awt.Font("Times New Roman", 1, 16)); // NOI18N
        jPanel3.add(lbEmailText, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 40, 250, 20));

        jPanel2.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 50, 280, 100));

        getContentPane().add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 90, 800, 410));

        pack();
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

    private void panelHomeMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelHomeMouseClicked
        userDashboard ud = new userDashboard();
        ud.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_panelHomeMouseClicked

    private void panelProfileMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panelProfileMouseClicked
        userProfile up = new userProfile();
        up.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_panelProfileMouseClicked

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

    private void editProfileButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_editProfileButtonActionPerformed
        showEditProfileDialog();
    }//GEN-LAST:event_editProfileButtonActionPerformed
    
    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new userProfile().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton editProfileButton;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JLabel lbEmail;
    private javax.swing.JLabel lbEmailText;
    private javax.swing.JLabel lbName;
    private javax.swing.JLabel lbNameText;
    private javax.swing.JLabel lbOrders;
    private javax.swing.JLabel lbOrdersText;
    private javax.swing.JLabel lbRole;
    private javax.swing.JLabel lbRoleText;
    private javax.swing.JLabel lbStatus;
    private javax.swing.JLabel lbStatusText;
    private javax.swing.JPanel panelHome;
    private javax.swing.JPanel panelLogout;
    private javax.swing.JPanel panelOrders;
    private javax.swing.JPanel panelProduct;
    private javax.swing.JPanel panelProfile;
    // End of variables declaration//GEN-END:variables
}
