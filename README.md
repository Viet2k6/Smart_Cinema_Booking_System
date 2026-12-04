# Smart Cinema Booking System

Hệ thống quản lý và đặt vé xem phim trực tuyến được xây dựng bằng **Spring Boot**, **Thymeleaf** và **MySQL**. Ứng dụng hỗ trợ đầy đủ luồng nghiệp vụ cho 3 nhóm người dùng: **Khách hàng (Customer)**, **Nhân viên (Staff)** và **Quản trị viên (Admin)**.

---

## Mục lục

- [Tính năng chính](#tính-năng-chính)
- [Công nghệ sử dụng](#công-nghệ-sử-dụng)
- [Cấu trúc thư mục](#cấu-trúc-thư-mục)
- [Thiết kế cơ sở dữ liệu](#thiết-kế-cơ-sở-dữ-liệu)
- [Hướng dẫn cài đặt và chạy dự án](#hướng-dẫn-cài-đặt-và-chạy-dự-án)
- [Dữ liệu khởi tạo mặc định](#dữ-liệu-khởi-tạo-mặc-định)
- [Danh sách các đường dẫn (Endpoints)](#danh-sách-các-đường-dẫn-endpoints)

---

## Tính năng chính

### 1. Khách hàng (`CUSTOMER`) & Khách vãng lai
- **Xem phim & lịch chiếu:** Xem danh sách phim nổi bật tại trang chủ (`/home`) và danh sách phim kèm các suất chiếu sắp tới (`/movies`), tự động hiển thị trạng thái hết vé.
- **Tài khoản cá nhân:** Đăng ký tài khoản, đăng nhập/đăng xuất, xem và cập nhật thông tin hồ sơ cá nhân (`/profile`).
- **Đặt vé & chọn ghế trực quan:**
  - Hiển thị sơ đồ phòng chiếu theo từng ghế (ghế trống, ghế đã đặt, ghế thường, ghế VIP).
  - Tự động tính giá vé: ghế `NORMAL` theo giá gốc (`base_price`), ghế `VIP` (hàng E, F) có giá bằng **1.5x giá gốc**.
  - Ràng buộc duy nhất theo cặp `(show_id, seat_id)` ở tầng cơ sở dữ liệu giúp tránh đặt trùng ghế.
- **Quản lý lịch sử & hủy vé:** Xem lịch sử các đơn đặt vé (`/user/history`) và cho phép hủy vé trước giờ chiếu ít nhất **24 tiếng** (tự động giải phóng ghế đã đặt).

### 2. Nhân viên (`STAFF`)
- **Tra cứu hóa đơn:** Tìm kiếm chi tiết đơn đặt vé theo mã đơn hàng (`bookingId`) tại bảng điều khiển nhân viên (`/staff/dashboard`).
- **Xác nhận thanh toán:** Chuyển trạng thái đơn đặt vé từ `PENDING` sang `CONFIRMED` sau khi khách hàng thanh toán tại quầy.

### 3. Quản trị viên (`ADMIN`)
- **Quản lý phim (CRUD):** Xem danh sách, thêm mới, chỉnh sửa và xóa phim (tiêu đề, thời lượng, mô tả, poster, trailer, ngày khởi chiếu, trạng thái và nhiều thể loại).
- **Xếp lịch chiếu:**
  - Tạo suất chiếu mới theo phim, phòng chiếu, thời gian bắt đầu và giá vé gốc.
  - Tự động tính giờ kết thúc (`start_at + thời lượng phim + 15 phút` dọn phòng).
  - Tự động kiểm tra nghiệp vụ: không xếp lịch trong quá khứ, không xếp trước ngày khởi chiếu của phim và chặn trùng khung giờ trên cùng một phòng chiếu.
- **Quản lý nhân sự:** Tạo tài khoản nhân viên (`STAFF`) trực tiếp từ trang quản trị (`/admin/staff/add`).
- **Báo cáo & Thống kê doanh thu:** Trực quan hóa dữ liệu bằng **Chart.js** (`/admin/statistics`):
  - Biểu đồ cột: Doanh thu theo tháng trong năm hiện tại.
  - Biểu đồ Doughnut: Top 5 phim có doanh thu cao nhất.

---

## Công nghệ sử dụng

| Thành phần | Công nghệ |
| :--- | :--- |
| **Ngôn ngữ** | Java 21 |
| **Backend Framework** | Spring Boot 4.0.6 (Web MVC, Data JPA, Validation, Security) |
| **Bảo mật & Phân quyền** | BCryptPasswordEncoder, HttpSession kết hợp `AuthInterceptor` |
| **Template Engine & UI** | Thymeleaf, Bootstrap 4.3.1, jQuery, Chart.js |
| **Cơ sở dữ liệu** | MySQL (`mysql-connector-j`) |
| **Công cụ Build** | Gradle (Gradle Wrapper) |
| **Tiện ích** | Lombok, Spring Boot DevTools |

---

## Cấu trúc thư mục

```text
Smart_Cinema_Booking_System/
├── database.sql                                   # Script khởi tạo schema và dữ liệu nền MySQL
├── build.gradle                                   # Cấu hình dependencies và Java 21
├── settings.gradle
├── gradlew / gradlew.bat                          # Gradle Wrapper
└── src/
    └── main/
        ├── java/com/example/smart_cinema_booking_system/
        │   ├── SmartCinemaBookingSystemApplication.java
        │   ├── config/                            # SecurityConfig, AuthInterceptor, WebMvcConfig, DataSeeder
        │   ├── controller/                        # Auth, Home, User, Movie, Booking, AdminShowTime, AdminStaff, Report
        │   ├── dto/                               # DTO cho form validation & thống kê doanh thu
        │   ├── model/                             # JPA Entities & Enums (User, Movie, Genre, Room, Seat, ShowTime, Booking, Ticket)
        │   ├── repository/                        # Spring Data JPA Repositories
        │   └── service/                           # Business logic (UserService, MovieService, ShowTimeService, BookingService)
        └── resources/
            ├── application.properties             # Cấu hình kết nối DB, Hibernate, Thymeleaf
            └── templates/                         # Giao diện Thymeleaf (.html) và fragments/layout.html
```

---

## Thiết kế cơ sở dữ liệu

Cơ sở dữ liệu `smart_cinema_system` gồm **9 bảng**:

- `users`: Lưu thông tin tài khoản người dùng với 3 vai trò `ADMIN`, `STAFF`, `CUSTOMER`.
- `genres`: Danh mục thể loại phim.
- `movies`: Thông tin phim (tiêu đề, thời lượng, mô tả, poster, trailer, ngày khởi chiếu, trạng thái).
- `movie_genres`: Bảng trung gian quan hệ nhiều-nhiều giữa `movies` và `genres`.
- `rooms`: Danh sách phòng chiếu và tổng số ghế (`total_seat`).
- `seats`: Danh sách ghế theo phòng chiếu, phân loại `NORMAL` và `VIP`.
- `show_times`: Lịch chiếu phim theo phòng, khung giờ (`start_at`, `ended_at`) và giá vé gốc (`base_price`).
- `bookings`: Đơn đặt vé của người dùng (`PENDING`, `CONFIRMED`, `CANCELLED`) và tổng tiền.
- `tickets`: Chi tiết từng vé thuộc đơn đặt vé, gắn ràng buộc `UNIQUE(show_id, seat_id)`.

---

## Hướng dẫn cài đặt và chạy dự án

### 1. Yêu cầu hệ thống
- **JDK 21** trở lên
- **MySQL Server 8.0** trở lên

### 2. Khởi tạo cơ sở dữ liệu
Import và chạy file `database.sql` trên MySQL Server (qua MySQL Workbench hoặc CLI):

```sql
SOURCE database.sql;
```

Script sẽ tự động tạo database `smart_cinema_system`, toàn bộ các bảng, 5 thể loại phim và 2 phòng chiếu (100 ghế/phòng).

### 3. Cấu hình kết nối MySQL
Mở file `src/main/resources/application.properties` và cập nhật thông tin tài khoản MySQL phù hợp với máy của bạn:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/smart_cinema_system
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

> **Lưu ý:** Dự án đang cấu hình `spring.jpa.hibernate.ddl-auto=none`, vì vậy bạn bắt buộc phải chạy `database.sql` trước khi khởi động ứng dụng.

### 4. Chạy ứng dụng
Sử dụng Gradle Wrapper từ thư mục gốc của dự án:

- **Windows (PowerShell / CMD):**
  ```powershell
  .\gradlew.bat bootRun
  ```
- **Linux / macOS:**
  ```bash
  ./gradlew bootRun
  ```

Sau khi khởi động thành công, mở trình duyệt và truy cập:
**`http://localhost:8080`**

---

## Dữ liệu khởi tạo mặc định

Khi khởi động ứng dụng lần đầu, `DataSeeder` sẽ tự động sinh dữ liệu mẫu nếu chưa tồn tại:

- **Tài khoản Admin mặc định:**
  - **Username:** `Viet2k6`
  - **Password:** `123456`
  - **Email:** `admin@smartcinema.com`
- **Ghế ngồi:** Tự động tạo đủ 100 ghế (`A1`–`J10`, 10 ghế mỗi hàng) cho mỗi phòng chiếu; các ghế hàng `E` và `F` được gán hạng `VIP`, các hàng còn lại là `NORMAL`.
- **Phim & Suất chiếu mẫu:** Tự động thêm 2 phim mẫu (*Avengers: Endgame*, *Avenger: Infinity War*) cùng 2 suất chiếu tương ứng.

---

## Danh sách các đường dẫn (Endpoints)

| Vai trò | Đường dẫn | Mô tả |
| :--- | :--- | :--- |
| **Công khai** | `/`, `/home`, `/movies` | Trang chủ và danh sách phim kèm lịch chiếu |
| **Công khai** | `/login`, `/register`, `/logout` | Đăng nhập, đăng ký, đăng xuất |
| **Người dùng đã đăng nhập** | `/profile` | Xem và cập nhật thông tin cá nhân |
| **Customer** | `/booking/seats?showId={id}` | Chọn ghế và đặt vé |
| **Customer** | `/user/history`, `/user/booking/cancel` | Xem lịch sử đặt vé và hủy vé |
| **Staff** | `/staff/dashboard` | Bảng điều khiển tra cứu hóa đơn |
| **Staff** | `/booking/staff/search`, `/booking/staff/confirm-payment` | Tra cứu đơn hàng & xác nhận thanh toán |
| **Admin** | `/admin/movies` (`/add`, `/edit/{id}`, `/delete/{id}`) | Quản lý danh sách phim |
| **Admin** | `/admin/showtimes`, `/admin/showtimes/add` | Xem và xếp lịch chiếu |
| **Admin** | `/admin/staff/add` | Tạo tài khoản nhân viên |
| **Admin** | `/admin/statistics` | Biểu đồ thống kê doanh thu |
