package helper;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

public class FormatHelper {
    private static final DecimalFormat df = new DecimalFormat("#,### VNĐ");
    private static final SimpleDateFormat sdfDate = new SimpleDateFormat("yyyy-MM-dd");
    private static final SimpleDateFormat sdfDateTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    public static String formatCurrency(double amount) {
        return df.format(amount);
    }

    public static String formatDate(Date date) {
        return sdfDate.format(date);
    }

    public static String formatDateTime(Date date) {
        return sdfDateTime.format(date);
    }

    public static String getCurrentDateTime() {
        return sdfDateTime.format(new Date());
    }

    public static String getCurrentDate() {
        return sdfDate.format(new Date());
    }
}
