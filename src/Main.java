import java.sql.*;
import java.util.Scanner;
import java.security.MessageDigest;

public class Main {

    static final String URL = "jdbc:mysql://localhost:3306/password_manager";
    static final String USER = "root";
    static final String PASS = "Vetri1234!@#$.><"; // CHANGE THIS

    // 🔐 Hashing function
    public static String hashPassword(String password) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] hash = md.digest(password.getBytes());

        StringBuilder hex = new StringBuilder();
        for (byte b : hash) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }

    public static void main(String[] args) throws Exception {

        Connection con = DriverManager.getConnection(URL, USER, PASS);
        Scanner sc = new Scanner(System.in);

        // 🔑 Master Login
        System.out.print("Enter Master Password: ");
        String master = sc.next();

        if (!master.equals("admin123")) {
            System.out.println("❌ Wrong password");
            return;
        }

        while (true) {
            System.out.println("\n1. Add Account");
            System.out.println("2. View Accounts");
            System.out.println("3. Delete Account");
            System.out.println("4. Exit");
            System.out.print("Enter choice: ");

            int ch = sc.nextInt();

            switch (ch) {

                case 1:
                    System.out.print("Website: ");
                    String site = sc.next();
                    System.out.print("Username: ");
                    String user = sc.next();
                    System.out.print("Password: ");
                    String pass = sc.next();

                    String insert = "INSERT INTO vault(website, username, password) VALUES (?, ?, ?)";
                    PreparedStatement ps = con.prepareStatement(insert);

                    ps.setString(1, site);
                    ps.setString(2, user);
                    ps.setString(3, hashPassword(pass)); // 🔐 hashed

                    ps.executeUpdate();
                    System.out.println("✅ Saved");
                    break;

                case 2:
                    Statement stmt = con.createStatement();
                    ResultSet rs = stmt.executeQuery("SELECT * FROM vault");

                    while (rs.next()) {
                        System.out.println(
                                rs.getInt("id") + " | " +
                                        rs.getString("website") + " | " +
                                        rs.getString("username") + " | ******"
                        );
                    }
                    break;

                case 3:
                    System.out.print("Enter ID to delete: ");
                    int id = sc.nextInt();

                    String delete = "DELETE FROM vault WHERE id=?";
                    PreparedStatement ps2 = con.prepareStatement(delete);
                    ps2.setInt(1, id);

                    ps2.executeUpdate();
                    System.out.println("🗑️ Deleted");
                    break;

                case 4:
                    con.close();
                    System.out.println("👋 Exit");
                    return;

                default:
                    System.out.println("Invalid choice");
            }
        }
    }
}