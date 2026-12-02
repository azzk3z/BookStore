# BookStore MVP

Ứng dụng bán sách bằng tiếng Việt, phát triển từ dự án mẫu VideoShop của Bộ môn Công nghệ Phần mềm, TU Dresden. BookStore giữ kiến trúc nguyên khối và bốn mô-đun `catalog`, `customer`, `inventory`, `order`. [Mã nguồn VideoShop](https://github.com/st-tu-dresden/videoshop), [giấy phép Apache 2.0](LICENSE).

## Chức năng

- Khách truy cập có thể xem danh mục, lọc theo thể loại, tìm kiếm theo tên sách hoặc tác giả, và xem chi tiết sách, giá VNĐ và tồn kho.
- Khách hàng có thể đăng ký, đăng nhập, đăng xuất, thêm sách vào giỏ, cập nhật số lượng, xóa sách, xác nhận đơn và xem đơn của mình.
- Quản trị viên có thể xem, thêm và sửa thông tin sách, cập nhật tồn kho, xem danh sách đơn hàng và danh sách khách hàng.
- Dữ liệu mẫu gồm 12 sách hư cấu, 6 thể loại và 10 cuốn tồn mỗi đầu sách. Bìa mẫu nằm trong dự án.

## Công nghệ

Java 25, Maven Wrapper, Spring Boot, Spring Security, Spring Data JPA, Thymeleaf, SalesPoint 11.0.0 và H2. Kiểm thử dùng JUnit, MockMvc, Spring Modulith và Selenide.

## Chạy trên Windows

Cài JDK 25, cấu hình `JAVA_HOME` và chạy từ thư mục gốc repository. Maven Wrapper sẽ tải Maven và các phụ thuộc khi bộ nhớ đệm chưa có sẵn.

```powershell
java -version
.\mvnw.cmd -v
.\mvnw.cmd spring-boot:run
```

Mở [localhost:8080](http://localhost:8080) để sử dụng. Mặc định H2 chạy trong bộ nhớ, nên một lần khởi động mới sẽ khôi phục dữ liệu mẫu. Để giữ dữ liệu giữa các lần chạy, bỏ dấu chú thích ở hai dòng `spring.datasource.url` và `spring.jpa.hibernate.ddl-auto` trong [application.properties](src/main/resources/application.properties). Cấu hình đó dùng tệp `db/bookstore` riêng.

## Tài khoản kiểm thử

| Tên đăng nhập | Mật khẩu | Quyền |
| --- | --- | --- |
| `hans` | `123` | Khách hàng |
| `mai` | `123` | Khách hàng |
| `boss` | `123` | Quản trị viên |

Các tài khoản này phục vụ trình diễn cục bộ. Đặt `bookstore.demo-accounts.enabled=false` trước lần khởi tạo cơ sở dữ liệu nếu cần tắt tạo tài khoản mẫu.

## Kiểm thử và đóng gói

```powershell
.\mvnw.cmd clean package
.\mvnw.cmd test
```

Cả hai lệnh chạy bộ kiểm thử đầy đủ, gồm các kịch bản Selenide chạy Chrome ở chế độ headless theo mặc định. Selenium Manager có thể cần mạng để tìm và tải WebDriver. Có thể chọn Microsoft Edge bằng `-Dselenide.browser=edge` và truyền đường dẫn WebDriver tương thích khi đã cài thủ công. [Microsoft Edge WebDriver](https://developer.microsoft.com/en-us/microsoft-edge/tools/webdriver).

```powershell
.\mvnw.cmd "-Dselenide.browser=edge" "-Dwebdriver.edge.driver=C:\Tools\msedgedriver.exe" test
```

Xem [phân tích tái sử dụng](docs/reuse-analysis.md) và [báo cáo triển khai](docs/implementation-report.md) để biết thiết kế, kết quả kiểm thử và danh sách màn hình cho báo cáo môn học.
