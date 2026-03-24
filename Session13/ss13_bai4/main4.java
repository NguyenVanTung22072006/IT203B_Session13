package ss13_bai4;

import ss13_bai4.benhnhandto.BenhNhanDTO;
import ss13_bai4.dichvu.DichVu;
import java.sql.*;
import java.util.*;

public class main4 {
    static final String URL = "jdbc:mysql://localhost:3306/hospital_db";
    static final String USER = "root";
    static final String PASS = "123456";
    public static List<BenhNhanDTO> getDashboard() {
        List<BenhNhanDTO> result = new ArrayList<>();
        Map<Integer, BenhNhanDTO> map = new LinkedHashMap<>();
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {
            String sql = """
                SELECT b.maBenhNhan, b.ten, d.tenDichVu
                FROM BenhNhan b
                LEFT JOIN DichVuSuDung d 
                ON b.maBenhNhan = d.maBenhNhan
            """;
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("maBenhNhan");
                String ten = rs.getString("ten");
                String tenDV = rs.getString("tenDichVu");
                if (!map.containsKey(id)) {
                    map.put(id, new BenhNhanDTO(id, ten));
                }
                if (tenDV != null) {
                    map.get(id).dsDichVu.add(new DichVu(tenDV));
                }
            }
            result.addAll(map.values());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }
    public static void main(String[] args) {
        List<BenhNhanDTO> list = getDashboard();
        for (BenhNhanDTO bn : list) {
            System.out.println("Bệnh nhân: " + bn.ten);
            for (DichVu dv : bn.dsDichVu) {
                System.out.println("   - " + dv.tenDichVu);
            }
        }
    }
}