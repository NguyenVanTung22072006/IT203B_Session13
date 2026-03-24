package ss13_bai5.PatientController;

import ss13_bai5.DatabaseHelper.DatabaseHelper;

import java.sql.*;

public class PatientController {

    // 🔹 Xem giường trống
    public static void showEmptyBeds() {
        String sql = "SELECT id FROM Beds WHERE status = 'EMPTY'";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("=== Danh sách giường trống ===");

            boolean found = false;
            while (rs.next()) {
                System.out.println("Giường ID: " + rs.getInt("id"));
                found = true;
            }

            if (!found) {
                System.out.println("❌ Không có giường trống!");
            }

        } catch (Exception e) {
            System.out.println("❌ Lỗi DB: " + e.getMessage());
        }
    }

    // 🔥 CORE FEATURE: Transaction
    public static void admitPatient(String name, int age, int bedId, double amount) {
        Connection conn = null;

        try {
            conn = DatabaseHelper.getConnection();
            conn.setAutoCommit(false); // 🔥 bắt đầu transaction

            // ===== 1. CHECK BED =====
            String checkBed = "SELECT status FROM Beds WHERE id = ?";
            PreparedStatement psCheck = conn.prepareStatement(checkBed);
            psCheck.setInt(1, bedId);
            ResultSet rs = psCheck.executeQuery();

            if (!rs.next()) {
                throw new Exception("Giường không tồn tại!");
            }

            if (!rs.getString("status").equals("EMPTY")) {
                throw new Exception("Giường đã có người!");
            }

            // ===== 2. INSERT PATIENT =====
            String insertPatient = "INSERT INTO Patients(name, age) VALUES(?, ?)";
            PreparedStatement ps1 = conn.prepareStatement(insertPatient, Statement.RETURN_GENERATED_KEYS);
            ps1.setString(1, name);
            ps1.setInt(2, age);

            if (ps1.executeUpdate() == 0) {
                throw new Exception("Không tạo được bệnh nhân!");
            }

            ResultSet keys = ps1.getGeneratedKeys();
            keys.next();
            int patientId = keys.getInt(1);

            // ===== 3. UPDATE BED =====
            String updateBed = "UPDATE Beds SET status = 'OCCUPIED' WHERE id = ?";
            PreparedStatement ps2 = conn.prepareStatement(updateBed);
            ps2.setInt(1, bedId);

            if (ps2.executeUpdate() == 0) {
                throw new Exception("Update giường thất bại!");
            }

            // ===== 4. INSERT PAYMENT =====
            String insertPayment = "INSERT INTO Payments(patient_id, amount) VALUES(?, ?)";
            PreparedStatement ps3 = conn.prepareStatement(insertPayment);
            ps3.setInt(1, patientId);
            ps3.setDouble(2, amount);

            if (ps3.executeUpdate() == 0) {
                throw new Exception("Ghi nhận thanh toán thất bại!");
            }

            // ✅ SUCCESS
            conn.commit();
            System.out.println("✅ Tiếp nhận bệnh nhân thành công!");

        } catch (Exception e) {

            // ❌ rollback toàn bộ nếu lỗi
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }

            System.out.println("❌ Lỗi: " + e.getMessage());

        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}