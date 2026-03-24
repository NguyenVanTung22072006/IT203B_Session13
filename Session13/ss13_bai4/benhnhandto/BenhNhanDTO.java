package ss13_bai4.benhnhandto;
import ss13_bai4.dichvu.DichVu;
import java.util.ArrayList;
import java.util.List;

public class BenhNhanDTO {
    int maBenhNhan;
    public String ten;
    public List<DichVu> dsDichVu = new ArrayList<>();
    public BenhNhanDTO(int maBenhNhan, String ten) {
        this.maBenhNhan = maBenhNhan;
        this.ten = ten;
    }
}