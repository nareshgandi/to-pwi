
import java.sql.*;

public class EmpCommitDemo {

    public static void main(String[] args) throws Exception {

        String url = args.length > 0 ? args[0]
            : "jdbc:postgresql://127.0.0.1:5432/postgres";

        String user = args.length > 1 ? args[1] : "postgres";
        String password = args.length > 2 ? args[2] : "postgres";

        int empId = (int)(System.currentTimeMillis() % 1000000000);
        int salary = 50000;
        int backendPid = -1;

        System.out.println("Employee ID: " + empId);

        try (Connection conn =
                 DriverManager.getConnection(url, user, password)) {

            conn.setAutoCommit(false);

            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT pg_backend_pid()")) {
                rs.next();
                backendPid = rs.getInt(1);
            }

            System.out.println("PostgreSQL backend PID: " + backendPid);

            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO emp(id, sal) VALUES (?, ?)")) {

                ps.setInt(1, empId);
                ps.setInt(2, salary);
                ps.executeUpdate();
            }

            System.out.println("INSERT completed.");
            System.out.println("Calling conn.commit()...");
            System.out.println("Waiting for synchronous replication...");

            conn.commit();

            System.out.println("COMMIT returned successfully.");

        } catch (SQLException e) {
            System.out.println("\nJDBC EXCEPTION:");
            System.out.println(e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("Commit outcome may be uncertain.");
        }

        System.out.println("\nChecking emp table on primary...");

        try (Connection conn =
                 DriverManager.getConnection(url, user, password);
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT id, sal FROM emp WHERE id = ?")) {

            ps.setInt(1, empId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    System.out.println("RESULT: EMPLOYEE EXISTS");
                    System.out.println("ID: " + rs.getInt("id"));
                    System.out.println("SAL: " + rs.getInt("sal"));
                } else {
                    System.out.println("RESULT: EMPLOYEE NOT FOUND");
                }
            }

        } catch (SQLException e) {
            System.out.println("Verification failed: " + e.getMessage());
        }

        System.out.println("\nDemo completed.");
    }
}

