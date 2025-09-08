package database;

import java.sql.*;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
public class ConnectionConfig{    
   private static final String url = "jdbc:mysql://127.0.0.1:3306/petshop_management";
    private static final String name = "petshop";
    private static final String password = "petshop123";

    private static HikariConfig config = new HikariConfig();
    private static HikariDataSource dataSource;

    static{
        config.setJdbcUrl(url);
        config.setUsername(name);
        config.setPassword(password);

        config.setMaximumPoolSize(10);///maximum connection
        config.setMinimumIdle(4); /// number of idle(nhan roi) connections
        config.setIdleTimeout(100000);///max time of a connection in idle mode
        config.setMaxLifetime(1500000);///max time of a connectiong 
        config.setConnectionTimeout(10000);/// time to wait for getting connection when overloading
        dataSource = new HikariDataSource(config);
    }

    public static Connection getConnection() throws SQLException{
        return dataSource.getConnection();
    }
    
    

}