import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class SqlFileExecutor {

    /**
     * Executes a .sql file using JDBC.
     * @return null if successful, or a detailed error message string if an error occurs.
     */
    public static String executeSqlFile(String url, String user, String password, String filePath) {
        String sqlContent;
        
        // 1. Read the alternate SQL file
        try {
            sqlContent = Files.readString(Paths.get(filePath));
        } catch (IOException e) {
            return "File Read Error: Could not read file at " + filePath + " -> " + e.getMessage();
        }

        // 2. Connect and execute inside a transaction
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            conn.setAutoCommit(false); // Start transaction

            String[] queries = sqlContent.split(";");
            
            try (Statement stmt = conn.createStatement()) {
                for (int i = 0; i < queries.length; i++) {
                    String query = queries[i].trim();
                    if (query.isEmpty()) {
                        continue;
                    }
                    
                    try {
                        stmt.execute(query);
                    } catch (SQLException queryEx) {
                        // Roll back all previous queries in the file if one fails
                        conn.rollback();
                        return String.format(
                            "SQL Error at statement #%d [SQLState: %s]: %s\nFailed Query: %s",
                            (i + 1),
                            queryEx.getSQLState(),
                            queryEx.getMessage(),
                            query
                        );
                    }
                }
                
                // Commit all changes only if every query succeeded
                conn.commit();
                return null; // No errors present
                
            } catch (SQLException e) {
                conn.rollback();
                return "Execution Error: " + e.getMessage();
            }

        } catch (SQLException connEx) {
            return "Database Connection Error [SQLState: " + connEx.getSQLState() + "]: " + connEx.getMessage();
        }
    }

    public static void main(String[] args) {
        String url = "jdbc:postgresql://localhost:5432/your_database";
        String user = "postgres";
        String password = "your_password";
        String filePath = "path/to/your_script.sql";

        String error = executeSqlFile(url, user, password, filePath);

        if (error != null) {
            System.err.println("Execution failed!");
            System.err.println(error);
            System.exit(1); // Exit with a non-zero status code to signal an error
        } else {
            System.out.println("SQL file executed cleanly with 0 errors.");
        }
    }
}
