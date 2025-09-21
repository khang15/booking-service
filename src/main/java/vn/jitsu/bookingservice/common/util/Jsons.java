package vn.jitsu.bookingservice.common.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public final class Jsons {
    private static final ObjectMapper MAPPER = JsonMapper.builder()
            .addModule(new JavaTimeModule())
            .addModule(new Jdk8Module())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS) // ISO-8601 thay vì epoch
            .build();


    private Jsons(){}

    public static <T> T read(byte[] body, Class<T> type) throws IOException {
        return MAPPER.readValue(body, type);
    }

    public static void send(HttpServletResponse resp, int status, Object body) throws IOException {
        try {
            // Serialize trước để tránh trả nửa chừng nếu lỗi
            byte[] bytes = MAPPER.writeValueAsBytes(body);

            resp.setStatus(status);
            resp.setCharacterEncoding(StandardCharsets.UTF_8.name());
            resp.setContentType("application/json; charset=UTF-8");
            resp.setContentLength(bytes.length);

            resp.getOutputStream().write(bytes);
        } catch (Exception e) {
            // Nếu serialize lỗi, trả về error JSON gọn gàng
            error(resp, 500, "serialization_error: " + e.getClass().getSimpleName());
        }
    }

    public static void error(HttpServletResponse resp, int status, String msg) throws IOException {
        byte[] bytes = MAPPER.writeValueAsBytes(Map.of("error", msg));
        resp.setStatus(status);
        resp.setCharacterEncoding(StandardCharsets.UTF_8.name());
        resp.setContentType("application/json; charset=UTF-8");
        resp.setContentLength(bytes.length);
        resp.getOutputStream().write(bytes);
    }
}