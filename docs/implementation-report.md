# Báo cáo triển khai BookStore MVP

## Chức năng đã triển khai

- Đăng ký, đăng nhập, đăng xuất và phân quyền theo tài khoản SalesPoint. Biểu mẫu đăng ký kiểm tra đầu vào và báo tên đăng nhập đã được dùng.
- Danh mục công khai, tìm theo tên sách hoặc tác giả, lọc theo thể loại và xem chi tiết. Danh mục hiển thị giá VNĐ và số lượng còn lại.
- Giỏ hàng theo phiên của khách đã đăng nhập. Có thao tác thêm, cập nhật số cuốn, xóa và tính tổng.
- Trang xác nhận, kiểm tra tồn trước khi mua, lưu đơn và trừ tồn trong cùng transaction. Khách hàng xem được lịch sử của tài khoản đang đăng nhập.
- Quản trị viên xem, thêm và chỉnh sửa sách, cập nhật số cuốn tồn, xem đơn hàng và xem danh sách khách hàng.
- Dữ liệu để trình diễn gồm 12 đầu sách hư cấu thuộc 6 thể loại và 3 tài khoản mẫu. Từng sách có ISBN-13, tác giả, nhà xuất bản, năm xuất bản, mô tả, giá, bìa mẫu và tồn ban đầu.

## Tệp tạo mới

| Nhóm | Tệp |
| --- | --- |
| Danh mục và quản trị | `BookGenre.java`, `BookForm.java`, `BookManagement.java`, `AdminCatalogController.java` trong `src/main/java/bookstore/catalog/` |
| Kho và đơn hàng | `inventory/StockManagement.java`, `order/CheckoutService.java`, `order/BookOrder.java`, `order/OrderAdministrationController.java` trong `src/main/java/bookstore/` |
| Giao diện | `checkout.html`, `history.html`, `error.html`, `admin/navigation.html`, `admin/books.html`, `admin/book-form.html` trong thư mục template |
| Hình ảnh | `bookstore-hero.png` và 6 bìa JPG trong `src/main/resources/static/resources/img/` |
| Kiểm thử | `catalog/AdminCatalogIntegrationTests.java`, `order/CheckoutIntegrationTests.java` trong `src/test/java/bookstore/` |
| Bàn giao | `README.md`, `docs/reuse-analysis.md`, `docs/implementation-report.md` |

## Tệp chỉnh sửa hoặc đổi tên

| Nhóm | Tệp và nội dung |
| --- | --- |
| Ứng dụng và cấu hình | `VideoShop.java` thành `BookStore.java`. Cập nhật `pom.xml`, `application.properties`, `banner.txt` và `messages.properties`. |
| Danh mục | `Disc.java` thành `Book.java`, `VideoCatalog.java` thành `BookCatalog.java`. Điều chỉnh `CatalogController.java`, `CatalogDataInitializer.java` và khai báo package. |
| Khách hàng | Điều chỉnh `CustomerController.java`, `RegistrationForm.java`, `CustomerDataInitializer.java`. Đổi package cho `Customer.java`, `CustomerManagement.java` và `CustomerRepository.java`. |
| Kho và đơn hàng | Điều chỉnh `InventoryController.java`, `InventoryInitializer.java`, `OrderController.java`. |
| Giao diện có sẵn | Sửa `layout.html`, `navigation.html`, `index.html`, `catalog.html`, `detail.html`, `login.html`, `register.html`, `cart.html`, `orders.html`, `stock.html`, `customers.html`, và `style.css`. |
| Kiểm thử có sẵn | Chuyển 16 tệp Java kiểm thử từ `videoshop` sang `bookstore`. Cập nhật `BookStoreModularityTests`, `BookCatalogIntegrationTests`, hai bộ `CatalogController*IntegrationTests`, `CatalogModuleTests`, `CatalogAcceptanceTests`, `LoginAcceptanceTests`, `WebSecurityIntegrationTests`, lớp cơ sở và cấu hình trình duyệt. Cập nhật các page object `LoginPage`, `RegisterPage`, `Request` và hai tệp cấu hình kiểm thử. |

Loại bỏ `Comment.java` cùng giao diện bình luận của VideoShop, ảnh phim trong thư mục tài nguyên tĩnh và bộ thông điệp tiếng Đức. Lịch sử Git, giấy phép và bộ tài liệu VideoShop gốc được giữ trong repository. Nhánh làm việc là `feature/bookstore-mvp`.

## Thành phần dùng lại và mở rộng

- Dùng trực tiếp API SalesPoint cho tài khoản, giỏ, dòng giỏ, tồn kho, dòng đơn và quản lý vòng đời đơn. Giữ mô hình hồ sơ khách hàng của VideoShop.
- Mở rộng `Product` thành `Book` và `Catalog` thành `BookCatalog`. `BookOrder` kế thừa `Order` và dùng VNĐ cho tổng số tiền.
- Bổ sung transaction cho xác nhận đơn và khóa ghi dòng tồn. Trình xử lý sự kiện SalesPoint vẫn thực hiện cập nhật số cuốn bán.
- Giữ render phía máy chủ với Thymeleaf và cấu trúc bốn mô-đun của VideoShop. [Bảng phân tích tái sử dụng](reuse-analysis.md).

## Chẩn đoán lỗi Maven ban đầu

