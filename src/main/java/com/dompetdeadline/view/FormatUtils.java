package com.dompetdeadline.view;

import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class FormatUtils {
    private static final NumberFormat RUPIAH = NumberFormat.getIntegerInstance(Locale.of("id", "ID"));
    public static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter FORMAT_TENGGAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    public static final DateTimeFormatter FORMAT_TENGGAT_TAMPIL = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");

    public static String formatRupiah(long nominal) {
        String prefix = nominal < 0 ? "-Rp " : "Rp ";
        return prefix + RUPIAH.format(Math.abs(nominal));
    }
}
