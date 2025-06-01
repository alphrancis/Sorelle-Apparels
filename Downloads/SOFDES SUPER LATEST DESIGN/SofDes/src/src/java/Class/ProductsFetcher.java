
package src.java.Class;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductsFetcher {
    public static List<Products> fetchProducts(String category) throws SQLException, IOException {
    List<Products> products = new ArrayList<>();
    Connection connection = Connection_Provider.getCon();
 
    String query;
    if (category.equals("All")) {
        query = "SELECT * FROM products"; 
    } else {
        query = "SELECT * FROM products WHERE Category = ?";
    }

    PreparedStatement statement = connection.prepareStatement(query);

    if (!category.equals("All")) {
        statement.setString(1, category); 
    }

    ResultSet resultSet = statement.executeQuery();
    
    while (resultSet.next()) {
        String name = resultSet.getString("Productname");
        int costPrice = resultSet.getInt("CostPrice");
        int sellingPrice = resultSet.getInt("SellingPrice");
        int quantity = resultSet.getInt("Quantity");
        byte[] imageBytes = resultSet.getBytes("img");

        String imagePath = saveImage(imageBytes, name);
        
        products.add(new Products(name, costPrice, sellingPrice, quantity, imagePath));
    }

    resultSet.close();
    statement.close();
    connection.close();

    return products;
}
    
    private static String saveImage(byte[] imageBytes, String imageName) {
        String folderPath = System.getProperty("user.dir") + "/images/";
        File folder = new File(folderPath);
        if (!folder.exists()) {
            folder.mkdirs(); // Ensure directory exists
        }

        String filePath = folderPath + imageName + ".png";
        File imageFile = new File(filePath);

        try (FileOutputStream fos = new FileOutputStream(imageFile)) {
            fos.write(imageBytes);
            fos.flush();
            fos.close();
        } catch (IOException e) {
            System.out.println("Image Saving Error: " + e.getMessage());
            return null;
        }

        if (imageFile.exists()) {
            System.out.println("Image saved successfully: " + filePath);
        } else {
            System.out.println(" Image was NOT saved correctly!");
        }

        return imageFile.exists() ? filePath : null;
    }
}