Trên bản VideoShop gốc ở commit `3924b1d`, `.\mvnw.cmd -o clean test-compile` chạy thành công với Maven Wrapper 3.10.0 và JDK 25. Lệnh xóa `target` rồi biên dịch lại 16 tệp Java chính và 20 tệp Java kiểm thử. Không tái hiện được 19 lỗi thiếu lớp được báo từ lần chạy trước. Không có log đầy đủ của lần chạy đó để kết luận nguyên nhân.

Trong phiên kiểm tra có một lỗi riêng do tiến trình sandbox dùng Maven home của tài khoản sandbox và chặn bước khởi động PowerShell của Wrapper. Chạy Wrapper với quyền truy cập bộ nhớ đệm Maven của tài khoản làm việc đã khắc phục lỗi môi trường này. Không thay đổi cấu hình biên dịch hay bỏ qua kiểm thử để xử lý lỗi được báo.

## Kết quả build và kiểm thử

Môi trường xác minh dùng Windows 11, JDK 25.0.5.0.2, Maven Wrapper 3.10.0, Spring Boot 4.1.1 và SalesPoint 11.0.0. Lần chạy cuối dùng bộ nhớ đệm Maven và Microsoft Edge 156.0.4314.58 ở chế độ headless với WebDriver cùng phiên bản.

| Lệnh | Kết quả |
| --- | --- |
| `.\mvnw.cmd clean package` | `BUILD SUCCESS`. 33 kiểm thử đạt. Tạo [bookstore-6.0.0-SNAPSHOT.jar](../target/bookstore-6.0.0-SNAPSHOT.jar) theo cấu hình thin JAR của POM cha. |
| `.\mvnw.cmd test` | `BUILD SUCCESS`. 33 kiểm thử đạt, gồm 10 kiểm thử trình duyệt. Không có ca lỗi hoặc bị bỏ qua. |
| `.\mvnw.cmd spring-boot:run` | Khởi động tại cổng 8080. Trang chủ, danh mục, chi tiết, đăng nhập, đăng ký, CSS và ảnh trang chủ trả HTTP 200. Một kết quả tìm kiếm đúng tác giả và thể loại được trả về. Đường dẫn sách không tồn tại trả 404 với giao diện tiếng Việt. Khách truy cập trang quản trị được chuyển đến đăng nhập. |

Các kiểm thử xác nhận đăng ký và đăng nhập, báo lỗi tài khoản trùng, phân quyền và CSRF, tìm sách theo tên hoặc tác giả, hiển thị tồn của 12 đầu sách, cập nhật và xóa giỏ, tổng tiền VNĐ, tạo và sửa sách, đặt đơn, hiển thị lịch sử đúng tài khoản và trừ tồn. Khi hai khách cùng mua cuốn cuối, kiểm thử xác nhận chỉ một đơn được tạo. Khi tồn thay đổi trước lúc xác nhận, kiểm thử xác nhận giỏ còn nguyên và đơn chưa được lưu.

Đã xem trang chủ ở khung 1440 × 900 và danh mục ở khung 390 × 844 trên Edge. Ảnh kiểm tra cục bộ nằm trong `target/qa/`. Kiểm tra HTTP xác nhận cả 12 thẻ sách hiển thị 10 cuốn ở lần chạy với dữ liệu khởi tạo.

## Giới hạn của MVP

- Thanh toán tiền mặt được ghi nhận bằng vòng đời SalesPoint. Phạm vi MVP không có cổng thanh toán trực tuyến, hoàn đơn hoặc theo dõi vận chuyển.
- Danh mục quản trị hỗ trợ thêm và chỉnh sửa sách. Bìa chọn từ các ảnh mẫu cục bộ. Tìm kiếm phân biệt dấu tiếng Việt và không phân biệt chữ hoa, chữ thường.
- Mặc định H2 chạy trong bộ nhớ. Cấu hình lưu tệp của BookStore dùng cơ sở dữ liệu riêng. Không có chuyển đổi dữ liệu phim từ cơ sở dữ liệu VideoShop.
- Bản đặc tả đính kèm là căn cứ triển khai. Ba tài liệu riêng về yêu cầu vắn tắt, Domain Model và Architecture của BookStore chưa có trong workspace.

## Ảnh trang chủ

Ảnh được tạo bằng công cụ ImageGen tích hợp và lưu tại [bookstore-hero.png](../src/main/resources/static/resources/img/bookstore-hero.png).

> Photorealistic natural editorial photograph for the right half of a modern Vietnamese independent bookstore homepage, landscape 4:3 crop. A small curated stack of clothbound books on a dark walnut table, one older ochre hardcover lying open across the stack, viewed from slightly above at a three-quarter angle. A dark pine-green wall and a sliver of softly blurred bookshelf behind, warm amber window light from the right illuminating page edges and linen textures, deep olive shadows, subtle film grain. Books fill the central frame with breathing room at the edges. Restrained, sophisticated independent-bookshop photography. No people, no logos, no readable typography, no watermark.

## Màn hình cần chụp để nộp báo cáo

1. Trang chủ ở kích thước máy tính và điện thoại.
2. Danh mục đủ sách và một kết quả tìm theo tác giả kết hợp lọc thể loại.
3. Chi tiết sách có ISBN, mô tả, giá VNĐ và số cuốn còn lại.
4. Trang đăng ký và trang đăng nhập.
5. Giỏ hàng sau khi cập nhật số lượng, thể hiện tổng tiền.
6. Trang xác nhận đặt hàng và lịch sử sau khi hoàn tất.
7. Quản lý sách và biểu mẫu thêm hoặc sửa.
8. Trang tồn kho trước và sau khi đặt đơn, và trang danh sách đơn hàng của quản trị viên.
