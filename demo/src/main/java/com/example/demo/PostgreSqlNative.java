import java.sql.*;
import java.util.Arrays;
import java.util.Properties;

public class NativePostgres{
    String url = "jdbc:postgresql://localhost:8082/gifts_registry";
    String username = "postgres";
    String password = "mysecretpassword";
    Connection connect = DriverManager.getConnection(url, username, password);

    Statement statement = connect.createStatement();
    ResultSet sqlResults = statement.executeQuery("SELECT * FROM gift;");

    while(sqlResults.next()){
        Systems.out.println(sqlResults.getString("recipient_name") + " - " + sqlResults.getInt("account_id"));
    }
    String sqlStatement = "INSERT INTO gift(account_id, recipient_id, gift_name, gift_url, requested_gift_amount, cost_of_gift, 
    gift_color, gift_size)";
    PreparedStatement prepareStatement = connect.prepareStatement(sql);
    prepareStatement.int(1, 1);
    prepareStatement.int(2,1);
    prepareStatement.string(3, "Toy car");
    prepareStatement.string(4, "Test URL");
    prepareStatement.int(5, 1);
    prepareStatement.float(6, 19.99);
    prepareStatement.string(7, "Navy Blue");
    prepareStatement.string(8, "24 inches");
    prepareStatement.executeUpdate();

    statement.executeUpdate("UPDATE gift SET gift_name = 'Toy Boat' WHERE recipient_id = 1");

    statement.executeUpdate("DELETE FROM gift WHERE recipient_id = 1");

    sqlResults.close();
    statement.close();
    connect.close();

    // public ResultSet resultSQL(String sqlStatement){
        
    // }
}