/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package gnms;

import java.awt.Color;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;

/**
 *
 * @author sagil
 */
public class voter extends javax.swing.JFrame {
    String citizennic,elect,status;
    int voterid;
    Date regdate;
    DefaultTableModel model;

    /**
     * Creates new form Dashboard
     */
    public voter() {
        initComponents();
        setuserToTable();
    }
    
    public void setuserToTable(){
            try (Connection con = DB.getConnection()){
                String sql="select * from voter";
                PreparedStatement pst = con.prepareStatement(sql);
                ResultSet rs= pst.executeQuery();
                
                model=(DefaultTableModel) table.getModel();
                model.setRowCount(0);
                
                while(rs.next()){
                    int Vode=rs.getInt("voter_id");
                    String nic=rs.getString("citizen_nic");
                    String dis=rs.getString("electoral_district");
                    java.sql.Date Reg = rs.getDate("registration_date");
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-DD");
                    String Status=rs.getString("status");
                    
                    Object[] obj={Vode,nic,dis,Reg,Status};
                    model.addRow(obj);
                
                
                
                }
                
            } catch (Exception e) {
                e.printStackTrace();
                 JOptionPane.showMessageDialog(null, e.getMessage());
            }
            
    
    
    
    }
    
    public boolean adduser(){
        boolean isadded=false;
        voterid=Integer.parseInt(v.getText());
        citizennic=c.getText();
        elect=e.getText();
        regdate=r.getDate();
        status=(String) s.getSelectedItem();
        
        try (Connection con = DB.getConnection()){
            String sql="INSERT INTO voter(voter_id,citizen_nic,electoral_district,registration_date,status) VALUES(?,?,?,?,?)";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setInt(1, voterid);
            pst.setString(2, citizennic);
            pst.setString(3, elect);
            java.util.Date utilDate = r.getDate(); 
                if (utilDate != null) {
                    java.sql.Date sqlDate = new java.sql.Date(utilDate.getTime()); 
                    pst.setDate(4, sqlDate); 
                }else {
                pst.setNull(4, java.sql.Types.DATE); 
                }                
            String status = (String) s.getSelectedItem();
            pst.setString(5, status);

                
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
        voterid=Integer.parseInt(v.getText());
        citizennic=c.getText();
        elect=e.getText();
        regdate=r.getDate();
        status=(String) s.getSelectedItem();
        
        try(Connection con = DB.getConnection()) {
            String sql="UPDATE voter SET citizen_nic=?,electoral_district=?,registration_date=?,status=? WHERE voter_id=?";
            PreparedStatement pst=con.prepareStatement(sql);
           
            pst.setString(1, citizennic);
            pst.setString(2, elect);
            java.util.Date utilDate = r.getDate(); 
                if (utilDate != null) {
                    java.sql.Date sqlDate = new java.sql.Date(utilDate.getTime()); 
                    pst.setDate(3, sqlDate); 
                }else {
                pst.setNull(3, java.sql.Types.DATE); 
                }                
            String status = (String) s.getSelectedItem();
            pst.setString(4, status);
            pst.setInt(5, voterid);

            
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
        voterid=Integer.parseInt(v.getText());
        
        try(Connection con = DB.getConnection()) {
            String sql="DELETE FROM voter WHERE voter_id = ?";
            PreparedStatement pst=con.prepareStatement(sql);
            pst.setInt(1, voterid);
            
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
  

public class VoterValidation {

    public static boolean validateVoter(
            String voterIdText,
            String citizenNIC,
            String electoralDistrict,
            Date registrationDate,
            String status
    ) {
        
        if (voterIdText == null || voterIdText.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Voter ID cannot be empty.");
            return false;
        }
        try {
            int voterId = Integer.parseInt(voterIdText.trim());
            if (voterId <= 0) {
                JOptionPane.showMessageDialog(null, "Voter ID must be greater than 0.");
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Voter ID must be a valid number.");
            return false;
        }

        
        if (citizenNIC == null || citizenNIC.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Citizen NIC cannot be empty.");
            return false;
        }
        // NIC: 9 digits optionally followed by V/v/X/x
        if (!citizenNIC.matches("^\\d{9,12}[VvXx]?$")) {
            JOptionPane.showMessageDialog(null, "Citizen NIC must contain 9 digits followed optionally by V, v, X, or x.");
            return false;
        }

        
        if (electoralDistrict == null || electoralDistrict.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Electoral District cannot be empty.");
            return false;
        }
        if (!electoralDistrict.matches("[A-Za-z ]+")) {
            JOptionPane.showMessageDialog(null, "Electoral District can only contain letters and spaces.");
            return false;
        }

        
        if (registrationDate == null) {
            JOptionPane.showMessageDialog(null, "Registration Date must be selected.");
            return false;
        }

        
        if (status == null || status.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Status must be selected.");
            return false;
        }
        if (!status.matches("Active|Inactive|Deceased|Transferred")) {
            JOptionPane.showMessageDialog(null, "Status must be one of: Active, Inactive, Deceased, Transferred.");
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
        c = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        e = new javax.swing.JTextField();
        jLabel12 = new javax.swing.JLabel();
        add = new javax.swing.JButton();
        update = new javax.swing.JButton();
        delete = new javax.swing.JButton();
        clear = new javax.swing.JButton();
        jLabel7 = new javax.swing.JLabel();
        v = new javax.swing.JTextField();
        s = new javax.swing.JComboBox<>();
        r = new com.toedter.calendar.JDateChooser();
        jPanel14 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        table = new rojerusan.RSTableMetro();
        jLabel2 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();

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

        c.setPreferredSize(new java.awt.Dimension(64, 26));
        jPanel2.add(c, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 130, 250, 30));

        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("Citizen NIC");
        jPanel2.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 110, 110, 20));

        jLabel9.setForeground(new java.awt.Color(255, 255, 255));
        jLabel9.setText("electoral_district");
        jPanel2.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 170, 150, 20));

        jLabel10.setForeground(new java.awt.Color(255, 255, 255));
        jLabel10.setText("registration_date");
        jPanel2.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 230, 140, 20));

        e.setPreferredSize(new java.awt.Dimension(64, 26));
        jPanel2.add(e, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 190, 250, 30));

