package ss13_bai5.ReceptionView;

import ss13_bai5.PatientController.PatientController;

import java.util.Scanner;

public class ReceptionView {

    public static void start() {
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== RIKKEI HOSPITAL =====");
            System.out.println("1. Xem giường trống");
            System.out.println("2. Tiếp nhận bệnh nhân");
            System.out.println("0. Thoát");
            System.out.print("Chọn: ");

            String choice = sc.nextLine();

            switch (choice) {
                case "1":
                    PatientController.showEmptyBeds();
                    break;

                case "2":
                    handleAdmit(sc);
                    break;

                case "0":
                    System.out.println("👋 Thoát chương trình");
                    return;

                default:
                    System.out.println("❌ Lựa chọn không hợp lệ!");
            }
        }
    }

    private static void handleAdmit(Scanner sc) {
        try {
            System.out.print("Tên bệnh nhân: ");
            String name = sc.nextLine();

            if (name.isEmpty()) {
                System.out.println("❌ Tên không được rỗng");
                return;
            }

            System.out.print("Tuổi: ");
            int age = Integer.parseInt(sc.nextLine());

            if (age <= 0) {
                System.out.println("❌ Tuổi không hợp lệ");
                return;
            }

            System.out.print("Mã giường: ");
            int bedId = Integer.parseInt(sc.nextLine());

            System.out.print("Tiền tạm ứng: ");
            double amount = Double.parseDouble(sc.nextLine());

            if (amount <= 0) {
                System.out.println("❌ Tiền phải > 0");
                return;
            }

            // 🔥 gọi transaction
            PatientController.admitPatient(name, age, bedId, amount);

        } catch (NumberFormatException e) {
            System.out.println("❌ Nhập sai định dạng số!");
        }
    }
}