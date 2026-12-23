# QuizWebapp

Ứng dụng web thi trắc nghiệm sử dụng Spring Boot, Thymeleaf và SQL Server. Dự án quản lý ngân hàng câu hỏi, lịch thi, làm bài, chấm điểm và tra cứu kết quả thi.

## Công nghệ

- Java 21
- Spring Boot 4
- Spring MVC
- Spring Data JPA
- Thymeleaf
- SQL Server
- Maven

## Chức năng chính

| Vai trò | Làm được gì |
| --- | --- |
| Phòng giáo vụ (PGV) | Quản lý môn học, lớp, sinh viên, giảng viên, tài khoản; sao lưu và phục hồi database |
| Giảng viên | Quản lý câu hỏi của mình, đăng ký lịch thi, thi thử, xem và xuất bảng điểm Excel |
| Sinh viên | Làm bài có đếm giờ, tự lưu từng câu, tự nộp khi hết giờ, xem lại kết quả |

Chấm điểm, chọn câu hỏi, ràng buộc và ghi vết nằm trong stored procedure, function, view và trigger của SQL Server.

## Database

Thư mục `database/` chỉ cần 2 file để dựng lại cơ sở dữ liệu:

- `01_db_final_tao_database.sql`: tạo database, bảng, dữ liệu mẫu, khóa, ràng buộc và index.
- `02_db_final_views_sp_triggers.sql`: tạo view, function, stored procedure, trigger, phân quyền và các thành phần database bổ sung.

Chạy trong SQL Server Management Studio theo thứ tự:

```sql
:r .\database\01_db_final_tao_database.sql
:r .\database\02_db_final_views_sp_triggers.sql
```

Nếu không dùng SQLCMD Mode, có thể mở từng file và Execute theo đúng thứ tự trên.

Lưu ý:

- File 01 sẽ dừng nếu database `THI_TRAC_NGHIEM` đã tồn tại.
- Nếu muốn dựng lại từ đầu, cần tự backup dữ liệu cần giữ rồi xóa database cũ trước.
- File 02 phải chạy sau file 01 vì cần các bảng đã được tạo trước.
- Một số phần như SQL Server Agent Job hoặc restore procedure có thể yêu cầu quyền SQL Server cao hơn tùy môi trường.

## Cấu hình môi trường

Ứng dụng đọc thông tin kết nối database từ biến môi trường. Không commit tài khoản hoặc mật khẩu SQL Server thật lên repository.

File cấu hình:

```text
src/main/resources/application.yml
```

Các biến môi trường cần thiết:

```powershell
$env:DB_URL="jdbc:sqlserver://localhost:1433;databaseName=THI_TRAC_NGHIEM;encrypt=true;trustServerCertificate=true"
$env:DB_USERNAME="<sql_username>"
$env:DB_PASSWORD="<sql_password>"
```

## Chạy ứng dụng

Cần JDK 21. Không cần cài Maven vì repo có sẵn Maven Wrapper.

```powershell
.\mvnw.cmd spring-boot:run
```

Mở `http://localhost:8080` và đăng nhập bằng dữ liệu mẫu trong file 01 (bảng `TaiKhoan` và `SinhVien`).

## Kiểm tra

```powershell
.\mvnw.cmd test
```

Test dùng kết nối giả nên không cần SQL Server. Phần stored procedure và trigger phải thử trên SQL Server thật.

## Giới hạn

Đây là đồ án học tập về cơ sở dữ liệu, chưa sẵn sàng dùng cho kỳ thi thật:

- Mật khẩu giảng viên lưu dạng rõ và sinh viên dùng chung một mật khẩu mặc định, theo thiết kế database của đồ án. Cần băm mật khẩu và cấp mật khẩu riêng trước khi triển khai.
- Chưa có token chống CSRF cho các biểu mẫu.
- File 02 tạo thủ tục trong `master` và có thể tạo SQL login. Chỉ chạy trên SQL Server dùng để thử nghiệm.
- Không dùng tài khoản quản trị SQL Server cho ứng dụng và không đưa mật khẩu hay file backup lên GitHub.
