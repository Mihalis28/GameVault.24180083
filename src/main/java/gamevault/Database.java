package gamevault;
import java.sql.*;

public class Database {
    private final String url, user, password;
    public Database(String server, String user, String password) {
        this.url = "jdbc:sqlserver://" + server + ";databaseName=GameDB;encrypt=true;trustServerCertificate=true;loginTimeout=5";
        this.user = user;
        this.password = password;
    }
    public Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
