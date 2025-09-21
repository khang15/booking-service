package vn.jitsu.bookingservice.infrastructure.util;

import jakarta.servlet.http.HttpServletRequest;

import java.time.LocalDate;

public class ServletHelper {

    public static String opt(HttpServletRequest req, String k, String def) {
        String v = req.getParameter(k);
        return v != null && !v.isBlank() ? v : def;
    }

    public static int parseInt(String s, int def) {
        try { return s == null ? def : Integer.parseInt(s); }
        catch (NumberFormatException e) { return def; }
    }

    public static LocalDate parseDate(String s) {
        return (s == null || s.isBlank()) ? null : LocalDate.parse(s); // yêu cầu định dạng ISO yyyy-MM-dd
    }

    public static Long parseLong(String s, Long def) {
        try { return s == null ? def : Long.parseLong(s); }
        catch (NumberFormatException e) { return def; }
    }
}
