package vn.hoidanit.jobhunter.util;

import java.text.Normalizer;
import java.util.regex.Pattern;

public class StringUtils {
    // Hàm loại bỏ dấu Tiếng Việt
    public static String nonAccentVietnamese(String str) {
        if (str == null)
            return null;

        // Chuẩn hóa Unicode và loại bỏ dấu
        String temp = Normalizer.normalize(str, Normalizer.Form.NFD);
        Pattern pattern = Pattern.compile("\\p{InCombiningDiacriticalMarks}+"); // Loại bỏ các dấu kết hợp
        str = pattern.matcher(temp).replaceAll(""); // Loại bỏ dấu kết hợp

        // Chuyển Đ, đ thành D, d
        str = str.replaceAll("Đ", "D").replaceAll("đ", "d");
        return str;
    }

    // Hàm chuyển đổi chuỗi thành slug
    public static String convertSlug(String str) {
        if (str == null)
            return null;

        str = nonAccentVietnamese(str); // Bỏ dấu
        str = str.trim().toLowerCase(); // Loại bỏ khoảng trắng hai đầu và chuyển thành chữ thường

        // Chuyển các ký tự đặc biệt thành ký tự tương ứng
        String from = "ÁÄÂÀÃÅČÇĆĎÉĚËÈÊẼĔȆĞÍÌÎÏİŇÑÓÖÒÔÕØŘŔŠŞŤÚŮÜÙÛÝŸŽáäâàãåčçćďéěëèêẽĕȇğíìîïıňñóöòôõøðřŕšşťúůüùûýÿžþÞĐđßÆa·/_,:;";
        String to = "AAAAAACCCDEEEEEEEEGIIIIINNOOOOOORRSSTUUUUUYYZaaaaaacccdeeeeeeeegiiiiinnooooooorrsstuuuuuyyzbBDdBAa------";

        for (int i = 0; i < from.length(); i++) {
            str = str.replace(String.valueOf(from.charAt(i)), String.valueOf(to.charAt(i)));
        }

        // Loại bỏ ký tự không hợp lệ, thay thế khoảng trắng thành dấu gạch ngang và gộp
        // dấu gạch ngang
        str = str.replaceAll("[^a-z0-9 -]", "") // Loại bỏ các ký tự không hợp lệ
                .replaceAll("\\s+", "-") // Thay thế khoảng trắng bằng dấu gạch ngang
                .replaceAll("-+", "-"); // Gộp các dấu gạch ngang liên tiếp thành một

        return str;
    }
}
