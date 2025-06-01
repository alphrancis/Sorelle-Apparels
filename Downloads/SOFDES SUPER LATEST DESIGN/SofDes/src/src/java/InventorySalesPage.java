/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package src.java;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.PreparedStatement;
import java.text.SimpleDateFormat;
import java.text.NumberFormat;
import java.util.Calendar;
import java.util.Date;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import src.java.Class.Connection_Provider;
import static src.java.HomePage.Monitor;

/**
 *
 * @author clarence
 */
public class InventorySalesPage extends javax.swing.JFrame {

    /**
     * Creates new form InventorySalesPage
     */
    public InventorySalesPage() {
       initComponents();
        applyBtn.addActionListener(new java.awt.event.ActionListener() {
        public void actionPerformed(java.awt.event.ActionEvent evt) {
            applyDateFilter();
        }
    });
        tableSales.getColumnModel().getColumn(8).setPreferredWidth(100);
        this.setLocationRelativeTo(null);
    }
private void applyDateFilter() {
        String filterType = dateCb.getSelectedItem().toString();  
        String selectedCategory = category_cb.getSelectedItem().toString();
        Date selectedDate = calendar.getDate();  
        if (selectedDate == null) {
            JOptionPane.showMessageDialog(this, "Please select a date.");
            return;
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String formattedDate = sdf.format(selectedDate);
        String query = "SELECT * FROM sofdes_order WHERE ";
        switch (filterType) {
            case "Day":
                query += "DATE(Order_date) = ?";
                break;
            case "Week":
                query += "YEARWEEK(DATE(Order_date), 1) = YEARWEEK(?, 1)";
                break;
            case "Month":
                query += "MONTH(DATE(Order_date)) = MONTH(?) AND YEAR(DATE(Order_date)) = YEAR(?)";
                break;
            case "Year":
                query += "YEAR(DATE(Order_date)) = YEAR(?)";
                break;
        }
    
    if (!selectedCategory.equals("All")) {
            query += " AND Category = ?";
        }
        DefaultTableModel model = (DefaultTableModel) tableSales.getModel();
        model.setRowCount(0);
        double totalSalesSum = 0.0;
        Calendar cal = Calendar.getInstance();
        cal.setTime(selectedDate);
        Date startDate = null;
        Date endDate = null;
        switch (filterType) {
            case "Day":
                startDate = selectedDate;
                endDate = selectedDate;
                break;
            case "Week":
                cal.setFirstDayOfWeek(Calendar.MONDAY);
                cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
                startDate = cal.getTime();
                cal.add(Calendar.DAY_OF_WEEK, 6);
                endDate = cal.getTime();
                break;
            case "Month":
                cal.set(Calendar.DAY_OF_MONTH, 1);
                startDate = cal.getTime();
                cal.add(Calendar.MONTH, 1);
                cal.add(Calendar.DAY_OF_MONTH, -1);
                endDate = cal.getTime();
                break;
            case "Year":
                cal.set(Calendar.DAY_OF_YEAR, 1);
                startDate = cal.getTime();
                cal.set(Calendar.MONTH, 11); // December
                cal.set(Calendar.DAY_OF_MONTH, 31);
                endDate = cal.getTime();
                break;
        }
        SimpleDateFormat sdfDisplay = new SimpleDateFormat("yyyy-MM-dd");
        String startDateStr = sdfDisplay.format(startDate);
        String endDateStr = sdfDisplay.format(endDate);
        try (Connection con = Connection_Provider.getCon();
             PreparedStatement pst = con.prepareStatement(query)) {
            pst.setString(1, formattedDate);
            if (filterType.equals("Month")) {
                pst.setString(2, formattedDate);
            }
            if (!selectedCategory.equals("All")) {
                pst.setString(filterType.equals("Month") ? 3 : 2, selectedCategory);
            }
            
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[] {
                    rs.getString("Order ID"),
                    rs.getString("Category"),
                    rs.getString("Product_name"),
                    rs.getString("Price"),
                    rs.getString("Quantity"),
                    rs.getString("Total"),
                    rs.getString("Payment_Method"),
                    rs.getString("Staff_name"),
                    rs.getString("Order_date")
                });
                try {
                    totalSalesSum += Double.parseDouble(rs.getString("Total"));
                } catch (NumberFormatException ex) {
                }
            }
            NumberFormat currencyFormat = NumberFormat.getCurrencyInstance();
            String displayText = String.format(
                "Total sales from %s to %s: %s",
                startDateStr,
                endDateStr,
               currencyFormat.format(totalSalesSum)
            );
            lblTotal.setText("<html>"
            + "Total sales from " + startDateStr + " to " + endDateStr + ":<br><br>"
            + "<b>₱" + String.format("%.2f", totalSalesSum) + "</b>"
            + "</html>");
            } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e);
        }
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
        applyBtn = new javax.swing.JButton();
        calendar = new com.toedter.calendar.JDateChooser();
        lblTotal = new javax.swing.JLabel();
        backBtn = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        tableSales = new javax.swing.JTable();
        jLabel1 = new javax.swing.JLabel();
        category_cb = new javax.swing.JComboBox<>();
        dateCb = new javax.swing.JComboBox<>();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setUndecorated(true);
        addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent evt) {
                formComponentShown(evt);
            }
        });
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(245, 236, 213));

        applyBtn.setBackground(new java.awt.Color(164, 180, 101));
        applyBtn.setFont(new java.awt.Font("Perpetua", 0, 14)); // NOI18N
        applyBtn.setText("Apply");
        applyBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                applyBtnActionPerformed(evt);
            }
        });

        calendar.setFont(new java.awt.Font("Perpetua", 0, 14)); // NOI18N

        lblTotal.setFont(new java.awt.Font("Perpetua", 1, 36)); // NOI18N
        lblTotal.setText("Total in the time frame of:");

        backBtn.setBackground(new java.awt.Color(164, 180, 101));
        backBtn.setFont(new java.awt.Font("Perpetua", 0, 18)); // NOI18N
        backBtn.setText("Back");
        backBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                backBtnActionPerformed(evt);
            }
        });

        tableSales.setBackground(new java.awt.Color(164, 180, 101));
        tableSales.setFont(new java.awt.Font("Perpetua", 0, 14)); // NOI18N
        tableSales.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Order ID", "Category", "Product", "Price", "Quantity", "Total", "Payment Method", "Staff Name", "Order Date"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(tableSales);

        jLabel1.setFont(new java.awt.Font("Perpetua", 1, 18)); // NOI18N
        jLabel1.setText("Sort By:");

        category_cb.setFont(new java.awt.Font("Perpetua", 0, 14)); // NOI18N
        category_cb.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "<Please Select Category", "Shirt", "Pants", "Hoodie", "Swimsuit" }));

        dateCb.setFont(new java.awt.Font("Perpetua", 0, 14)); // NOI18N
        dateCb.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Day", "Week", "Month", "Year" }));

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(backBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(45, 45, 45)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(jLabel1)
                                    .addComponent(category_cb, 0, 200, Short.MAX_VALUE)
                                    .addComponent(dateCb, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(calendar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addGap(20, 20, 20))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(applyBtn)
                                .addGap(20, 20, 20)))
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 620, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 920, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(95, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(11, 11, 11)
                .addComponent(backBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addGap(18, 18, 18)
                        .addComponent(category_cb, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(27, 27, 27)
                        .addComponent(dateCb, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(calendar, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(30, 30, 30)
                        .addComponent(applyBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 183, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(29, Short.MAX_VALUE))
        );

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(-7, -1, 1280, 710));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void backBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_backBtnActionPerformed
        InventoryPage inv =new InventoryPage();
        Monitor.removeAll();
        Monitor.add(inv).setVisible(true);
        this.dispose();
    }//GEN-LAST:event_backBtnActionPerformed

    private void formComponentShown(java.awt.event.ComponentEvent evt) {//GEN-FIRST:event_formComponentShown
        DefaultTableModel model = (DefaultTableModel) tableSales.getModel();
        try {
            Connection con = Connection_Provider.getCon();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT *FROM sofdes_order");
            while (rs.next()) {
               model.addRow(new Object[]{
                     rs.getString("Order ID"),
                    rs.getString("Category"),
                    rs.getString("Product_name"),
                    rs.getString("Price"),
                    rs.getString("Quantity"),
                    rs.getString("Total"),
                    rs.getString("Payment_Method"),
                    rs.getString("Staff_name"),
                    rs.getString("Order_date")
            });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e);
        }
    }//GEN-LAST:event_formComponentShown

    private void applyBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_applyBtnActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_applyBtnActionPerformed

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
            java.util.logging.Logger.getLogger(InventorySalesPage.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(InventorySalesPage.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(InventorySalesPage.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(InventorySalesPage.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new InventorySalesPage().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton applyBtn;
    private javax.swing.JButton backBtn;
    private com.toedter.calendar.JDateChooser calendar;
    private javax.swing.JComboBox<String> category_cb;
    private javax.swing.JComboBox<String> dateCb;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JTable tableSales;
    // End of variables declaration//GEN-END:variables
}
