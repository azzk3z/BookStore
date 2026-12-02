# Phân tích tái sử dụng VideoShop và SalesPoint

BookStore dùng đặc tả MVP đính kèm làm căn cứ chức năng. Tài liệu yêu cầu vắn tắt, Domain Model và Architecture riêng của BookStore chưa có trong workspace. Các tài liệu AsciiDoc và sơ đồ có sẵn mô tả VideoShop gốc, được dùng để đối chiếu cấu trúc ứng dụng và giữ làm tài liệu nguồn.

| Thành phần VideoShop/SalesPoint | Thành phần BookStore | Phương án tái sử dụng | Nội dung thay đổi |
| --- | --- | --- | --- |
| `VideoShop`, `@EnableSalespoint` | `BookStore` | Điều chỉnh | Đổi entry point và package. Giữ bootstrap SalesPoint, Spring Boot MVC, form login và logout. Bật CSRF và phân quyền hành động theo vai trò. |
| `Product`, `Disc` | `Book extends Product` | Mở rộng | Dùng ID, tiêu đề, giá, đơn vị và nhóm thể loại của `Product`. Bổ sung ISBN-13, tác giả, nhà xuất bản, năm xuất bản, mô tả và bìa. |
| `Catalog`, `VideoCatalog` | `BookCatalog extends Catalog<Book>` | Mở rộng | Giữ Spring Data repository, thêm truy vấn ISBN và tìm kiếm theo tên sách hoặc tác giả có lọc thể loại. |
| `CatalogController`, `CatalogDataInitializer` | Danh mục, trang chủ, dữ liệu sách | Điều chỉnh | Đọc sách và tồn kho cho trang liệt kê và chi tiết. Thay dữ liệu phim bằng 12 sách thuộc 6 thể loại. |
| `Catalog`, `UniqueInventory` | `AdminCatalogController`, `BookManagement`, `BookForm` | Phát triển mới trên API có sẵn | Quản trị viên thêm và sửa sách. Sách mới và bản ghi tồn bằng 0 được tạo trong cùng transaction. |
| `UserAccount`, `UserAccountManagement` | Đăng nhập và quản lý vai trò | Dùng trực tiếp | SalesPoint quản lý tài khoản, mã hóa mật khẩu và tra cứu vai trò `CUSTOMER`, `BOSS`. |
| `Customer`, `CustomerRepository`, `CustomerManagement` | Hồ sơ khách hàng | Giữ nghiệp vụ | Giữ quan hệ hồ sơ và tài khoản, địa chỉ, repository và service. Đổi package sang `bookstore.customer`. |
| `CustomerController`, `RegistrationForm`, `CustomerDataInitializer` | Đăng ký và tài khoản mẫu | Điều chỉnh | Thêm kiểm tra đầu vào, phản hồi tên đã dùng và chuyển đến trang đăng nhập sau đăng ký. |
| `Inventory`, `InventoryItem`, `UniqueInventory`, `UniqueInventoryItem` | Kho sách và xử lý tồn theo đơn | Dùng trực tiếp | Dùng các lớp kho của SalesPoint. Listener của framework thực hiện trừ tồn khi hoàn tất đơn. |
| `InventoryController`, `InventoryInitializer` | Trang và dữ liệu tồn kho | Điều chỉnh | Khởi tạo tồn sau khi gieo sách. Thêm thao tác cập nhật số lượng tồn theo sách. |
| JPA, `UniqueInventoryItem` | `StockManagement` | Phát triển mới | Dùng khóa ghi JPA trên dòng tồn kho cho đặt hàng và cập nhật tồn của quản trị viên. |
| `Cart`, `CartItem` | Giỏ hàng trong phiên | Dùng trực tiếp | Giữ lưu giỏ trong HTTP session và dùng SalesPoint thêm, điều chỉnh, xóa và tính tổng. |
| `OrderController` | Giỏ hàng, xác nhận, lịch sử và quản trị đơn | Mở rộng | Thêm kiểm tra số lượng, trang xác nhận và lịch sử theo tài khoản đang đăng nhập. |
| `Order`, `OrderLine`, `OrderManagement`, `Cash` | `BookOrder`, `CheckoutService` | Mở rộng | Dùng vòng đời và các dòng đơn của SalesPoint. `BookOrder` tính tổng theo VNĐ. Ghép khóa tồn, ghi đơn và hoàn tất đơn trong một transaction. |
| Các template Thymeleaf và CSS | Giao diện BookStore | Điều chỉnh | Giữ cơ chế layout, navigation và view theo controller. Việt hóa giao diện, thay ảnh phim và thêm màn hình còn thiếu. |
| JUnit, MockMvc, Spring Modulith và Selenide của VideoShop | Bộ kiểm thử BookStore | Điều chỉnh và mở rộng | Giữ kiểm thử mô-đun, tài khoản, phân quyền, danh mục và luồng trình duyệt. Thêm quản trị sách, giao dịch tồn kho và kiểm tra tranh chấp tồn. |

## Kiến trúc triển khai

```mermaid
flowchart TD
    U["Trình duyệt"] --> P["Thymeleaf và Spring MVC controllers"]
    P --> C["catalog"]
    P --> K["customer"]
    P --> I["inventory"]
    P --> O["order"]
    I --> C
    O --> C
    O --> I
    C --> S["SalesPoint và Spring Data JPA"]
    K --> S
    I --> S
    O --> S
    S --> D["H2"]
```

Khi khách xác nhận đơn, `CheckoutService` khóa các dòng tồn theo thứ tự ID sách rồi kiểm tra toàn bộ số lượng. `OrderManagement` ghi nhận thanh toán tiền mặt theo vòng đời SalesPoint và hoàn tất đơn. Listener `OrderCompleted` cập nhật tồn ngay trong transaction đó. Giỏ được xóa sau khi service trả về thành công.

Trong SalesPoint 11.0.0, tập phụ phí rỗng có tổng mặc định là `0 EUR`. `BookOrder` giữ các dòng đơn, trạng thái, sự kiện và cơ chế lưu kế thừa, đồng thời cộng tổng từ `0 VND` để cả màn hình đơn và listener kế toán xử lý đúng tiền tệ.
