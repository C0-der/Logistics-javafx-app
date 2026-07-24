package tsiupackages.logistics;

import java.sql.Connection;
import java.sql.DriverManager;

public class DatabaseTest {
    public Connection databaseLink;

    public Connection getConnection() {
        String databaseName = "TTlogisticsDB";
        String databaseUser = "root";
        String databasePassword = "N12v11a2j1";
        String databaseURL = "jdbc:mysql://127.0.0.1:3306/?user=root/ttlogisticsdb";
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            databaseLink = DriverManager.getConnection(databaseURL,databaseUser,databasePassword);
        }catch (Exception e){
            e.printStackTrace();
        }
        return databaseLink;
    }
}