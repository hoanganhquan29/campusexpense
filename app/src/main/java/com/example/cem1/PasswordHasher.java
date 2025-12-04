package com.example.cem1; // Thay bằng package của bạn

import org.mindrot.jbcrypt.BCrypt;

public class PasswordHasher {

    // Work Factor: Xác định số lần băm lặp lại. Càng cao càng an toàn nhưng càng chậm.
    // 10-12 là mức khuyến nghị cho hầu hết các ứng dụng.
    private static final int WORKLOAD = 12;

    /**
     * Băm (Hash) mật khẩu.
     * @param password_plaintext Mật khẩu người dùng nhập vào (plain text).
     * @return Chuỗi băm mật khẩu an toàn (bao gồm cả salt).
     */
    public static String hashPassword(String password_plaintext) {
        // 1. Tạo một salt ngẫu nhiên
        String salt = BCrypt.gensalt(WORKLOAD);

        // 2. Băm mật khẩu với salt vừa tạo
        return BCrypt.hashpw(password_plaintext, salt);
    }

    /**
     * Kiểm tra mật khẩu.
     * @param password_plaintext Mật khẩu người dùng nhập vào.
     * @param stored_hash Mật khẩu băm đã lưu trong database.
     * @return true nếu mật khẩu khớp, ngược lại false.
     */
    public static boolean checkPassword(String password_plaintext, String stored_hash) {
        // BCrypt.checkpw tự động trích xuất salt từ stored_hash và
        // băm password_plaintext với salt đó để so sánh.
        return BCrypt.checkpw(password_plaintext, stored_hash);
    }
}