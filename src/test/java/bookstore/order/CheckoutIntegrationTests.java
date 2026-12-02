package bookstore.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import bookstore.catalog.Book;
import bookstore.catalog.BookCatalog;
import bookstore.inventory.StockManagement;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.salespointframework.order.Cart;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class CheckoutIntegrationTests {

	@Autowired MockMvc mvc;
	@Autowired BookCatalog catalog;
	@Autowired StockManagement stock;
	@Autowired UserAccountManagement accounts;
	@Autowired OrderManagement<Order> orders;

	@Test
	void updatesRemovesAndTotalsCartItems() throws Exception {
		var book = book("9780000000026");
		var session = addToCart("hans", book, 1);
		var item = cart(session).toList().getFirst();

		mvc.perform(post("/cart/{id}/quantity", item.getId()).param("number", "3")
						.session(session).with(user("hans").roles("CUSTOMER")).with(csrf()))
				.andExpect(redirectedUrl("/cart"));

		mvc.perform(get("/cart").session(session).with(user("hans").roles("CUSTOMER")))
				.andExpect(content().string(containsString("345.000 ₫")));
		assertThat(cart(session).getNumberOfItems()).isEqualTo(3);

		mvc.perform(post("/cart/{id}/quantity", item.getId()).param("number", "999")
						.session(session).with(user("hans").roles("CUSTOMER")).with(csrf()))
				.andExpect(flash().attributeExists("error"));
		assertThat(cart(session).getNumberOfItems()).isEqualTo(3);

		mvc.perform(post("/cart/{id}/remove", item.getId())
						.session(session).with(user("hans").roles("CUSTOMER")).with(csrf()))
				.andExpect(redirectedUrl("/cart"));
		assertThat(cart(session).isEmpty()).isTrue();
		mvc.perform(get("/checkout").session(session).with(user("hans").roles("CUSTOMER")))
				.andExpect(redirectedUrl("/cart"));
	}

	@Test
	void checksOutInVndAndShowsTheOrderOnlyToItsCustomerAndAdmin() throws Exception {
		var book = book("9780000000057");
		var session = addToCart("hans", book, 2);
		var before = quantity(book);

		mvc.perform(get("/checkout").session(session).with(user("hans").roles("CUSTOMER")))
				.andExpect(status().isOk()).andExpect(content().string(containsString("316.000 ₫")));
		mvc.perform(post("/checkout").session(session).with(user("hans").roles("CUSTOMER")).with(csrf()))
				.andExpect(redirectedUrl("/history"));

		assertThat(quantity(book)).isEqualTo(before - 2);
		assertThat(cart(session).isEmpty()).isTrue();
		mvc.perform(get("/history").with(user("hans").roles("CUSTOMER")))
				.andExpect(content().string(containsString(book.getName())))
				.andExpect(content().string(containsString("316.000 ₫")));
		mvc.perform(get("/history").with(user("mai").roles("CUSTOMER")))
				.andExpect(content().string(not(containsString(book.getName()))));
		mvc.perform(get("/orders").with(user("boss").roles("BOSS")))
				.andExpect(content().string(containsString(book.getName())))
				.andExpect(content().string(containsString("hans")));

		mvc.perform(post("/checkout").session(session).with(user("hans").roles("CUSTOMER")).with(csrf()))
				.andExpect(redirectedUrl("/cart"));
		assertThat(quantity(book)).isEqualTo(before - 2);
	}

	@Test
	void rejectsWholeOrderAndRetainsCartWhenStockHasChanged() throws Exception {
		var available = book("9780000000064");
		var unavailable = book("9780000000071");
		var session = addToCart("mai", available, 1);
		mvc.perform(post("/cart").param("pid", unavailable.getId().toString()).param("number", "1")
						.session(session).with(user("mai").roles("CUSTOMER")).with(csrf()))
				.andExpect(redirectedUrl("/cart"));
		setStock(unavailable, 0);

		var before = quantity(available);
		var account = accounts.findByUsername("mai").orElseThrow();
		var previousOrders = orders.findBy(account).toList().size();
		mvc.perform(post("/checkout").session(session).with(user("mai").roles("CUSTOMER")).with(csrf()))
				.andExpect(redirectedUrl("/cart")).andExpect(flash().attributeExists("error"));
		assertThat(quantity(available)).isEqualTo(before);
		assertThat(orders.findBy(account).toList()).hasSize(previousOrders);
		assertThat(cart(session).getNumberOfItems()).isEqualTo(2);
	}

	@Test
	void concurrentCustomersCannotBuyTheSameLastCopy() throws Exception {
		var book = book("9780000000019");
		setStock(book, 1);
		var hans = addToCart("hans", book, 1);
		var mai = addToCart("mai", book, 1);
		var start = new CountDownLatch(1);

		try (var executor = Executors.newFixedThreadPool(2)) {
			var first = executor.submit(() -> checkoutAtSignal(hans, "hans", start));
			var second = executor.submit(() -> checkoutAtSignal(mai, "mai", start));
			start.countDown();
			assertThat(java.util.List.of(first.get(15, TimeUnit.SECONDS), second.get(15, TimeUnit.SECONDS)))
					.containsExactlyInAnyOrder("/history", "/cart");
		}

		assertThat(quantity(book)).isZero();
		assertThat(cart(hans).getNumberOfItems() + cart(mai).getNumberOfItems()).isEqualTo(1);
	}

	private String checkoutAtSignal(MockHttpSession session, String username, CountDownLatch start) throws Exception {
		start.await();
		return mvc.perform(post("/checkout").session(session).with(user(username).roles("CUSTOMER")).with(csrf()))
				.andReturn().getResponse().getRedirectedUrl();
	}

	private void setStock(Book book, int quantity) throws Exception {
		mvc.perform(post("/stock/{id}", book.getId()).param("quantity", Integer.toString(quantity))
						.with(user("boss").roles("BOSS")).with(csrf()))
				.andExpect(redirectedUrl("/stock"));
	}

	private MockHttpSession addToCart(String username, Book book, int amount) throws Exception {
		var request = mvc.perform(post("/cart").param("pid", book.getId().toString())
						.param("number", Integer.toString(amount)).with(user(username).roles("CUSTOMER")).with(csrf()))
				.andExpect(redirectedUrl("/cart")).andReturn().getRequest();
		return (MockHttpSession) request.getSession(false);
	}

	private Book book(String isbn) {
		return catalog.findByIsbn(isbn).orElseThrow();
	}

	private int quantity(Book book) {
		return stock.available(book.getId()).getAmount().intValueExact();
	}

	private Cart cart(MockHttpSession session) {
		return (Cart) session.getAttribute("cart");
	}
}
