package bookstore.catalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(username = "boss", roles = "BOSS")
class AdminCatalogIntegrationTests {

	private static final String NEW_ISBN = "9790000000001";

	@Autowired MockMvc mvc;
	@Autowired BookCatalog catalog;
	@Autowired UniqueInventory<UniqueInventoryItem> inventory;

	@Test
	void createsBookWithZeroStockAndEditsItsMetadata() throws Exception {
		mvc.perform(get("/admin/books")).andExpect(status().isOk());
		mvc.perform(get("/admin/books/new")).andExpect(status().isOk());

		mvc.perform(fillBook(post("/admin/books"), "Sách quản trị", NEW_ISBN, "VAN_HOC"))
				.andExpect(redirectedUrl("/admin/books"));

		var book = catalog.findByIsbn(NEW_ISBN).orElseThrow();
		assertThat(inventory.findByProduct(book).orElseThrow().getQuantity().isZeroOrNegative()).isTrue();
		var editForm = mvc.perform(get("/admin/books/{id}/edit", book.getId()))
				.andExpect(status().isOk()).andReturn().getModelAndView().getModel().get("bookForm");
		assertThat(editForm).isInstanceOfSatisfying(BookForm.class,
				form -> assertThat(form.name()).isEqualTo("Sách quản trị"));

		mvc.perform(fillBook(post("/admin/books/{id}", book.getId()), "Sách đã chỉnh sửa", NEW_ISBN, "KHOA_HOC"))
				.andExpect(redirectedUrl("/admin/books"));

		var updated = catalog.findById(book.getId()).orElseThrow();
		assertThat(updated.getName()).isEqualTo("Sách đã chỉnh sửa");
		assertThat(updated.getImage()).isEqualTo("science.jpg");
		assertThat(updated.getPrice().getCurrency().getCurrencyCode()).isEqualTo("VND");
	}

	@Test
	void rejectsDuplicateAndMalformedIsbn() throws Exception {
		mvc.perform(fillBook(post("/admin/books"), "Sách trùng ISBN", "9780000000019", "VAN_HOC"))
				.andExpect(status().isOk())
				.andExpect(model().attributeHasFieldErrors("bookForm", "isbn"))
				.andExpect(content().string(containsString("ISBN này đã có trong danh mục.")));

		mvc.perform(fillBook(post("/admin/books"), "Sách sai ISBN", "9790000000000", "VAN_HOC"))
				.andExpect(status().isOk())
				.andExpect(model().attributeHasFieldErrors("bookForm", "isbn"));
	}

	private MockHttpServletRequestBuilder fillBook(MockHttpServletRequestBuilder request, String name, String isbn,
			String cover) {
		return request.with(csrf()).param("name", name).param("isbn", isbn).param("author", "Tác giả mẫu")
				.param("publisher", "Nhà xuất bản Mộc").param("publicationYear", "2024").param("genre", "VAN_HOC")
				.param("price", "120000").param("description", "Mô tả sách kiểm thử.")
				.param("cover", cover);
	}
}
