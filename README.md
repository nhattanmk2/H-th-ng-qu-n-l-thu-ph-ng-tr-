# Hệ thống Quản lý Thuê Phòng Trọ

Ứng dụng web quản lý thuê phòng trọ xây dựng bằng **JSP, Servlet (Jakarta EE 10), JSTL 3.0, JDBC, MySQL Server 8.0 và Bootstrap 5**.

## Các chức năng chính

1. **Hiển thị danh sách phòng trọ** từ MySQL kèm bảng phụ hình thức thanh toán (`Theo tháng`, `Theo quý`, `Theo năm`) và mã phòng trọ tự động tăng (`PT-001`, `PT-002`, ...).
2. **Tìm kiếm tương đối** theo Mã phòng trọ, Tên người thuê trọ hoặc Số điện thoại.
3. **Tạo mới thông tin thuê trọ** ngay trên màn hình danh sách (Bootstrap Modal) với kiểm tra ràng buộc 2 lớp (Client-side & Server-side):
   - Mã phòng trọ tự động tăng (không cần nhập).
   - Tên người thuê trọ: 5–50 ký tự, không chứa số và ký tự đặc biệt.
   - Số điện thoại: đúng 10 ký tự số.
   - Ngày bắt đầu thuê: định dạng `dd-mm-yyyy`, không cho phép ngày quá khứ.
   - Hình thức thanh toán: chọn 1 trong 3 lựa chọn từ bảng phụ.
   - Ghi chú: tối đa 200 ký tự (không bắt buộc).
4. **Xóa một hoặc nhiều hàng cùng lúc** với popup xác nhận Bootstrap Modal (không dùng `window.confirm()`).

## Hướng dẫn cài đặt & chạy

### 1. Tạo cơ sở dữ liệu MySQL Server 8.0
Chạy script [sql/init_database.sql](sql/init_database.sql) trong MySQL Workbench hoặc MySQL CLI:

```powershell
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p < sql\init_database.sql
```

### 2. Cấu hình kết nối MySQL
Chỉnh thông tin tài khoản MySQL trong `src/main/resources/db.properties` (hoặc đặt biến môi trường `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`):

```properties
db.url=jdbc:mysql://localhost:3306/boarding_house_db?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Ho_Chi_Minh&allowPublicKeyRetrieval=true&useSSL=false
db.username=root
db.password=
```

### 3. Build, chạy Unit Test và khởi động ứng dụng

```powershell
# Chạy unit test & đóng gói file WAR (target/boarding-house-management.war)
mvn clean package

# Khởi động trực tiếp bằng Jetty 12 (EE10) tại http://localhost:8080/rooms
mvn jetty:run
```

> Ngoài ra, có thể deploy trực tiếp file `target/boarding-house-management.war` lên **Apache Tomcat 10.1+** hoặc chạy trong **IntelliJ IDEA**.
