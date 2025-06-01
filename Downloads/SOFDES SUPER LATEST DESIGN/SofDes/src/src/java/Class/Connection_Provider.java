/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package src.java.Class;

import java.sql.Connection;
import java.sql.DriverManager;

/**
 *
 * @author raine
 */
public class Connection_Provider {
    public static Connection getCon(){
        try{
        String sUrl = "jdbc:mysql://localhost:3306/sofdes";
        String sUser = "root";
        String sPass = "";
        Class.forName("com.mysql.cj.jdbc.Driver");
        //Establish the Connection to Database
        Connection con = DriverManager.getConnection(sUrl, sUser, sPass);
        return con;
        }
        catch(Exception e){
            System.out.println(e);
            return null;
        }
}
}
