
package src.java.Class;


public class Products {
        private String name;
        private int costPrice;
        private int sellingPrice;
        private int quantity;
        private String imagePath;
        
        public Products(String name, int costPrice, int sellingPrice, int quantity,  String imagePath){
        this.name = name;
        this.costPrice = costPrice;
        this.sellingPrice = sellingPrice;
        this.quantity = quantity;
        this.imagePath = imagePath;
    }
    
    public String getName(){ return name;}
    public int getCostPrice(){ return costPrice;}
    public int getSellingPrice(){ return sellingPrice;}
    public int getQuantity(){ return quantity;}
    public String getImagePath(){ return imagePath;} 
}
