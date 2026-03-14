/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package gnms;

import java.awt.Color;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;

/**
 *
 * @author sagil
 */
public class user extends javax.swing.JFrame {
    String username,password,fullname,email,role;
    int userid;
    DefaultTableModel model;

    /**
     * Creates new form Dashboard
     */
    public user() {
        initComponents();
        setuserToTable();
    }
    
    public void setuserToTable(){
            try (Connection con = DB.getConnection()){
                String sql="select * from users";
                PreparedStatement pst = con.prepareStatement(sql);
                ResultSet rs= pst.executeQuery();
                
                model=(DefaultTableModel) table.getModel();
                model.setRowCount(0);
                
                while(rs.next()){
                    int userid=rs.getInt("user_id");
                    String username=rs.getString("username");
                    String password=rs.getString("password");
                    String fullname=rs.getString("fullname");
                    String email=rs.getString("email");
                    String role=rs.getString("role");
                    
                    Object[] obj={userid,username,password,fullname,email,role};
                    model.addRow(obj);
                
                
                
                }
                
            } catch (Exception e) {
                e.printStackTrace();
                 JOptionPane.showMessageDialog(null, e.getMessage());
            }
            
    
    
    
    }
    
    public boolean adduser(){
        boolean isadded=false;
        userid=Integer.parseInt(id.getText());
        username=user.getText();
        password=pass.getText();
        fullname=name.getText();
        email=mail.getText();
        role=(String) urole.getSelectedItem();
        
        try (Connection con = DB.getConnection()){
            String sql="INSERT INTO users(user_id,username,password,fullname,email,role) VALUES(?,?,?,?,?,?)";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setInt(1, userid);
            pst.setString(2, username);
            pst.setString(3, password);
            pst.setString(4, fullname);
            pst.setString(5, email);
                
            String role = (String) urole.getSelectedItem();
            pst.setString(6, role);

                
            int row=pst.executeUpdate();
            if(row>0){
                isadded=true;
                    
            }
            
            
            
            
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        return isadded;
    
    }
    public boolean upuser(){
        boolean isupdated=false;
        userid=Integer.parseInt(id.getText());
        username=user.getText();
        password=pass.getText();
        fullname=name.getText();
        email=mail.getText();
        role=(String) urole.getSelectedItem();
        
        try(Connection con = DB.getConnection()) {
            String sql="UPDATE users SET username=?, password=?, fullname=?, Email=?, role=? WHERE user_id=?";
            PreparedStatement pst=con.prepareStatement(sql);
            pst.setString(1, username);
            pst.setString(2, password);
            pst.setString(3, fullname);
            pst.setString(4, email);
            String role = (String) urole.getSelectedItem();
            pst.setString(5, role);
            pst.setInt(6, userid);
            
            int row=pst.executeUpdate();
            if(row>0){
                isupdated=true;
            
            
            }
            else{
                isupdated=false;
                
                
               
            }
            
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        
    
    return isupdated;
    
    }
    
    public boolean dele(){
        boolean isdeleted=false;
        userid=Integer.parseInt(id.getText());
        
        try(Connection con = DB.getConnection()) {
            String sql="DELETE FROM users WHERE user_id = ?";
            PreparedStatement pst=con.prepareStatement(sql);
            pst.setInt(1, userid);
            
            int row=pst.executeUpdate();
            if(row>0){
                isdeleted=true;
            }else{
                isdeleted=false;
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        return isdeleted;
        
        
    }
  

public class UserValidation {

    public static boolean validateUser(
            String userIdText,
            String username,
            String password,
            String fullname,
            String email,
            String role
    ) {
       
        if (userIdText == null || userIdText.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "User ID cannot be empty.");
            return false;
        }
        try {
            int userId = Integer.parseInt(userIdText.trim());
            if (userId <= 0) {
                JOptionPane.showMessageDialog(null, "User ID must be greater than 0.");
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "User ID must be a valid number.");
            return false;
        }

        
        if (username == null || username.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Username cannot be empty.");
            return false;
        }
        
        if (!username.matches("(?=.*[A-Za-z])[A-Za-z0-9._-]+")) {
            JOptionPane.showMessageDialog(null, "Username must contain letters and can include numbers or symbols together. Not allowed: numbers/symbols alone.");
            return false;
        }

        
        if (password == null || password.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Password cannot be empty.");
            return false;
        }

        
        if (fullname == null || fullname.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Full name cannot be empty.");
            return false;
        }
        if (!fullname.matches("[A-Za-z ]+")) {
            JOptionPane.showMessageDialog(null, "Full name can only contain letters and spaces. Numbers or symbols are not allowed.");
            return false;
        }

        
        if (email == null || email.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Email cannot be empty.");
            return false;
        }
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$")) {
            JOptionPane.showMessageDialog(null, "Please enter a valid email address (e.g., user@example.com).");
            return false;
        }

        
        if (role == null || role.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Role must be selected.");
            return false;
        }

        return true;
    }
}

    
    public void cleartable(){
        DefaultTableModel model=(DefaultTableModel) table.getModel();
        model.setRowCount(0);
    
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel2 = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        user = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        pass = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        name = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        mail = new javax.swing.JTextField();
        jLabel12 = new javax.swing.JLabel();
        add = new javax.swing.JButton();
        update = new javax.swing.JButton();
        delete = new javax.swing.JButton();
        clear = new javax.swing.JButton();
        jLabel7 = new javax.swing.JLabel();
        id = new javax.swing.JTextField();
        urole = new javax.swing.JComboBox<>();
        jPanel14 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        table = new rojerusan.RSTableMetro();
        jLabel2 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);
        setSize(new java.awt.Dimension(965, 523));
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setBackground(new java.awt.Color(130, 0, 0));
        jPanel2.setPreferredSize(new java.awt.Dimension(100, 443));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(60, 0, 0));

        jLabel1.setFont(new java.awt.Font("Microsoft YaHei", 1, 14)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/image/pngegg (11).png"))); // NOI18N
        jLabel1.setText("BACK");
        jLabel1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel1MouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jLabel1MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                jLabel1MouseExited(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 76, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addContainerGap(8, Short.MAX_VALUE))
        );

        jPanel2.add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 90, 40));

        user.setPreferredSize(new java.awt.Dimension(64, 26));
        jPanel2.add(user, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 130, 250, 30));

        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("Username");
        jPanel2.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 110, 60, 20));

        jLabel9.setForeground(new java.awt.Color(255, 255, 255));
        jLabel9.setText("Password");
        jPanel2.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 170, 60, 20));

        pass.setPreferredSize(new java.awt.Dimension(64, 26));
        jPanel2.add(pass, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 190, 250, 30));

        jLabel10.setForeground(new java.awt.Color(255, 255, 255));
        jLabel10.setText("Fullname");
        jPanel2.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 230, 60, 20));

        name.setPreferredSize(new java.awt.Dimension(64, 26));
        jPanel2.add(name, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 250, 250, 30));

        jLabel11.setForeground(new java.awt.Color(255, 255, 255));
        jLabel11.setText("Email");
        jPanel2.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 290, 60, 20));

        mail.setPreferredSize(new java.awt.Dimension(64, 26));
        jPanel2.add(mail, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 310, 250, 30));

        jLabel12.setForeground(new java.awt.Color(255, 255, 255));
        jLabel12.setText("Role");
        jPanel2.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 350, 60, 20));

        add.setText("ADD");
        add.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                addActionPerformed(evt);
            }
        });
        jPanel2.add(add, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 430, -1, -1));

        update.setText("UPDATE");
        update.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                updateActionPerformed(evt);
            }
        });
        jPanel2.add(update, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 430, -1, -1));

        delete.setText("DELETE");
        delete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                deleteActionPerformed(evt);
            }
        });
        jPanel2.add(delete, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 430, -1, -1));

        clear.setText("CLEAR");
        clear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                clearActionPerformed(evt);
            }
        });
        jPanel2.add(clear, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 470, -1, -1));

        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("UserID");
        jPanel2.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 60, 60, 20));

        id.setPreferredSize(new java.awt.Dimension(64, 26));
        jPanel2.add(id, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 80, 250, 30));

        urole.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "<-Select Your Role->", "admin", "gn_officer", "clerk" }));
        jPanel2.add(urole, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 370, 250, 30));

        getContentPane().add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 390, 530));

        jPanel14.setBackground(new java.awt.Color(255, 255, 255));
        jPanel14.setPreferredSize(new java.awt.Dimension(100, 443));

        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "UserID", "Username", "Password", "Fullname", "Email", "Role"
            }
        ));
        table.setColorBackgoundHead(new java.awt.Color(120, 0, 0));
        table.setColorFilasBackgound2(new java.awt.Color(255, 255, 255));
        table.setColorFilasForeground1(new java.awt.Color(0, 0, 0));
        table.setColorFilasForeground2(new java.awt.Color(0, 0, 0));
        table.setColorSelBackgound(new java.awt.Color(150, 0, 0));
        table.setFuenteHead(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tableMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(table);

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel2.setText("User Manage");

        jPanel3.setBackground(new java.awt.Color(120, 0, 0));

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 5, Short.MAX_VALUE)
        );

        jLabel8.setFont(new java.awt.Font("Yu Gothic UI Semibold", 1, 24)); // NOI18N
        jLabel8.setText("X");
        jLabel8.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel8MouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jLabel8MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                jLabel8MouseExited(evt);
            }
        });

        jLabel13.setFont(new java.awt.Font("Yu Gothic UI Semibold", 1, 36)); // NOI18N
        jLabel13.setText("-");
        jLabel13.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel13MouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jLabel13MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                jLabel13MouseExited(evt);
            }
        });

        javax.swing.GroupLayout jPanel14Layout = new javax.swing.GroupLayout(jPanel14);
        jPanel14.setLayout(jPanel14Layout);
        jPanel14Layout.setHorizontalGroup(
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel14Layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 530, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 25, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel14Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel14Layout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addGap(243, 243, 243))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel14Layout.createSequentialGroup()
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(243, 243, 243))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel14Layout.createSequentialGroup()
                        .addComponent(jLabel13)
                        .addGap(16, 16, 16)
                        .addComponent(jLabel8)
                        .addContainerGap())))
        );
        jPanel14Layout.setVerticalGroup(
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel14Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel8))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 54, Short.MAX_VALUE)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 362, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(27, 27, 27))
        );

        getContentPane().add(jPanel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(390, -7, 580, 530));

        setSize(new java.awt.Dimension(965, 523));
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void jLabel1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel1MouseClicked
        // TODO add your handling code here:
        Home_Page_Admin home=new Home_Page_Admin();
        home.setVisible(true);
        dispose();
    }//GEN-LAST:event_jLabel1MouseClicked

    private void tableMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tableMouseClicked
        // TODO add your handling code here:
        int rowNO=table.getSelectedRow();
        TableModel model=table.getModel();
        
        id.setText(model.getValueAt(rowNO, 0).toString());
        user.setText(model.getValueAt(rowNO, 1).toString());
        pass.setText(model.getValueAt(rowNO, 2).toString());
        name.setText(model.getValueAt(rowNO, 3).toString());
        mail.setText(model.getValueAt(rowNO, 4).toString());
        String Role = model.getValueAt(rowNO, 5).toString().trim();
        urole.setSelectedItem(Role);

        
        
    }//GEN-LAST:event_tableMouseClicked

    private void addActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addActionPerformed
        // TODO add your handling code here:
                                                
    boolean valid = UserValidation.validateUser(
        id.getText(),
        user.getText(),
        pass.getText(),
        name.getText(),
        mail.getText(),
        (String) urole.getSelectedItem()
    );

    if (valid) {
        JOptionPane.showMessageDialog(this, "✅ User record validated successfully!");
        
    


        if(adduser()==true){
            JOptionPane.showMessageDialog(this, "The User Added Successfully");
            cleartable();
            setuserToTable();
            
             
        
        
        }
        else{
            JOptionPane.showMessageDialog(this, "The User Addition Failed");
        }
    }
    }//GEN-LAST:event_addActionPerformed

    private void updateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_updateActionPerformed
        // TODO add your handling code here
        boolean valid = UserValidation.validateUser(
        id.getText(),
        user.getText(),
        pass.getText(),
        name.getText(),
        mail.getText(),
        (String) urole.getSelectedItem()
    );

    if (valid) {
        JOptionPane.showMessageDialog(this, "✅ User record validated successfully!");
        
        if(upuser()==true){
            JOptionPane.showMessageDialog(this, "Updation Successfully");
            cleartable();
            setuserToTable();
        }
        else{
            JOptionPane.showMessageDialog(this, "Updation Failed");
        }
    }//GEN-LAST:event_updateActionPerformed
    }
    private void deleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_deleteActionPerformed
    int currentUserId = Integer.parseInt(id.getText());
    if (currentUserId == 1) {
        JOptionPane.showMessageDialog(this, "Cannot delete this user!");
        return;
    }

    int confirm = JOptionPane.showConfirmDialog(this, "Are You sure You Want To Delete This Record?");
    if (confirm != JOptionPane.YES_OPTION) return;

    if (dele()) {
        JOptionPane.showMessageDialog(this, "The User Deleted Successfully");
        cleartable();
        setuserToTable();
    } else {
        JOptionPane.showMessageDialog(this, "Deletion Failed");
    }

    }//GEN-LAST:event_deleteActionPerformed

    private void clearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_clearActionPerformed
        // TODO add your handling code here:
        id.setText("");
        user.setText("");
        pass.setText("");
        name.setText("");
        mail.setText("");
        urole.setSelectedItem("<-Select Your Role->");
       
    }//GEN-LAST:event_clearActionPerformed

    private void jLabel8MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel8MouseClicked
        // TODO add your handling code here:
        System.exit(0);
    }//GEN-LAST:event_jLabel8MouseClicked

    private void jLabel8MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel8MouseEntered
        // TODO add your handling code here:
        jLabel8.setForeground(Color.RED);
    }//GEN-LAST:event_jLabel8MouseEntered

    private void jLabel8MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel8MouseExited
        // TODO add your handling code here:
        jLabel8.setForeground(Color.WHITE);
    }//GEN-LAST:event_jLabel8MouseExited

    private void jLabel13MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel13MouseClicked
        // TODO add your handling code here:
        this.setState(welcome.ICONIFIED);
    }//GEN-LAST:event_jLabel13MouseClicked

    private void jLabel13MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel13MouseEntered
        // TODO add your handling code here:
        jLabel13.setForeground(Color.RED);
    }//GEN-LAST:event_jLabel13MouseEntered

    private void jLabel13MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel13MouseExited
        // TODO add your handling code here:
        jLabel13.setForeground(Color.WHITE);
    }//GEN-LAST:event_jLabel13MouseExited

    private void jLabel1MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel1MouseEntered
        // TODO add your handling code here:
        jLabel1.setForeground(Color.red);
    }//GEN-LAST:event_jLabel1MouseEntered

    private void jLabel1MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel1MouseExited
        // TODO add your handling code here:
        jLabel1.setForeground(Color.white);
    }//GEN-LAST:event_jLabel1MouseExited

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new user().setVisible(true);            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton add;
    private javax.swing.JButton clear;
    private javax.swing.JButton delete;
    private javax.swing.JTextField id;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel14;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField mail;
    private javax.swing.JTextField name;
    private javax.swing.JTextField pass;
    private rojerusan.RSTableMetro table;
    private javax.swing.JButton update;
    private javax.swing.JComboBox<String> urole;
    private javax.swing.JTextField user;
    // End of variables declaration//GEN-END:variables

}
