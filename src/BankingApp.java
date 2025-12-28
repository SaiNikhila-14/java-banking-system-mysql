import java.sql.*;
import java.util.Properties;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Scanner;

public class BankingApp {

    private static final String DB_URL;
    private static final String USERNAME;
    private static final String PASSWORD;

    private static Scanner scanner = new Scanner(System.in);

    // Load DB config from config.properties and MySQL driver
    static {
        Properties p = new Properties();
        String url = null, user = null, pass = null;

        try (FileInputStream fis = new FileInputStream("src/config.properties")) {
            p.load(fis);
            url  = p.getProperty("db.url");
            user = p.getProperty("db.user");
            pass = p.getProperty("db.password");
        } catch (IOException e) {
            System.out.println("Failed to load config.properties: " + e.getMessage());
        }

        DB_URL   = url;
        USERNAME = user;
        PASSWORD = pass;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL Driver not found: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        initializeDatabase();

        while (true) {
            System.out.println("\n--- SQL BANKING SYSTEM ---");
            System.out.println("1. Create Account");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Check Balance");
            System.out.println("5. Exit");
            System.out.print("Select: ");

            int choice = scanner.nextInt();
            scanner.nextLine(); // consume newline

            switch (choice) {
                case 1: createAccount(); break;
                case 2: performTransaction("DEPOSIT"); break;
                case 3: performTransaction("WITHDRAW"); break;
                case 4: checkBalance(); break;
                case 5: System.exit(0);
                default: System.out.println("Invalid choice.");
            }
        }
    }

    // Create accounts + transactions tables if they don't exist
    private static void initializeDatabase() {
        String sqlAccounts =
                "CREATE TABLE IF NOT EXISTS accounts (" +
                "  id VARCHAR(11) PRIMARY KEY, " +
                "  name VARCHAR(100) NOT NULL, " +
                "  balance DECIMAL(15,2) DEFAULT 0.00" +
                ");";

        String sqlTransactions =
                "CREATE TABLE IF NOT EXISTS transactions (" +
                "  tx_id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                "  account_id VARCHAR(11) NOT NULL, " +
                "  tx_type ENUM('DEPOSIT','WITHDRAW') NOT NULL, " +
                "  amount DECIMAL(15,2) NOT NULL, " +
                "  balance_after DECIMAL(15,2) NOT NULL, " +
                "  tx_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
                "  description VARCHAR(255), " +
                "  CONSTRAINT fk_tx_account " +
                "    FOREIGN KEY (account_id) REFERENCES accounts(id)" +
                ");";

        try (Connection conn = DriverManager.getConnection(DB_URL, USERNAME, PASSWORD);
             Statement stmt = conn.createStatement()) {

            stmt.execute(sqlAccounts);
            stmt.execute(sqlTransactions);

        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    private static void createAccount() {
        System.out.print("Enter Account Number (ID): ");
        String id = scanner.nextLine();

        // must be exactly 11 digits
        while (!id.matches("\\d{11}")) {
            System.out.println("Invalid account number. It must be exactly 11 digits.");
            System.out.print("Enter Account Number (ID): ");
            id = scanner.nextLine();
        }

        System.out.print("Enter Name: ");
        String name = scanner.nextLine();

        String sql = "INSERT INTO accounts(id, name, balance) VALUES(?, ?, 0.00)";

        try (Connection conn = DriverManager.getConnection(DB_URL, USERNAME, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, id);
            pstmt.setString(2, name);
            pstmt.executeUpdate();
            System.out.println("Success: Account created for " + name);

        } catch (SQLException e) {
            System.out.println("Error creating account (maybe duplicate ID): " + e.getMessage());
        }
    }

    private static void performTransaction(String type) {
        System.out.print("Enter Account ID: ");
        String id = scanner.nextLine();

        // optional: re-use same 11-digit validation
        if (!id.matches("\\d{11}")) {
            System.out.println("Invalid account number format.");
            return;
        }

        System.out.print("Enter Amount: ");
        double amount = scanner.nextDouble();
        scanner.nextLine();

        if (amount <= 0) {
            System.out.println("Invalid amount.");
            return;
        }

        String sqlCheck  = "SELECT balance FROM accounts WHERE id = ?";
        String sqlUpdate = "UPDATE accounts SET balance = ? WHERE id = ?";
        String sqlInsertTx =
                "INSERT INTO transactions(account_id, tx_type, amount, balance_after, description) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(DB_URL, USERNAME, PASSWORD);
             PreparedStatement pstmtCheck = conn.prepareStatement(sqlCheck);
             PreparedStatement pstmtUpdate = conn.prepareStatement(sqlUpdate);
             PreparedStatement pstmtTx = conn.prepareStatement(sqlInsertTx)) {

            // Step 1: Get current balance
            pstmtCheck.setString(1, id);
            ResultSet rs = pstmtCheck.executeQuery();

            if (rs.next()) {
                double currentBalance = rs.getDouble("balance");
                double newBalance;

                if (type.equals("DEPOSIT")) {
                    newBalance = currentBalance + amount;
                } else { // WITHDRAW
                    if (currentBalance >= amount) {
                        newBalance = currentBalance - amount;
                    } else {
                        System.out.println("Insufficient funds!");
                        return;
                    }
                }

                // Step 2: Update balance
                pstmtUpdate.setDouble(1, newBalance);
                pstmtUpdate.setString(2, id);
                pstmtUpdate.executeUpdate();

                // Step 3: Insert transaction record
                pstmtTx.setString(1, id);
                pstmtTx.setString(2, type);
                pstmtTx.setDouble(3, amount);
                pstmtTx.setDouble(4, newBalance);
                pstmtTx.setString(5, type.equals("DEPOSIT") ? "Deposit made" : "Withdrawal made");
                pstmtTx.executeUpdate();

                System.out.println("Transaction Successful! New Balance: " + newBalance);
            } else {
                System.out.println("Account not found.");
            }

        } catch (SQLException e) {
            System.out.println("Transaction Error: " + e.getMessage());
        }
    }

    private static void checkBalance() {
        System.out.print("Enter Account ID: ");
        String id = scanner.nextLine();

        String sql = "SELECT name, balance FROM accounts WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL, USERNAME, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                System.out.println("User: " + rs.getString("name"));
                System.out.println("Current Balance: " + rs.getDouble("balance"));
            } else {
                System.out.println("Account not found.");
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
