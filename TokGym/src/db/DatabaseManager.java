package db;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import model.GymClass;
import model.Member;
import model.RedeemTransaction;
import model.TokenTransaction;
import model.TopUpTransaction;

public class DatabaseManager {
    private static final String DEFAULT_DB_PATH = "database/tok_gym.db";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String dbPath;
    private final String dbUrl;

    public DatabaseManager() {
        this(DEFAULT_DB_PATH);
    }

    public DatabaseManager(String dbPath) {
        this.dbPath = dbPath;
        this.dbUrl = "jdbc:sqlite:" + dbPath;
        ensureDatabaseDirectory();
        initDatabase();
    }

    private void ensureDatabaseDirectory() {
        File dbFile = new File(dbPath);
        File parent = dbFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
    }

    public Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(dbUrl);
        try (Statement pragma = conn.createStatement()) {
            pragma.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    public void initDatabase() {
        String createMembersTable = """
                CREATE TABLE IF NOT EXISTS members (
                    member_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    whatsapp TEXT NOT NULL UNIQUE,
                    token_balance INTEGER NOT NULL DEFAULT 0
                );
                """;

        String createClassesTable = """
                CREATE TABLE IF NOT EXISTS classes (
                    class_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    class_name TEXT NOT NULL,
                    token_cost INTEGER NOT NULL
                );
                """;

        String createTransactionsTable = """
                CREATE TABLE IF NOT EXISTS transactions (
                    tx_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    member_id INTEGER NOT NULL,
                    class_id INTEGER,
                    type TEXT NOT NULL CHECK(type IN ('TOPUP', 'REDEEM')),
                    token_amount INTEGER NOT NULL,
                    tx_date TEXT NOT NULL,
                    FOREIGN KEY (member_id) REFERENCES members(member_id),
                    FOREIGN KEY (class_id) REFERENCES classes(class_id)
                );
                """;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createMembersTable);
            stmt.execute(createClassesTable);
            stmt.execute(createTransactionsTable);
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menginisialisasi database SQLite: " + e.getMessage(), e);
        }
    }

    public boolean isWhatsappExists(String whatsapp) {
        String sql = "SELECT 1 FROM members WHERE whatsapp = ? LIMIT 1";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, whatsapp);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memeriksa nomor WhatsApp: " + e.getMessage(), e);
        }
    }

    public Member addMember(String name, String whatsapp) {
        String sql = "INSERT INTO members (name, whatsapp, token_balance) VALUES (?, ?, 0)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, whatsapp);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                int id = keys.next() ? keys.getInt(1) : -1;
                return new Member(id, name, whatsapp, 0);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menambahkan member: " + e.getMessage(), e);
        }
    }

    public Member getMemberById(int memberId) {
        String sql = "SELECT member_id, name, whatsapp, token_balance FROM members WHERE member_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Member(
                            rs.getInt("member_id"),
                            rs.getString("name"),
                            rs.getString("whatsapp"),
                            rs.getInt("token_balance")
                    );
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil data member: " + e.getMessage(), e);
        }
    }

    public List<Member> getAllMembers() {
        List<Member> members = new ArrayList<>();
        String sql = "SELECT member_id, name, whatsapp, token_balance FROM members ORDER BY member_id ASC";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                members.add(new Member(
                        rs.getInt("member_id"),
                        rs.getString("name"),
                        rs.getString("whatsapp"),
                        rs.getInt("token_balance")
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat daftar member: " + e.getMessage(), e);
        }
        return members;
    }

    public GymClass addClass(String className, int tokenCost) {
        String sql = "INSERT INTO classes (class_name, token_cost) VALUES (?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, className);
            ps.setInt(2, tokenCost);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                int id = keys.next() ? keys.getInt(1) : -1;
                return new GymClass(id, className, tokenCost);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menambahkan kelas: " + e.getMessage(), e);
        }
    }

    public List<GymClass> getAllClasses() {
        List<GymClass> classes = new ArrayList<>();
        String sql = "SELECT class_id, class_name, token_cost FROM classes ORDER BY class_id ASC";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                classes.add(new GymClass(
                        rs.getInt("class_id"),
                        rs.getString("class_name"),
                        rs.getInt("token_cost")
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat daftar kelas: " + e.getMessage(), e);
        }
        return classes;
    }

    public void topUpToken(int memberId, int amount) {
        String updateSql = "UPDATE members SET token_balance = token_balance + ? WHERE member_id = ?";
        String insertTxSql = """
                INSERT INTO transactions (member_id, class_id, type, token_amount, tx_date)
                VALUES (?, ?, 'TOPUP', ?, ?)
                """;
        String now = LocalDateTime.now().format(DATE_FORMAT);

        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement updatePs = conn.prepareStatement(updateSql);
                 PreparedStatement txPs = conn.prepareStatement(insertTxSql)) {

                updatePs.setInt(1, amount);
                updatePs.setInt(2, memberId);
                int updated = updatePs.executeUpdate();
                if (updated == 0) {
                    conn.rollback();
                    throw new IllegalArgumentException("Member tidak ditemukan.");
                }

                txPs.setInt(1, memberId);
                txPs.setNull(2, Types.INTEGER);
                txPs.setInt(3, amount);
                txPs.setString(4, now);
                txPs.executeUpdate();

                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        } catch (RuntimeException e) {
            throw e;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memproses top-up token: " + e.getMessage(), e);
        }
    }

    public boolean redeemToken(int memberId, int classId, int tokenCost) {
        String updateSql = """
                UPDATE members
                SET token_balance = token_balance - ?
                WHERE member_id = ? AND token_balance >= ?
                """;
        String insertTxSql = """
                INSERT INTO transactions (member_id, class_id, type, token_amount, tx_date)
                VALUES (?, ?, 'REDEEM', ?, ?)
                """;
        String now = LocalDateTime.now().format(DATE_FORMAT);

        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement updatePs = conn.prepareStatement(updateSql);
                 PreparedStatement txPs = conn.prepareStatement(insertTxSql)) {

                updatePs.setInt(1, tokenCost);
                updatePs.setInt(2, memberId);
                updatePs.setInt(3, tokenCost);
                int updated = updatePs.executeUpdate();
                if (updated == 0) {
                    conn.rollback();
                    return false;
                }

                txPs.setInt(1, memberId);
                txPs.setInt(2, classId);
                txPs.setInt(3, tokenCost);
                txPs.setString(4, now);
                txPs.executeUpdate();

                conn.commit();
                return true;
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        } catch (RuntimeException e) {
            throw e;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memproses redeem token: " + e.getMessage(), e);
        }
    }

    public List<TokenTransaction> getTransactions() {
        List<TokenTransaction> transactions = new ArrayList<>();
        String sql = """
                SELECT t.tx_id, t.member_id, m.name AS member_name,
                       t.class_id, c.class_name, t.type, t.token_amount, t.tx_date
                FROM transactions t
                JOIN members m ON t.member_id = m.member_id
                LEFT JOIN classes c ON t.class_id = c.class_id
                ORDER BY t.tx_id DESC
                """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int txId = rs.getInt("tx_id");
                int memberId = rs.getInt("member_id");
                String memberName = rs.getString("member_name");
                String type = rs.getString("type");
                int amount = rs.getInt("token_amount");
                String date = rs.getString("tx_date");

                if ("TOPUP".equalsIgnoreCase(type)) {
                    transactions.add(new TopUpTransaction(txId, memberId, memberName, amount, date));
                } else {
                    int classId = rs.getInt("class_id");
                    String className = rs.getString("class_name");
                    transactions.add(new RedeemTransaction(txId, memberId, memberName, classId, className, amount, date));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat riwayat transaksi: " + e.getMessage(), e);
        }
        return transactions;
    }
}