        jLabel12.setForeground(new java.awt.Color(255, 255, 255));
        jLabel12.setText("Status");
        jPanel2.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 290, 60, 20));

        add.setText("ADD");
        add.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                addActionPerformed(evt);
            }
        });
        jPanel2.add(add, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 380, -1, -1));

        update.setText("UPDATE");
        update.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                updateActionPerformed(evt);
            }
        });
        jPanel2.add(update, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 380, -1, -1));

        delete.setText("DELETE");
        delete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                deleteActionPerformed(evt);
            }
        });
        jPanel2.add(delete, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 380, -1, -1));

        clear.setText("CLEAR");
        clear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                clearActionPerformed(evt);
            }
        });
        jPanel2.add(clear, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 420, -1, -1));

        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("Voter ID");
        jPanel2.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 60, 60, 20));

        v.setPreferredSize(new java.awt.Dimension(64, 26));
        jPanel2.add(v, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 80, 250, 30));

        s.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "<-Select->", "Active", "Inactive", "Deceased", "Transferred" }));
        jPanel2.add(s, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 310, 250, 30));
        jPanel2.add(r, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 250, 250, 30));

        getContentPane().add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 390, 530));

        jPanel14.setBackground(new java.awt.Color(255, 255, 255));
        jPanel14.setPreferredSize(new java.awt.Dimension(100, 443));

        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Voter ID", "Citizen NIC", "electoral_district", "registration_date", "Status"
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
        jLabel2.setText("Voter Manage");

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

        jLabel11.setFont(new java.awt.Font("Yu Gothic UI Semibold", 1, 36)); // NOI18N
        jLabel11.setText("-");
        jLabel11.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel11MouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jLabel11MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                jLabel11MouseExited(evt);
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
                        .addComponent(jLabel11)
                        .addGap(16, 16, 16)
                        .addComponent(jLabel8)
                        .addContainerGap())))
        );
        jPanel14Layout.setVerticalGroup(
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel14Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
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
        voter_select home=new voter_select();
        home.setVisible(true);
        dispose();
    }//GEN-LAST:event_jLabel1MouseClicked

    private void tableMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tableMouseClicked
        // TODO add your handling code here:
        int rowNO=table.getSelectedRow();
        TableModel model=table.getModel();
        
        v.setText(model.getValueAt(rowNO, 0).toString());
        c.setText(model.getValueAt(rowNO, 1).toString());
        e.setText(model.getValueAt(rowNO, 2).toString());
        java.util.Date date = (java.util.Date) model.getValueAt(rowNO, 3); 
        r.setDate(date);
        String Role = model.getValueAt(rowNO, 4).toString().trim();
        s.setSelectedItem(Role);

        
        
    }//GEN-LAST:event_tableMouseClicked

    private void addActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addActionPerformed
        // TODO add your handling code here:
                                                
     boolean valid = VoterValidation.validateVoter(
        v.getText(),                     
        c.getText(),                     
        e.getText(),                     
        r.getDate(),                     
        (String) s.getSelectedItem()     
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
        boolean valid = VoterValidation.validateVoter(
        v.getText(),                     
        c.getText(),                     
        e.getText(),                     
        r.getDate(),                     
        (String) s.getSelectedItem()     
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
        v.setText("");
        c.setText("");
        e.setText("");
        r.setDate(null);        
        s.setSelectedItem("<-Select->");
       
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

    private void jLabel11MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel11MouseClicked
        // TODO add your handling code here:
        this.setState(welcome.ICONIFIED);
    }//GEN-LAST:event_jLabel11MouseClicked

    private void jLabel11MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel11MouseEntered
        // TODO add your handling code here:
        jLabel11.setForeground(Color.RED);
    }//GEN-LAST:event_jLabel11MouseEntered

    private void jLabel11MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel11MouseExited
        // TODO add your handling code here:
        jLabel11.setForeground(Color.WHITE);
    }//GEN-LAST:event_jLabel11MouseExited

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
                new voter().setVisible(true);            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton add;
    private javax.swing.JTextField c;
    private javax.swing.JButton clear;
    private javax.swing.JButton delete;
    private javax.swing.JTextField e;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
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
    private com.toedter.calendar.JDateChooser r;
    private javax.swing.JComboBox<String> s;
    private rojerusan.RSTableMetro table;
    private javax.swing.JButton update;
    private javax.swing.JTextField v;
    // End of variables declaration//GEN-END:variables

}
