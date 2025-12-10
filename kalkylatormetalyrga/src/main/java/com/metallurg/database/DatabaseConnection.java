package com.metallurg.database;

import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class DatabaseConnection {
    private static final String DATABASE_URL = "jdbc:sqlite:metallurg_calculator.db";

    static {
        try {
            Class.forName("org.sqlite.JDBC");
            System.out.println("✓ Драйвер SQLite успешно загружен");
        } catch (ClassNotFoundException e) {
            System.err.println("✗ Драйвер SQLite не найден: " + e.getMessage());
            throw new RuntimeException("Драйвер SQLite не найден", e);
        }
    }

    private static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(DATABASE_URL);
        // Включаем поддержку внешних ключей
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
        }
        return conn;
    }

    public static void createTablesIfNotExist() {
        String[] createTableQueries = {
                // Таблица стальных плавок
                "CREATE TABLE IF NOT EXISTS steel_batches (" +
                        " id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        " batch_number TEXT UNIQUE NOT NULL," +
                        " date TEXT NOT NULL," +
                        " weight REAL NOT NULL CHECK(weight > 0)," +
                        " steel_grade TEXT NOT NULL," +
                        " temperature REAL," +
                        " carbon_content REAL," +
                        " manganese_content REAL," +
                        " oxygen_content REAL," +
                        " notes TEXT," +
                        " created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                        ")",

                // Таблица расчетов раскисления
                "CREATE TABLE IF NOT EXISTS deoxidation_calculations (" +
                        " id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        " calculation_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                        " steel_weight REAL NOT NULL CHECK(steel_weight > 0)," +
                        " initial_oxygen REAL NOT NULL CHECK(initial_oxygen >= 0)," +
                        " target_oxygen REAL NOT NULL CHECK(target_oxygen >= 0)," +
                        " deoxidizer_type TEXT NOT NULL," +
                        " efficiency REAL NOT NULL CHECK(efficiency BETWEEN 0 AND 100)," +
                        " deoxidizer_amount REAL NOT NULL CHECK(deoxidizer_amount >= 0)," +
                        " cost REAL," +
                        " batch_id INTEGER," +
                        " batch_number TEXT," +
                        " notes TEXT," +
                        " FOREIGN KEY (batch_id) REFERENCES steel_batches(id) ON DELETE SET NULL" +
                        ")",

                // Таблица расчетов МНЛЗ
                "CREATE TABLE IF NOT EXISTS ccm_calculations (" +
                        " id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        " calculation_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                        " machine_type TEXT NOT NULL," +
                        " width REAL NOT NULL CHECK(width > 0)," +
                        " thickness REAL NOT NULL CHECK(thickness > 0)," +
                        " speed REAL NOT NULL CHECK(speed > 0)," +
                        " productivity REAL NOT NULL CHECK(productivity >= 0)," +
                        " water_flow REAL NOT NULL CHECK(water_flow >= 0)," +
                        " batch_id INTEGER," +
                        " batch_number TEXT," +
                        " notes TEXT," +
                        " FOREIGN KEY (batch_id) REFERENCES steel_batches(id) ON DELETE SET NULL" +
                        ")"
        };

        try (Connection conn = getConnection()) {
            System.out.println("=== СОЗДАНИЕ ТАБЛИЦ БАЗЫ ДАННЫХ ===");

            for (String query : createTableQueries) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute(query);
                    System.out.println("✓ Таблица создана/проверена");
                } catch (SQLException e) {
                    System.err.println("✗ Ошибка создания таблицы: " + e.getMessage());
                    throw e;
                }
            }

            System.out.println("✓ Все таблицы базы данных созданы/проверены");
            System.out.println("=====================================\n");

        } catch (SQLException e) {
            System.err.println("✗ Критическая ошибка создания таблиц: " + e.getMessage());
            throw new RuntimeException("Ошибка создания таблиц", e);
        }
    }

    // === Методы для стальных плавок ===

    public static int insertSteelBatch(String batchNumber, String date, double weight,
                                       String steelGrade, Double temperature, Double carbonContent,
                                       Double manganeseContent, Double oxygenContent, String notes) {
        System.out.println("=== DEBUG insertSteelBatch ===");
        System.out.println("batchNumber: " + batchNumber);
        System.out.println("date: " + date);
        System.out.println("weight: " + weight + " т");

        String query = "INSERT INTO steel_batches (batch_number, date, weight, steel_grade, " +
                "temperature, carbon_content, manganese_content, oxygen_content, notes) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, batchNumber);
            pstmt.setString(2, date);
            pstmt.setDouble(3, weight);
            pstmt.setString(4, steelGrade);

            if (temperature != null) pstmt.setDouble(5, temperature);
            else pstmt.setNull(5, Types.DOUBLE);

            if (carbonContent != null) pstmt.setDouble(6, carbonContent);
            else pstmt.setNull(6, Types.DOUBLE);

            if (manganeseContent != null) pstmt.setDouble(7, manganeseContent);
            else pstmt.setNull(7, Types.DOUBLE);

            if (oxygenContent != null) pstmt.setDouble(8, oxygenContent);
            else pstmt.setNull(8, Types.DOUBLE);

            pstmt.setString(9, notes != null ? notes : "");

            int rows = pstmt.executeUpdate();
            System.out.println("Rows inserted in steel_batches: " + rows);

            if (rows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    int id = rs.getInt(1);
                    System.out.println("✓ Плавка сохранена с ID: " + id);
                    return id;
                }
            }
            System.out.println("✗ Не удалось получить ID плавки");
            return -1;

        } catch (SQLException e) {
            System.err.println("✗ Ошибка SQL при сохранении плавки: " + e.getMessage());
            e.printStackTrace();
            return -1;
        }
    }

    // === Методы для расчетов МНЛЗ ===

    public static int insertCCMCalculation(Date calculationDate, String machineType,
                                           double width, double thickness, double speed,
                                           double productivity, double waterFlow,
                                           int batchId, String notes) {

        System.out.println("\n=== DEBUG insertCCMCalculation ===");
        System.out.println("machineType: " + machineType);
        System.out.println("width: " + width + " мм");
        System.out.println("thickness: " + thickness + " мм");
        System.out.println("speed: " + speed + " м/мин");
        System.out.println("productivity: " + productivity + " т/ч");
        System.out.println("waterFlow: " + waterFlow + " м³/ч");
        System.out.println("batchId: " + batchId);
        System.out.println("notes: " + notes);

        // Получаем номер плавки если batchId > 0
        String batchNumber = null;
        if (batchId > 0) {
            batchNumber = getBatchNumberById(batchId);
            System.out.println("Найден номер плавки: " + batchNumber);
        }

        String query = "INSERT INTO ccm_calculations " +
                "(calculation_date, machine_type, width, thickness, speed, " +
                "productivity, water_flow, batch_id, batch_number, notes) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setTimestamp(1, new Timestamp(calculationDate != null ?
                    calculationDate.getTime() : System.currentTimeMillis()));
            pstmt.setString(2, machineType);
            pstmt.setDouble(3, width);
            pstmt.setDouble(4, thickness);
            pstmt.setDouble(5, speed);
            pstmt.setDouble(6, productivity);
            pstmt.setDouble(7, waterFlow);

            if (batchId > 0) pstmt.setInt(8, batchId);
            else pstmt.setNull(8, Types.INTEGER);

            pstmt.setString(9, batchNumber != null ? batchNumber : "");
            pstmt.setString(10, notes != null ? notes : "");

            int rows = pstmt.executeUpdate();
            System.out.println("Rows inserted in ccm_calculations: " + rows);

            if (rows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    int id = rs.getInt(1);
                    System.out.println("✓ Расчет МНЛЗ сохранен с ID: " + id);
                    return id;
                }
            }
            System.out.println("✗ Не удалось получить ID расчета МНЛЗ");
            return -1;

        } catch (SQLException e) {
            System.err.println("✗ КРИТИЧЕСКАЯ ОШИБКА SQL при сохранении МНЛЗ:");
            System.err.println("Сообщение: " + e.getMessage());
            System.err.println("SQL State: " + e.getSQLState());
            System.err.println("Error Code: " + e.getErrorCode());
            e.printStackTrace();
            return -1;
        }
    }

    // === Методы для расчетов раскисления ===

    public static int insertDeoxidationCalculation(Date calculationDate, double steelWeight,
                                                   double initialOxygen, double targetOxygen,
                                                   String deoxidizerType, double efficiency,
                                                   double deoxidizerAmount, double cost,
                                                   int batchId, String notes) {

        System.out.println("\n=== DEBUG insertDeoxidationCalculation ===");
        System.out.println("steelWeight: " + steelWeight + " т");
        System.out.println("initialOxygen: " + initialOxygen + "%");
        System.out.println("targetOxygen: " + targetOxygen + "%");
        System.out.println("deoxidizerType: " + deoxidizerType);
        System.out.println("efficiency: " + efficiency + "%");
        System.out.println("deoxidizerAmount: " + deoxidizerAmount + " кг");
        System.out.println("cost: " + cost + " руб");

        // Получаем номер плавки если batchId > 0
        String batchNumber = null;
        if (batchId > 0) {
            batchNumber = getBatchNumberById(batchId);
            System.out.println("Найден номер плавки: " + batchNumber);
        }

        String query = "INSERT INTO deoxidation_calculations " +
                "(calculation_date, steel_weight, initial_oxygen, target_oxygen, " +
                "deoxidizer_type, efficiency, deoxidizer_amount, cost, batch_id, batch_number, notes) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setTimestamp(1, new Timestamp(calculationDate != null ?
                    calculationDate.getTime() : System.currentTimeMillis()));
            pstmt.setDouble(2, steelWeight);
            pstmt.setDouble(3, initialOxygen);
            pstmt.setDouble(4, targetOxygen);
            pstmt.setString(5, deoxidizerType);
            pstmt.setDouble(6, efficiency);
            pstmt.setDouble(7, deoxidizerAmount);
            pstmt.setDouble(8, cost);

            if (batchId > 0) pstmt.setInt(9, batchId);
            else pstmt.setNull(9, Types.INTEGER);

            pstmt.setString(10, batchNumber != null ? batchNumber : "");
            pstmt.setString(11, notes != null ? notes : "");

            int rows = pstmt.executeUpdate();
            System.out.println("Rows inserted in deoxidation_calculations: " + rows);

            if (rows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    int id = rs.getInt(1);
                    System.out.println("✓ Расчет раскисления сохранен с ID: " + id);
                    return id;
                }
            }
            System.out.println("✗ Не удалось получить ID расчета раскисления");
            return -1;

        } catch (SQLException e) {
            System.err.println("✗ Ошибка SQL при сохранении раскисления: " + e.getMessage());
            e.printStackTrace();
            return -1;
        }
    }

    // === Вспомогательные методы ===

    private static String getBatchNumberById(int batchId) {
        if (batchId <= 0) return null;

        String query = "SELECT batch_number FROM steel_batches WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, batchId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getString("batch_number");
            }
            return null;

        } catch (SQLException e) {
            System.err.println("✗ Ошибка получения номера плавки: " + e.getMessage());
            return null;
        }
    }

    public static List<Object[]> getSteelBatchesData() {
        List<Object[]> result = new ArrayList<>();
        String query = "SELECT id, batch_number, date, weight, steel_grade, " +
                "temperature, carbon_content, manganese_content, " +
                "oxygen_content, notes, created_at " +
                "FROM steel_batches " +
                "ORDER BY date DESC, id DESC";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Object[] row = new Object[11];
                row[0] = rs.getInt("id");
                row[1] = rs.getString("batch_number");
                row[2] = rs.getString("date");
                row[3] = rs.getDouble("weight");
                row[4] = rs.getString("steel_grade");
                row[5] = rs.getDouble("temperature");
                if (rs.wasNull()) row[5] = null;
                row[6] = rs.getDouble("carbon_content");
                if (rs.wasNull()) row[6] = null;
                row[7] = rs.getDouble("manganese_content");
                if (rs.wasNull()) row[7] = null;
                row[8] = rs.getDouble("oxygen_content");
                if (rs.wasNull()) row[8] = null;
                row[9] = rs.getString("notes");
                row[10] = rs.getTimestamp("created_at");
                result.add(row);
            }

            System.out.println("✓ Загружено " + result.size() + " стальных плавок");

        } catch (SQLException e) {
            System.err.println("✗ Ошибка получения стальных плавок: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    public static List<Object[]> getDeoxidationCalculationsData() {
        List<Object[]> result = new ArrayList<>();
        String query = "SELECT dc.id, dc.calculation_date, dc.steel_weight, " +
                "dc.initial_oxygen, dc.target_oxygen, dc.deoxidizer_type, " +
                "dc.efficiency, dc.deoxidizer_amount, dc.cost, " +
                "dc.batch_id, sb.batch_number, dc.notes " +
                "FROM deoxidation_calculations dc " +
                "LEFT JOIN steel_batches sb ON dc.batch_id = sb.id " +
                "ORDER BY dc.calculation_date DESC";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Object[] row = new Object[12];
                row[0] = rs.getInt("id");
                row[1] = rs.getTimestamp("calculation_date");
                row[2] = rs.getDouble("steel_weight");
                row[3] = rs.getDouble("initial_oxygen");
                row[4] = rs.getDouble("target_oxygen");
                row[5] = rs.getString("deoxidizer_type");
                row[6] = rs.getDouble("efficiency");
                row[7] = rs.getDouble("deoxidizer_amount");
                row[8] = rs.getDouble("cost");
                if (rs.wasNull()) row[8] = null;
                row[9] = rs.getInt("batch_id");
                if (rs.wasNull()) row[9] = null;
                row[10] = rs.getString("batch_number");
                row[11] = rs.getString("notes");
                result.add(row);
            }

            System.out.println("✓ Загружено " + result.size() + " расчетов раскисления");

        } catch (SQLException e) {
            System.err.println("✗ Ошибка получения расчетов раскисления: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    public static List<Object[]> getCCMCalculationsData() {
        List<Object[]> result = new ArrayList<>();
        String query = "SELECT cc.id, cc.calculation_date, cc.machine_type, " +
                "cc.width, cc.thickness, cc.speed, " +
                "cc.productivity, cc.water_flow, " +
                "cc.batch_id, sb.batch_number, cc.notes " +
                "FROM ccm_calculations cc " +
                "LEFT JOIN steel_batches sb ON cc.batch_id = sb.id " +
                "ORDER BY cc.calculation_date DESC";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Object[] row = new Object[11];
                row[0] = rs.getInt("id");
                row[1] = rs.getTimestamp("calculation_date");
                row[2] = rs.getString("machine_type");
                row[3] = rs.getDouble("width");
                row[4] = rs.getDouble("thickness");
                row[5] = rs.getDouble("speed");
                row[6] = rs.getDouble("productivity");
                row[7] = rs.getDouble("water_flow");
                row[8] = rs.getInt("batch_id");
                if (rs.wasNull()) row[8] = null;
                row[9] = rs.getString("batch_number");
                row[10] = rs.getString("notes");
                result.add(row);
            }

            System.out.println("✓ Загружено " + result.size() + " расчетов МНЛЗ");

        } catch (SQLException e) {
            System.err.println("✗ Ошибка получения расчетов МНЛЗ: " + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    public static boolean testConnection() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("SELECT 1");
            System.out.println("✓ Тест соединения с БД успешен");
            return true;
        } catch (Exception e) {
            System.err.println("✗ Ошибка тестирования соединения: " + e.getMessage());
            return false;
        }
    }

    public static boolean tableExists(String tableName) {
        try (Connection conn = getConnection()) {
            DatabaseMetaData meta = conn.getMetaData();
            ResultSet tables = meta.getTables(null, null, tableName, new String[]{"TABLE"});
            boolean exists = tables.next();
            tables.close();
            return exists;
        } catch (SQLException e) {
            System.err.println("✗ Ошибка при проверке существования таблицы: " + e.getMessage());
            return false;
        }
    }

    public static void listAllTables() {
        try (Connection conn = getConnection()) {
            DatabaseMetaData meta = conn.getMetaData();
            ResultSet tables = meta.getTables(null, null, "%", new String[]{"TABLE"});
            System.out.println("=== ТАБЛИЦЫ В БАЗЕ ДАННЫХ ===");
            int count = 0;
            while (tables.next()) {
                String tableName = tables.getString("TABLE_NAME");
                System.out.println("Таблица: " + tableName);
                count++;

                // Покажем структуру каждой таблицы
                try (Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery("PRAGMA table_info(" + tableName + ")")) {
                    while (rs.next()) {
                        System.out.println("  - " + rs.getString("name") + " (" + rs.getString("type") + ")");
                    }
                }
                System.out.println();
            }
            System.out.println("Всего таблиц: " + count);
            System.out.println("===========================");
            tables.close();
        } catch (SQLException e) {
            System.err.println("✗ Ошибка при получении списка таблиц: " + e.getMessage());
        }
    }

    public static void recreateTables() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            System.out.println("=== ПЕРЕСОЗДАНИЕ ТАБЛИЦ ===");

            // Удаляем таблицы (в правильном порядке из-за foreign keys)
            stmt.execute("DROP TABLE IF EXISTS ccm_calculations");
            stmt.execute("DROP TABLE IF EXISTS deoxidation_calculations");
            stmt.execute("DROP TABLE IF EXISTS steel_batches");

            System.out.println("✓ Старые таблицы удалены");

            // Создаем заново
            createTablesIfNotExist();

            System.out.println("✓ Таблицы успешно пересозданы");
            System.out.println("==============================\n");

        } catch (SQLException e) {
            System.err.println("✗ Ошибка при пересоздании таблиц: " + e.getMessage());
        }
    }
}