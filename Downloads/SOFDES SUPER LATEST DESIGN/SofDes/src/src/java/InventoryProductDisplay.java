
package src.java;

/**
 *
 * @author alphr
 */

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import src.java.Class.Products;
import src.java.Class.ProductsFetcher;
import src.java.Class.SearchFetcher;
import static src.java.HomePage.Monitor;

public class InventoryProductDisplay extends javax.swing.JFrame {
     public JPanel panel;
     private final List<Products> selectedProducts = new ArrayList<>();
 
    public InventoryProductDisplay()throws IOException {
        initComponents();
        this.setLocationRelativeTo(null);
        
        setSize(1280, 689);
        
        panel = new JPanel();
        panel.setBackground(new Color(164,180,101));
        panel.setLayout(new GridBagLayout()); // Dynamic rows
        panel.setPreferredSize(new Dimension(right_panel.getWidth(),right_panel.getHeight()));
        panel.setMinimumSize(new Dimension(right_panel.getWidth(),right_panel.getHeight()));
        
        JScrollPane scrollPane = new JScrollPane(panel);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER); 
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED); 

        right_panel.setLayout(new BorderLayout());
        right_panel.add(scrollPane, BorderLayout.CENTER);

       
        loadData("All");
        
        
       SearchProduct.getDocument().addDocumentListener(new DocumentListener() {
    @Override
    public void insertUpdate(DocumentEvent e) { searchProducts(); }
    @Override
    public void removeUpdate(DocumentEvent e) { searchProducts(); }
    @Override
    public void changedUpdate(DocumentEvent e) { searchProducts(); }

    private void searchProducts() {
        try {
            String searchQuery = SearchProduct.getText().trim(); 
            loadDataBySearch(searchQuery); 
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}); 

        
        
     categoryComboBox.addActionListener(e -> {
        try {
            String selectedCategory = (String)categoryComboBox.getSelectedItem(); 
            loadData(selectedCategory); 
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    });
     checkout.addActionListener(e -> {
            for (Products product : selectedProducts) {
                System.out.println("Selected Product: " + product.getName() + product.getCostPrice() + product.getSellingPrice() + product.getQuantity() + product.getImagePath());
            }
        });
        setVisible(true);

    }
    
    public void loadData(String category) throws IOException {
    try {
        panel.removeAll();
        panel.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        List<Products> products;
        if (category.equals("All")) {
            products = ProductsFetcher.fetchProducts("All"); 
        } else {
            products = ProductsFetcher.fetchProducts(category); 
        }

        int row = 0, col = 0;
        for (Products product : products) {
            JPanel productPanel = createProductsPanel(product);

            gbc.gridx = col;
            gbc.gridy = row;
            panel.add(productPanel, gbc);

            col++;
            if (col == 4) { 
                col = 0;
                row++;
            }
        }

        panel.revalidate();
        panel.repaint();

    } catch (SQLException e) {
        e.printStackTrace();
    }
}
    
    public void loadDataBySearch(String searchQuery) throws IOException {
    try {
        if (searchQuery.isEmpty()) {
            loadData("All"); 
            return;
        }

        panel.removeAll();
        panel.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        List<Products> products = SearchFetcher.searchProducts(searchQuery); 

        int row = 0, col = 0;
        for (Products product : products) {
            JPanel productPanel = createProductsPanel(product);
            gbc.gridx = col;
            gbc.gridy = row;
            panel.add(productPanel, gbc);

            col++;
            if (col == 4) { 
                col = 0;
                row++;
            }
        }

        panel.revalidate();
        panel.repaint();

    } catch (SQLException e) {
        e.printStackTrace();
    }
}
    
    private JPanel createProductsPanel(Products product) {
    JPanel productsPanel = new JPanel();
    productsPanel.setLayout(new BoxLayout(productsPanel, BoxLayout.Y_AXIS));
    productsPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
    productsPanel.setBackground(new Color(204, 229, 255));

    // Ensure panel expands based on image size
    productsPanel.setPreferredSize(new Dimension(175, 300)); 
    productsPanel.setMaximumSize(new Dimension(175, 300));
    productsPanel.setMinimumSize(new Dimension(175, 300));

    // Load & scale image dynamically
    ImageIcon icon = new ImageIcon(product.getImagePath());
    int panelWidth = productsPanel.getWidth() - 20;
    int panelHeight = 200; 

    Image img = icon.getImage().getScaledInstance(panelWidth, panelHeight, Image.SCALE_SMOOTH);
    JLabel imageLabel = new JLabel(new ImageIcon(img), SwingConstants.CENTER);

    // Name & Price Labels (
    JLabel nameLabel = new JLabel(product.getName(), SwingConstants.CENTER);
    JLabel costpriceLabel = new JLabel("Cost Price: ₱" + product.getCostPrice(), SwingConstants.CENTER);
    JLabel sellingpriceLabel = new JLabel("Selling Price: ₱" + product.getSellingPrice(), SwingConstants.CENTER);
    JLabel quantityLabel = new JLabel("Quantity:  " + product.getQuantity(), SwingConstants.CENTER);

    nameLabel.setFont(new Font("Arial", Font.BOLD, 16));
    costpriceLabel.setFont(new Font("Arial", Font.PLAIN, 14));
    sellingpriceLabel.setFont(new Font("Arial", Font.PLAIN, 14));
    quantityLabel.setFont(new Font("Arial", Font.BOLD, 14));

    nameLabel.setMaximumSize(new Dimension(250, 30)); 
    costpriceLabel.setMaximumSize(new Dimension(250, 30)); 
    sellingpriceLabel.setMaximumSize(new Dimension(250, 30)); 
    quantityLabel.setMaximumSize(new Dimension(250, 30)); 

    // Add components (Image → Name → Price)
    productsPanel.add(imageLabel);
    productsPanel.add(Box.createRigidArea(new Dimension(0, 5))); 
    productsPanel.add(nameLabel);
    productsPanel.add(costpriceLabel);
    productsPanel.add(sellingpriceLabel);
    productsPanel.add(quantityLabel);
    
    productsPanel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (!selectedProducts.contains(product)) {
                    selectedProducts.add(product); 
                    productsPanel.setBackground(new Color(204, 255, 204));
                } else {
                    selectedProducts.remove(product);
                    productsPanel.setBackground(new Color(204, 229, 255));
                }
            }
        });
    return productsPanel;
}

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        addProducts = new javax.swing.JButton();
        refresh = new javax.swing.JButton();
        backBtn = new javax.swing.JButton();
        checkout = new javax.swing.JButton();
        right_panel = new javax.swing.JPanel();
        SearchProduct = new javax.swing.JTextField();
        categoryComboBox = new javax.swing.JComboBox<>();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setUndecorated(true);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(245, 236, 213));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        addProducts.setBackground(new java.awt.Color(164, 180, 101));
        addProducts.setFont(new java.awt.Font("Perpetua", 0, 14)); // NOI18N
        addProducts.setIcon(new javax.swing.ImageIcon(getClass().getResource("/elements/add.png"))); // NOI18N
        addProducts.setText("Add Products");
        addProducts.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                addProductsActionPerformed(evt);
            }
        });
        jPanel1.add(addProducts, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 140, 120, 60));

        refresh.setBackground(new java.awt.Color(164, 180, 101));
        refresh.setFont(new java.awt.Font("Perpetua", 0, 14)); // NOI18N
        refresh.setIcon(new javax.swing.ImageIcon(getClass().getResource("/elements/refresh.png"))); // NOI18N
        refresh.setText("   Refresh");
        refresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                refreshActionPerformed(evt);
            }
        });
        jPanel1.add(refresh, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 270, 120, 60));

        backBtn.setBackground(new java.awt.Color(164, 180, 101));
        backBtn.setFont(new java.awt.Font("Perpetua", 0, 14)); // NOI18N
        backBtn.setText("Back");
        backBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                backBtnActionPerformed(evt);
            }
        });
        jPanel1.add(backBtn, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 10, 112, 38));

        checkout.setBackground(new java.awt.Color(164, 180, 101));
        checkout.setFont(new java.awt.Font("Perpetua", 0, 14)); // NOI18N
        checkout.setIcon(new javax.swing.ImageIcon(getClass().getResource("/elements/Order.png"))); // NOI18N
        checkout.setText("   Order");
        checkout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                checkoutActionPerformed(evt);
            }
        });
        jPanel1.add(checkout, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 490, 120, 60));

        right_panel.setBackground(new java.awt.Color(164, 180, 101));

        javax.swing.GroupLayout right_panelLayout = new javax.swing.GroupLayout(right_panel);
        right_panel.setLayout(right_panelLayout);
        right_panelLayout.setHorizontalGroup(
            right_panelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1120, Short.MAX_VALUE)
        );
        right_panelLayout.setVerticalGroup(
            right_panelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 630, Short.MAX_VALUE)
        );

        jPanel1.add(right_panel, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 50, 1120, 630));

        SearchProduct.setFont(new java.awt.Font("Perpetua", 0, 14)); // NOI18N
        SearchProduct.setText("Search Product Here...");
        SearchProduct.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                SearchProductMouseClicked(evt);
            }
        });
        SearchProduct.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                SearchProductActionPerformed(evt);
            }
        });
        jPanel1.add(SearchProduct, new org.netbeans.lib.awtextra.AbsoluteConstraints(390, 10, 292, 35));

        categoryComboBox.setFont(new java.awt.Font("Perpetua", 0, 14)); // NOI18N
        categoryComboBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Shirt", "Pants", "Hoodie" }));
        jPanel1.add(categoryComboBox, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 10, 202, 35));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1300, 685));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void addProductsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addProductsActionPerformed
        AddProducts add = new AddProducts();
        add.setVisible(true);
        
    }//GEN-LAST:event_addProductsActionPerformed

    private void refreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_refreshActionPerformed
        try {
            loadData("All");
        } catch (IOException ex) {
            Logger.getLogger(InventoryProductDisplay.class.getName()).log(Level.SEVERE, null, ex);
        }
    }//GEN-LAST:event_refreshActionPerformed

    private void backBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_backBtnActionPerformed
        this.dispose();
        InventoryPage inv =new InventoryPage();
        Monitor.removeAll();
        Monitor.add(inv).setVisible(true);
    }//GEN-LAST:event_backBtnActionPerformed

    private void checkoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_checkoutActionPerformed
        OrderPage order = new OrderPage();
        order.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_checkoutActionPerformed

    private void SearchProductMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_SearchProductMouseClicked
        SearchProduct.setText("");
    }//GEN-LAST:event_SearchProductMouseClicked

    private void SearchProductActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_SearchProductActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_SearchProductActionPerformed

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
            java.util.logging.Logger.getLogger(InventoryProductDisplay.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(InventoryProductDisplay.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(InventoryProductDisplay.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(InventoryProductDisplay.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    new InventoryProductDisplay().setVisible(true);
                } catch (IOException ex) {
                    Logger.getLogger(InventoryProductDisplay.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextField SearchProduct;
    private javax.swing.JButton addProducts;
    private javax.swing.JButton backBtn;
    private javax.swing.JComboBox<String> categoryComboBox;
    private javax.swing.JButton checkout;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JButton refresh;
    private javax.swing.JPanel right_panel;
    // End of variables declaration//GEN-END:variables
}
