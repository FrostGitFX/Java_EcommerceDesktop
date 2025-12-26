package id.ac.uin.ecommerce.util;

import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class FormatUtil {
    private static final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
    private static final DateTimeFormatter dateTimeFormat = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    public static String formatCurrency(double value) {
        return currencyFormat.format(value);
    }

    public static String formatDateTime(LocalDateTime dt) {
        if (dt == null)
            return "";
        return dt.format(dateTimeFormat);
    }

    public static String formatOnlyDate(LocalDateTime dt) {
        if (dt == null)
            return "";
        return dt.toLocalDate().toString();
    }
}
