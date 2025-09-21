# Booking Service

## 📌 Tech Stack
- **Java 21**
- **Tomcat** (embedded)
- **MySQL 8**
- **Redis**

## 🚀 Run Locally

### 1. Yêu cầu môi trường
- Docker & Docker Compose đã cài đặt sẵn trên máy
- Maven (nếu muốn build thủ công)

### 2. Build & Run bằng Docker Compose
Tại thư mục root của project:

```bash
docker compose up -d --build
```

Lệnh này sẽ:

- Build image cho service Java (chạy Tomcat embedded)

- Khởi chạy container MySQL 8 và Redis

- Khởi chạy app container, kết nối với MySQL và Redis

### 3. Truy cập dịch vụ
- Ứng dụng: http://localhost:8081

- MySQL: localhost:3306

- Redis: localhost:6379
- 
(Tài khoản MySQL, mật khẩu… xem trong file docker-compose.yml)


## 🛠 Development Notes

- Ứng dụng viết bằng Java 21, chạy trên Tomcat embedded.

- MySQL 8 lưu trữ dữ liệu: ticket, booking session, assignment.

- Redis triển khai distributed lock để tránh race condition khi book/unbook ticket.

- Có scheduler job chạy định kỳ 2 giờ một lần để expire session và ticket đã hết hạn.