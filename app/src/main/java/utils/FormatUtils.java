package utils;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class FormatUtils {

    /**
     * Định dạng số tiền theo chuẩn Việt Nam (VND): x.xxx.xxx vnd
     * Sử dụng dấu chấm (.) làm dấu phân cách hàng nghìn, không hiển thị phần thập phân.
     * * @param amount Số tiền (dạng double, long, hoặc int) cần định dạng.
     * @return Chuỗi đã định dạng kèm đơn vị " vnd".
     */
    public static String formatVnd(double amount) {
        // Sử dụng DecimalFormatSymbols để thiết lập dấu phân cách tùy chỉnh.
        // Bắt đầu từ Locale.US để tránh các thiết lập mặc định của Locale khác.
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);

        // Đặt dấu phân cách hàng nghìn (grouping separator) là dấu chấm '.'
        symbols.setGroupingSeparator('.');

        // Mẫu định dạng: #,##0. Mặc dù chúng ta đã định nghĩa '.' là dấu phân cách nhóm,
        // mẫu này sẽ đảm bảo các chữ số được nhóm đúng cách (ví dụ: 12.345.678)
        DecimalFormat formatter = new DecimalFormat("#,##0", symbols);

        // Đảm bảo không hiển thị phần thập phân cho VND
        formatter.setMinimumFractionDigits(0);
        formatter.setMaximumFractionDigits(0);

        return formatter.format(amount) + " VND";
    }

    // Nếu bạn muốn hỗ trợ định dạng cho kiểu long hoặc int:
    public static String formatVnd(long amount) {
        return formatVnd((double) amount);
    }
}