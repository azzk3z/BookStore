package bookstore.catalog;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import org.jspecify.annotations.Nullable;

record BookForm(
		@NotBlank(message = "Vui lòng nhập tên sách.") @Size(max = 255) @Nullable String name,
		@NotBlank(message = "Vui lòng nhập ISBN.")
		@Pattern(regexp = "97[89][0-9]{10}", message = "Nhập ISBN-13 gồm 13 chữ số, bắt đầu bằng 978 hoặc 979.")
		@Nullable String isbn,
		@NotBlank(message = "Vui lòng nhập tác giả.") @Size(max = 255) @Nullable String author,
		@NotBlank(message = "Vui lòng nhập nhà xuất bản.") @Size(max = 255) @Nullable String publisher,
		@NotNull(message = "Vui lòng nhập năm xuất bản.") @Min(1) @Max(9999) @Nullable Integer publicationYear,
		@NotNull(message = "Vui lòng chọn thể loại.") @Nullable BookGenre genre,
		@NotNull(message = "Vui lòng nhập giá bán.") @Min(1) @Max(999_999_999) @Nullable Long price,
		@NotBlank(message = "Vui lòng nhập mô tả.") @Size(max = 2000) @Nullable String description,
		@NotNull(message = "Vui lòng chọn bìa mẫu.") @Nullable BookGenre cover) {}
