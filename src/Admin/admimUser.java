
package Admin;

import config.PasswordUtil;
import config.Session;
import config.config;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;


public class admimUser extends javax.swing.JFrame {

    private boolean accessGranted;
    private String selectedUsername;
    private JButton addBtn;
    private JButton updateBtn;
    private JButton approveBtn;
    private JButton rejectBtn;
    private JButton deleteBtn;
    private JButton refreshBtn;
    private JLabel statusLabel;

    public admimUser() {
        initComponents();
        accessGranted = Session.ensureAccess(this, "Admin");
        if (!accessGranted) {
            return;
        }
        setupManagementTools();
        getData();
        setupTableSelection();
    }

    @Override
    public void setVisible(boolean b) {
        if (b && !accessGranted) {
            return;
        }
        super.setVisible(b);
    }

    void getData(){
        config con = new config();
        String sql = "SELECT u_fname AS Name, u_uname AS Username, u_email AS Email, u_role AS Role, u_status AS Status FROM tbl_user";
        con.displayData(sql, utable);
    }

    private void setupManagementTools() {
        addBtn = new JButton("Add User");
        addBtn.addActionListener(e -> showAddUserDialog());
        jPanel2.add(addBtn, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 120, 85, 30));

        updateBtn = new JButton("Update");
        updateBtn.addActionListener(e -> showUpdateUserDialog());
        jPanel2.add(updateBtn, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 120, 85, 30));

        approveBtn = new JButton("Approve");
        approveBtn.addActionListener(e -> updateUserStatus("Approve"));
        jPanel2.add(approveBtn, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 120, 85, 30));

        rejectBtn = new JButton("Reject");
        rejectBtn.addActionListener(e -> updateUserStatus("Rejected"));
        jPanel2.add(rejectBtn, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 120, 85, 30));

        deleteBtn = new JButton("Delete");
        deleteBtn.addActionListener(e -> deleteSelectedUser());
        jPanel2.add(deleteBtn, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 120, 85, 30));

        refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> {
            getData();
            clearSelection("User list refreshed.");
        });
        jPanel2.add(refreshBtn, new org.netbeans.lib.awtextra.AbsoluteConstraints(680, 120, 85, 30));

        statusLabel = new JLabel("Add a user or select one to update, approve, reject, or delete.");
        jPanel2.add(statusLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 150, 570, 20));

        jPanel2.revalidate();
        jPanel2.repaint();
    }

    private void setupTableSelection() {
        utable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }

            int row = utable.getSelectedRow();
            if (row < 0) {
                selectedUsername = null;
                statusLabel.setText("Add a user or select one to update, approve, reject, or delete.");
                return;
            }

            selectedUsername = utable.getValueAt(row, 1).toString();
            statusLabel.setText("Selected: " + selectedUsername + " | Status: " + utable.getValueAt(row, 4).toString());
        });
    }

    private void showAddUserDialog() {
        JTextField nameField = new JTextField();
        JTextField usernameField = new JTextField();
        JTextField emailField = new JTextField();
        JComboBox<String> roleBox = new JComboBox<>(new String[]{"Admin", "User"});
        roleBox.setSelectedItem("User");
        JComboBox<String> statusBox = new JComboBox<>(new String[]{"Approve", "Pending", "Rejected"});
        statusBox.setSelectedItem("Approve");
        JPasswordField passwordField = new JPasswordField();
        JPasswordField confirmPasswordField = new JPasswordField();

        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        panel.add(new JLabel("Full Name"));
        panel.add(nameField);
        panel.add(new JLabel("Username"));
        panel.add(usernameField);
        panel.add(new JLabel("Email"));
        panel.add(emailField);
        panel.add(new JLabel("Role"));
        panel.add(roleBox);
        panel.add(new JLabel("Status"));
        panel.add(statusBox);
        panel.add(new JLabel("Password"));
        panel.add(passwordField);
        panel.add(new JLabel("Confirm Password"));
        panel.add(confirmPasswordField);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Add User",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String newName = nameField.getText().trim();
        String newUsername = usernameField.getText().trim();
        String newEmail = emailField.getText().trim();
        String newRole = roleBox.getSelectedItem().toString();
        String newStatus = statusBox.getSelectedItem().toString();
        String newPassword = new String(passwordField.getPassword()).trim();
        String confirmPassword = new String(confirmPasswordField.getPassword()).trim();

        if (newName.isEmpty() || newUsername.isEmpty() || newEmail.isEmpty() || newPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please complete all user fields.");
            return;
        }

        if (!newEmail.endsWith("@gmail.com")) {
            JOptionPane.showMessageDialog(this, "Email must be a valid Gmail address.");
            return;
        }

        if (newPassword.length() < 4) {
            JOptionPane.showMessageDialog(this, "Password must be at least 4 characters.");
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Password confirmation does not match.");
            return;
        }

        if (userExists("u_uname", newUsername)) {
            JOptionPane.showMessageDialog(this, "Username already exists. Please choose another one.");
            return;
        }

        if (userExists("u_email", newEmail)) {
            JOptionPane.showMessageDialog(this, "Email already exists. Please choose another one.");
            return;
        }

        if (!saveNewUser(newName, newUsername, newEmail, newPassword, newRole, newStatus)) {
            return;
        }

        getData();
        clearSelection("Added new user: " + newUsername + ".");
        JOptionPane.showMessageDialog(this, "User added successfully.");
    }

    private void showUpdateUserDialog() {
        if (!ensureUserSelected()) {
            return;
        }

        String[] userDetails = fetchSelectedUserDetails();
        if (userDetails == null) {
            return;
        }

        JTextField nameField = new JTextField(userDetails[0]);
        JTextField usernameField = new JTextField(userDetails[1]);
        JTextField emailField = new JTextField(userDetails[2]);
        JComboBox<String> roleBox = new JComboBox<>(new String[]{"Admin", "User"});
        roleBox.setSelectedItem(userDetails[3]);
        JComboBox<String> statusBox = new JComboBox<>(new String[]{"Approve", "Pending", "Rejected"});
        statusBox.setSelectedItem(userDetails[4]);
        JPasswordField passwordField = new JPasswordField();
        JPasswordField confirmPasswordField = new JPasswordField();

        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        panel.add(new JLabel("Full Name"));
        panel.add(nameField);
        panel.add(new JLabel("Username"));
        panel.add(usernameField);
        panel.add(new JLabel("Email"));
        panel.add(emailField);
        panel.add(new JLabel("Role"));
        panel.add(roleBox);
        panel.add(new JLabel("Status"));
        panel.add(statusBox);
        panel.add(new JLabel("New Password (optional)"));
        panel.add(passwordField);
        panel.add(new JLabel("Confirm Password"));
        panel.add(confirmPasswordField);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Update User",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String newName = nameField.getText().trim();
        String newUsername = usernameField.getText().trim();
        String newEmail = emailField.getText().trim();
        String newRole = roleBox.getSelectedItem().toString();
        String newStatus = statusBox.getSelectedItem().toString();
        String newPassword = new String(passwordField.getPassword()).trim();
        String confirmPassword = new String(confirmPasswordField.getPassword()).trim();

        if (newName.isEmpty() || newUsername.isEmpty() || newEmail.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please complete all required user fields.");
            return;
        }

        if (!newEmail.endsWith("@gmail.com")) {
            JOptionPane.showMessageDialog(this, "Email must be a valid Gmail address.");
            return;
        }

        if (existsForOtherUser("u_uname", newUsername, userDetails[1])) {
            JOptionPane.showMessageDialog(this, "Username already exists. Please choose another one.");
            return;
        }

        if (existsForOtherUser("u_email", newEmail, userDetails[1])) {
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

        if (!saveUserChanges(userDetails[1], newName, newUsername, newEmail, newRole, newStatus, newPassword)) {
            return;
        }

        getData();
        clearSelection("Updated user: " + newUsername + ".");

        if (userDetails[1].equalsIgnoreCase(Session.getUsername())) {
            Session.startSession(newName, newUsername, newEmail, newRole);

            if (!"Admin".equalsIgnoreCase(newRole) || !"Approve".equalsIgnoreCase(newStatus)) {
                JOptionPane.showMessageDialog(this, "Your account access changed. Please login again.");
                Session.logout(this);
                return;
            }
        }

        JOptionPane.showMessageDialog(this, "User updated successfully.");
    }

    private void updateUserStatus(String newStatus) {
        if (!ensureUserSelected()) {
            return;
        }

        String userToUpdate = selectedUsername;
        if (!saveUserStatus(userToUpdate, newStatus)) {
            return;
        }

        getData();
        clearSelection("Updated " + userToUpdate + " to " + newStatus + ".");

        if (userToUpdate.equalsIgnoreCase(Session.getUsername()) && !"Approve".equalsIgnoreCase(newStatus)) {
            JOptionPane.showMessageDialog(this, "Your account status changed. Please login again.");
            Session.logout(this);
            return;
        }

        JOptionPane.showMessageDialog(this, "User status updated to " + newStatus + ".");
    }

    private void deleteSelectedUser() {
        if (!ensureUserSelected()) {
            return;
        }

        String userToDelete = selectedUsername;
        if (userToDelete.equalsIgnoreCase(Session.getUsername())) {
            JOptionPane.showMessageDialog(this, "You cannot delete the account you are currently using.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete user " + userToDelete + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        if (!deleteUserRecord(userToDelete)) {
            return;
        }

        getData();
        clearSelection("Deleted user: " + userToDelete + ".");
        JOptionPane.showMessageDialog(this, "User deleted successfully.");
    }

    private boolean ensureUserSelected() {
        if (selectedUsername == null || selectedUsername.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a user from the table first.");
            return false;
        }
        return true;
    }

    private void clearSelection(String message) {
        selectedUsername = null;
        utable.clearSelection();
        statusLabel.setText(message);
    }

    private String[] fetchSelectedUserDetails() {
        String sql = "SELECT u_fname, u_uname, u_email, u_role, u_status FROM tbl_user WHERE u_uname = ?";

        try (Connection conn = config.connectDB()) {
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Unable to connect to the database.");
                return null;
            }

            try (PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setString(1, selectedUsername);

                try (ResultSet rs = pst.executeQuery()) {
                    if (rs.next()) {
                        return new String[]{
                            rs.getString("u_fname"),
                            rs.getString("u_uname"),
                            rs.getString("u_email"),
                            rs.getString("u_role"),
                            rs.getString("u_status")
                        };
                    }
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading selected user: " + e.getMessage());
            return null;
        }

        JOptionPane.showMessageDialog(this, "Selected user no longer exists.");
        getData();
        clearSelection("Add a user or select one to update, approve, reject, or delete.");
        return null;
    }

    private boolean saveNewUser(String newName, String newUsername, String newEmail,
            String newPassword, String newRole, String newStatus) {
        String sql = "INSERT INTO tbl_user (u_fname, u_uname, u_email, u_password, u_role, u_status) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = config.connectDB()) {
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Unable to connect to the database.");
                return false;
            }

            try (PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setString(1, newName);
                pst.setString(2, newUsername);
                pst.setString(3, newEmail);
                pst.setString(4, PasswordUtil.hashPassword(newPassword));
                pst.setString(5, newRole);
                pst.setString(6, newStatus);

                if (pst.executeUpdate() == 0) {
                    JOptionPane.showMessageDialog(this, "User add failed. Please try again.");
                    return false;
                }

                return true;
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Add user error: " + e.getMessage());
            return false;
        }
    }

    private boolean saveUserChanges(String currentUsername, String newName, String newUsername, String newEmail,
            String newRole, String newStatus, String newPassword) {
        String updateUserSql = newPassword.isEmpty()
                ? "UPDATE tbl_user SET u_fname = ?, u_uname = ?, u_email = ?, u_role = ?, u_status = ? WHERE u_uname = ?"
                : "UPDATE tbl_user SET u_fname = ?, u_uname = ?, u_email = ?, u_role = ?, u_status = ?, u_password = ? WHERE u_uname = ?";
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
                userPst.setString(4, newRole);
                userPst.setString(5, newStatus);

                if (newPassword.isEmpty()) {
                    userPst.setString(6, currentUsername);
                } else {
                    userPst.setString(6, PasswordUtil.hashPassword(newPassword));
                    userPst.setString(7, currentUsername);
                }

                int updatedRows = userPst.executeUpdate();
                if (updatedRows == 0) {
                    conn.rollback();
                    JOptionPane.showMessageDialog(this, "User update failed. Please try again.");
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
                JOptionPane.showMessageDialog(this, "Unable to update user: " + e.getMessage());
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "User update error: " + e.getMessage());
            return false;
        }
    }

    private boolean saveUserStatus(String username, String newStatus) {
        String sql = "UPDATE tbl_user SET u_status = ? WHERE u_uname = ?";

        try (Connection conn = config.connectDB()) {
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Unable to connect to the database.");
                return false;
            }

            try (PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setString(1, newStatus);
                pst.setString(2, username);

                if (pst.executeUpdate() == 0) {
                    JOptionPane.showMessageDialog(this, "User status update failed. Please refresh and try again.");
                    return false;
                }

                return true;
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Status update error: " + e.getMessage());
            return false;
        }
    }

    private boolean deleteUserRecord(String username) {
        String sql = "DELETE FROM tbl_user WHERE u_uname = ?";

        try (Connection conn = config.connectDB()) {
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Unable to connect to the database.");
                return false;
            }

            try (PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setString(1, username);

                if (pst.executeUpdate() == 0) {
                    JOptionPane.showMessageDialog(this, "User delete failed. Please refresh and try again.");
                    return false;
                }

                return true;
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Delete error: " + e.getMessage());
            return false;
        }
    }

    private boolean userExists(String column, String value) {
        String sql = "SELECT 1 FROM tbl_user WHERE " + column + " = ?";

        try (Connection conn = config.connectDB()) {
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Unable to connect to the database.");
                return true;
            }

            try (PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setString(1, value);

                try (ResultSet rs = pst.executeQuery()) {
                    return rs.next();
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Validation error: " + e.getMessage());
            return true;
        }
    }

    private boolean existsForOtherUser(String column, String value, String currentUsername) {
        String sql = "SELECT 1 FROM tbl_user WHERE " + column + " = ? AND u_uname <> ?";

        try (Connection conn = config.connectDB()) {
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Unable to connect to the database.");
                return true;
            }

            try (PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setString(1, value);
                pst.setString(2, currentUsername);

                try (ResultSet rs = pst.executeQuery()) {
                    return rs.next();
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Validation error: " + e.getMessage());
            return true;
        }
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
        jLabel8 = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        jPanel8 = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jPanel9 = new javax.swing.JPanel();
        userBtn = new javax.swing.JLabel();
        jPanel10 = new javax.swing.JPanel();
        jLabel12 = new javax.swing.JLabel();
        jPanel11 = new javax.swing.JPanel();
        jLabel13 = new javax.swing.JLabel();
        jPanel12 = new javax.swing.JPanel();
        userBtn1 = new javax.swing.JLabel();
        jPanel13 = new javax.swing.JPanel();
        userBtn2 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jPanel14 = new javax.swing.JPanel();
        jLabel15 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        lbRole = new javax.swing.JLabel();
        lbName = new javax.swing.JLabel();
        lbEmail = new javax.swing.JLabel();
        jPanel15 = new javax.swing.JPanel();
        jLabel17 = new javax.swing.JLabel();
        lbNameText = new javax.swing.JLabel();
        lbRoleText = new javax.swing.JLabel();
        lbEmailText = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        utable = new javax.swing.JTable();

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
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel8.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        jLabel8.setText("Users");
        jPanel1.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 10, 40, -1));

        jPanel3.add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 210, 100, 40));

        jPanel5.setBackground(new java.awt.Color(255, 102, 102));
        jPanel5.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        jPanel5.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jPanel5MouseClicked(evt);
            }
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

        jPanel7.setBackground(new java.awt.Color(204, 204, 204));
        jPanel7.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel8.setBackground(new java.awt.Color(255, 102, 102));
        jPanel8.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel9.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/image1.png"))); // NOI18N
        jLabel9.setText("jLabel1");
        jPanel8.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 10, 130, 110));
        jPanel8.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 150, -1, -1));
        jPanel8.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 150, -1, -1));

        jPanel9.setBackground(new java.awt.Color(255, 102, 102));
        jPanel9.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        jPanel9.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jPanel9MouseClicked(evt);
            }
        });
        jPanel9.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        userBtn.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        userBtn.setText("Users");
        userBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                userBtnMouseClicked(evt);
            }
        });
        jPanel9.add(userBtn, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 10, 40, -1));

        jPanel8.add(jPanel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 210, 100, 40));

        jPanel10.setBackground(new java.awt.Color(255, 102, 102));
        jPanel10.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        jPanel10.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jPanel10MouseEntered(evt);
            }
        });
        jPanel10.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel12.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        jLabel12.setText("Dashboard");
        jPanel10.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 10, 70, -1));

        jPanel8.add(jPanel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 150, 100, 40));

        jPanel11.setBackground(new java.awt.Color(255, 102, 102));
        jPanel11.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        jPanel11.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jPanel11MouseClicked(evt);
            }
        });
        jPanel11.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel13.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        jLabel13.setText("Logout");
        jPanel11.add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 10, -1, -1));

        jPanel8.add(jPanel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 440, 100, 40));

        jPanel12.setBackground(new java.awt.Color(255, 102, 102));
        jPanel12.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        jPanel12.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jPanel12MouseClicked(evt);
            }
        });
        jPanel12.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        userBtn1.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        userBtn1.setText("Product");
        userBtn1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                userBtn1MouseClicked(evt);
            }
        });
        jPanel12.add(userBtn1, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 10, 50, -1));

        jPanel8.add(jPanel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 270, 100, 40));

        jPanel13.setBackground(new java.awt.Color(255, 102, 102));
        jPanel13.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        jPanel13.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jPanel13MouseClicked(evt);
            }
        });
        jPanel13.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        userBtn2.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        userBtn2.setText("Orders");
        userBtn2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                userBtn2MouseClicked(evt);
            }
        });
        jPanel13.add(userBtn2, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 10, 50, -1));

        jPanel8.add(jPanel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 330, 100, 40));

        jPanel7.add(jPanel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 190, 500));

        jLabel14.setFont(new java.awt.Font("Times New Roman", 1, 36)); // NOI18N
        jLabel14.setText("Admin Dashboard");
        jPanel7.add(jLabel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 10, -1, -1));

        jPanel14.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel15.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        jLabel15.setText("Dashboard");
        jPanel14.add(jLabel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 10, 70, 20));

        jPanel7.add(jPanel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 150, 100, 40));

        jLabel16.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/icons8-profile-100.png"))); // NOI18N
        jPanel7.add(jLabel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 120, 100, 110));

        lbRole.setFont(new java.awt.Font("Times New Roman", 1, 16)); // NOI18N
        lbRole.setText("Role:");
        jPanel7.add(lbRole, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 190, -1, -1));

        lbName.setFont(new java.awt.Font("Times New Roman", 1, 16)); // NOI18N
        lbName.setText("Name:");
        jPanel7.add(lbName, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 130, -1, -1));

        lbEmail.setFont(new java.awt.Font("Times New Roman", 1, 16)); // NOI18N
        lbEmail.setText("Email:");
        jPanel7.add(lbEmail, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 160, -1, -1));

        jPanel15.setBackground(new java.awt.Color(204, 204, 204));
        jPanel15.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel17.setFont(new java.awt.Font("Times New Roman", 1, 16)); // NOI18N
        jPanel15.add(jLabel17, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 60, 190, 20));

        lbNameText.setFont(new java.awt.Font("Times New Roman", 1, 16)); // NOI18N
        jPanel15.add(lbNameText, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 240, 20));

        lbRoleText.setFont(new java.awt.Font("Times New Roman", 1, 16)); // NOI18N
        jPanel15.add(lbRoleText, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 70, 190, 20));

        lbEmailText.setFont(new java.awt.Font("Times New Roman", 1, 16)); // NOI18N
        jPanel15.add(lbEmailText, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 40, 230, 20));

        jPanel7.add(jPanel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 120, 280, 100));

        jPanel3.add(jPanel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 850, 500));

        jPanel2.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 190, 520));

        jLabel3.setFont(new java.awt.Font("Times New Roman", 1, 36)); // NOI18N
        jLabel3.setText("User Dashboard");
        jPanel2.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 10, -1, -1));

        jPanel4.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel6.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        jLabel6.setText("Dashboard");
        jPanel4.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 10, 70, 20));

        jPanel2.add(jPanel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 150, 100, 40));

        utable.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(utable);

        jPanel2.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 170, 570, 310));

        getContentPane().add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 850, 520));

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void jPanel5MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel5MouseEntered

    }//GEN-LAST:event_jPanel5MouseEntered

    private void jPanel5MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel5MouseClicked
        Admin ad = new Admin();
        ad.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jPanel5MouseClicked

    private void jPanel6MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel6MouseClicked
        Session.logout(this);
    }//GEN-LAST:event_jPanel6MouseClicked

    private void userBtnMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_userBtnMouseClicked
        admimUser au = new admimUser();
        au.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_userBtnMouseClicked

    private void jPanel9MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel9MouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_jPanel9MouseClicked

    private void jPanel10MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel10MouseEntered

    }//GEN-LAST:event_jPanel10MouseEntered

    private void jPanel11MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel11MouseClicked
        Session.logout(this);
    }//GEN-LAST:event_jPanel11MouseClicked

    private void userBtn1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_userBtn1MouseClicked
         adminProduct ap = new adminProduct();
        ap.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_userBtn1MouseClicked

    private void jPanel12MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel12MouseClicked
        adminProduct ap = new adminProduct();
        ap.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jPanel12MouseClicked

    private void userBtn2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_userBtn2MouseClicked
        adminOrders orders = new adminOrders();
        orders.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_userBtn2MouseClicked

    private void jPanel13MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel13MouseClicked
        adminOrders orders = new adminOrders();
        orders.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jPanel13MouseClicked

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
            java.util.logging.Logger.getLogger(admimUser.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(admimUser.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(admimUser.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(admimUser.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new admimUser().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPanel jPanel14;
    private javax.swing.JPanel jPanel15;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lbEmail;
    private javax.swing.JLabel lbEmailText;
    private javax.swing.JLabel lbName;
    private javax.swing.JLabel lbNameText;
    private javax.swing.JLabel lbRole;
    private javax.swing.JLabel lbRoleText;
    private javax.swing.JLabel userBtn;
    private javax.swing.JLabel userBtn1;
    private javax.swing.JLabel userBtn2;
    private javax.swing.JTable utable;
    // End of variables declaration//GEN-END:variables
}
