/*
 * Copyright 2026-2026 the original author or authors.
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
package bookstore.catalog.frontend;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;
import static org.assertj.core.api.Assertions.assertThat;

import bookstore.AT;
import bookstore.AbstractAcceptanceTests;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Dimension;
import selenidePageObjects.LoginPage;

@Tag("Catalog")
class CatalogAcceptanceTests extends AbstractAcceptanceTests {

	@AT("AT0100")
	@Test
	void navigatesFromHomeToBookCatalog() {
		open("");
		$(".hero .button").click();
		$$(".card").shouldHave(size(12));
		$$(".card .stock").filterBy(exactText("Còn 10 cuốn")).shouldHave(size(12));
	}

	@AT("AT0101")
	@Test
	void filtersCatalogByGenreAndAuthor() {
		open("");
		$$(".genre-link").findBy(exactText("Khoa học")).click();
		$$(".card").shouldHave(size(2));

		$("#search").setValue("Hoàng Phú Vinh");
		$(".filters button").click();
		$$(".card").shouldHave(size(1));
		$(".card h3").shouldHave(text("Bản đồ của những vì sao"));
	}

	@AT("AT0110")
	@Test
	void opensBookDetailsFromCatalog() {
		open("books");
		var link = $$(".card h3 a").first();
		var title = link.text();
		link.click();
		$("main h1").shouldHave(exactText(title));
		$(".metadata").shouldHave(text("ISBN"), text("Năm xuất bản"));
	}

	@AT("AT0200")
	@Test
	void placesAnOrderAndShowsItToTheAdmin() {
		open("login", LoginPage.class).login("boss", "123").getGreeting().shouldHave(text("Xin chào, boss"));
		open("orders");
		$(".empty").shouldHave(text("Chưa có đơn hàng."));
		$("form[action='/logout'] button").click();
		$(".account-nav a[href='/login']").shouldBe(visible).click();

		page(LoginPage.class).login("hans", "123").getGreeting().shouldHave(text("Xin chào, hans"));
		open("books");
		var first = $$(".card h3 a").first();
		var title = first.text();
		first.click();
		$("form[action='/cart'] button").click();
		$(".basket-line h2").shouldHave(text(title));
		$("a[href='/checkout']").click();
		$("main h1").shouldHave(text("Xác nhận đặt hàng"));
		$("form[action='/checkout'] button").click();
		$(".order").shouldHave(text(title), text("Đã hoàn tất"));

		$("form[action='/logout'] button").click();
		$(".account-nav a[href='/login']").shouldBe(visible).click();
		page(LoginPage.class).login("boss", "123").getGreeting().shouldHave(text("Xin chào, boss"));
		open("orders");
		$$("tbody tr").shouldHave(size(1));
		$("tbody tr").shouldHave(text(title), text("hans"));
	}

	@Test
	void catalogFitsANarrowViewport() {
		open("books");
		var window = webdriver().object().manage().window();
		var desktop = window.getSize();
		try {
			window.setSize(new Dimension(390, 844));
			$(".filters button").shouldBe(visible);
			Boolean fits = executeJavaScript("""
					return innerWidth <= 672 && document.documentElement.scrollWidth <= innerWidth
						&& getComputedStyle(document.querySelector('.book-grid')).gridTemplateColumns.split(' ').length === 2;
					""");
			assertThat(fits).isTrue();
		} finally {
			window.setSize(desktop);
		}
	}
}
