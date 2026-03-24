package ss13_bai3;

import java.sql.*;

public class main3 {
    static final String URL = "jdbc:mysql://localhost:3306/hospital_db";
    static final String USER = "root";
    static final String PASS = "123456";
    public static void xuatVienVaThanhToan(int maBenhNhan, double tienVienPhi) {
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(URL, USER, PASS);
            conn.setAutoCommit(false);
            String sqlGetBalance = "SELECT balance FROM Patient_Wallet WHERE patient_id = ?";
            PreparedStatement psCheck = conn.prepareStatement(sqlGetBalance);
            psCheck.setInt(1, maBenhNhan);
            ResultSet rs = psCheck.executeQuery();
            if (!rs.next()) {
                throw new Exception("Không tìm thấy bệnh nhân");
            }
            double balance = rs.getDouble("balance");
            if (balance < tienVienPhi) {
                throw new Exception("Không đủ tiền để thanh toán");
            }
            String sqlDeduct = "UPDATE Patient_Wallet SET balance = balance - ? WHERE patient_id = ?";
            PreparedStatement ps1 = conn.prepareStatement(sqlDeduct);
            ps1.setDouble(1, tienVienPhi);
            ps1.setInt(2, maBenhNhan);
            int rows1 = ps1.executeUpdate();
            if (rows1 == 0) {
                throw new Exception("Trừ tiền thất bại");
            }
            String sqlUpdateBed = "UPDATE Beds SET status = 'EMPTY' WHERE patient_id = ?";
            PreparedStatement ps2 = conn.prepareStatement(sqlUpdateBed);
            ps2.setInt(1, maBenhNhan);
            int rows2 = ps2.executeUpdate();
            if (rows2 == 0) {
                throw new Exception("Không tìm thấy giường để giải phóng");
            }
            String sqlUpdatePatient = "UPDATE Patients SET status = 'DISCHARGED' WHERE id = ?";
            PreparedStatement ps3 = conn.prepareStatement(sqlUpdatePatient);
            ps3.setInt(1, maBenhNhan);
            int rows3 = ps3.executeUpdate();
            if (rows3 == 0) {
                throw new Exception("Cập nhật trạng thái bệnh nhân thất bại");
            }
            conn.commit();
            System.out.println("Xuất viện & thanh toán thành công");
        } catch (Exception e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }

            System.out.println("Lỗi: " + e.getMessage());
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
    public static void main(String[] args) {
        xuatVienVaThanhToan(1, 500);
    }
}