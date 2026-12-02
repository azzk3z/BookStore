/*
 * Copyright 2013-2026 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package bookstore.catalog;

import static bookstore.catalog.BookGenre.*;

import java.util.List;

import org.salespointframework.core.DataInitializer;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(20)
class CatalogDataInitializer implements DataInitializer {

	private final BookCatalog catalog;

	CatalogDataInitializer(BookCatalog catalog) {
		this.catalog = catalog;
	}

	@Override
	public void initialize() {
		if (catalog.count() > 0) {
			return;
		}

		catalog.saveAll(List.of(
				book("Ánh đèn trên phố nhỏ", "9780000000019", "Trần Gia An", 2021, VAN_HOC, 128000,
						"Một người trở về con phố cũ và tìm lại những lời hứa bị bỏ quên giữa nhịp sống thành thị."),
				book("Bầu trời những ngày mưa", "9780000000026", "Lê Thanh Vy", 2022, VAN_HOC, 115000,
						"Những truyện ngắn về tình thân và ký ức, kể từ nhiều căn nhà trong cùng một khu phố."),
				book("Chọn việc quan trọng", "9780000000033", "Nguyễn Minh Hà", 2023, KY_NANG, 139000,
						"Các bài tập sắp xếp ưu tiên và giữ thời gian cho những công việc thực sự cần hoàn thành."),
				book("Dành một giờ cho mình", "9780000000040", "Phạm Hoàng Anh", 2024, KY_NANG, 99000,
						"Gợi ý xây dựng thói quen nghỉ ngơi, đọc sách và ghi chép trong một lịch làm việc bận rộn."),
				book("Hiểu tiền từ những điều nhỏ", "9780000000057", "Đỗ Nguyên Lam", 2025, KINH_TE, 158000,
						"Cách lập ngân sách cá nhân và đọc các con số tài chính từ những ví dụ gần gũi."),
				book("Thị trường quanh ta", "9780000000064", "Vũ Hải Nam", 2021, KINH_TE, 172000,
						"Tìm hiểu cung, cầu và giá cả qua các lựa chọn hằng ngày tại chợ và cửa hàng."),
				book("Bản đồ của những vì sao", "9780000000071", "Hoàng Phú Vinh", 2022, KHOA_HOC, 189000,
						"Hướng dẫn nhận biết các chòm sao và quan sát bầu trời bằng dụng cụ đơn giản."),
				book("Một ngày trong rừng mưa", "9780000000088", "Bùi Mai Chi", 2023, KHOA_HOC, 164000,
						"Theo dõi sự thay đổi của hệ sinh thái rừng nhiệt đới từ bình minh đến khi trời tối."),
				book("Chiếc thuyền của Mây", "9780000000095", "Lý Thiên Kim", 2024, THIEU_NHI, 79000,
						"Mây cùng bạn bè tìm cách đưa chiếc thuyền giấy về nhà sau một trận mưa lớn."),
				book("Hạt đậu tìm mặt trời", "9780000000101", "Đặng Thu Giang", 2025, THIEU_NHI, 85000,
						"Một câu chuyện đọc cùng trẻ nhỏ về việc gieo hạt, chăm cây và kiên nhẫn chờ đợi."),
				book("Đọc hiểu dữ liệu", "9780000000118", "Ngô An Phúc", 2021, CONG_NGHE, 215000,
						"Nhập môn làm sạch dữ liệu, đọc biểu đồ và kiểm tra những kết luận dựa trên số liệu."),
				book("Tạo trang web đầu tiên", "9780000000125", "Mai Hà Linh", 2022, CONG_NGHE, 198000,
						"Bài tập từng bước giúp người mới xây dựng trang web bằng HTML và CSS.")));
	}

	private static Book book(String name, String isbn, String author, int year, BookGenre genre,
			long price, String description) {
		return new Book(new BookForm(name, isbn, author, "Nhà xuất bản Mộc", year, genre, price, description, genre));
	}
}
