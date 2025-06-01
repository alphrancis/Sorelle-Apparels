package src.java.Class;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.*;

public class Total {
    private JTextField producttxt;
    private JLabel lblCategory;
    private JTextField quantitytxt;
    private JTextField pricetxt;
    private JLabel lbltotal;

    public Total(JTextField producttxt, JLabel lblCategory,
                 JTextField quantitytxt, JTextField pricetxt, JLabel lbltotal) {
        this.producttxt = producttxt;
        this.lblCategory = lblCategory;
        this.quantitytxt = quantitytxt;
        this.pricetxt = pricetxt;
        this.lbltotal = lbltotal;
    }

    public void calculateAndDisplayTotal() {
        double subtotal = calculateSubtotal();
        displayTotalPrice(subtotal);
    }

    private double calculateSubtotal() {
        String productName = producttxt.getText().trim();  
        String category = lblCategory.getText().toString(); 
        String qtyStr = quantitytxt.getText().trim();

        double subtotal = 0.0;

        try {
            int quantity = Integer.parseInt(qtyStr);

            Connection con = Connection_Provider.getCon();
            PreparedStatement pst = con.prepareStatement(
                "SELECT SellingPrice, Quantity FROM Products WHERE Productname = ? AND Category = ?"
            );
            pst.setString(1, productName);
            pst.setString(2, category);

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                double price = rs.getDouble("SellingPrice");  
                int availableStock = rs.getInt("Quantity");

                if (quantity <= availableStock) {
                    subtotal = price * quantity;
                    pricetxt.setText(String.valueOf(price));
                } else {
                    JOptionPane.showMessageDialog(null, "Not enough stock available.");
                }
            } else {
                JOptionPane.showMessageDialog(null, "Product not found.");
            }

            rs.close();
            pst.close();
            con.close();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Invalid quantity.");
        } catch (Exception e) {
            e.printStackTrace(); 
        }

        return subtotal;
    }

    private void displayTotalPrice(double subtotal) {
        double tax = subtotal * 0.10;
        double total = subtotal + tax;

        lbltotal.setText("<html>"
            + "Subtotal: ₱" + String.format("%.2f", subtotal) + "<br>"
            + "Tax (10%): ₱" + String.format("%.2f", tax) + "<br><br>"
            + "<b>Total: ₱" + String.format("%.2f", total) + "</b>"
            + "</html>");
    }
}
