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

package bookstore.customer.frontend;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

import bookstore.AT;
import bookstore.AbstractAcceptanceTests;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import selenidePageObjects.LoginPage;
import selenidePageObjects.RegisterPage;

class LoginAcceptanceTests extends AbstractAcceptanceTests {

	private LoginPage page;

	@BeforeEach
	void setup() {
		page = open("login", LoginPage.class);
	}

	@Test
	@AT("AT0010")
	void loginWithNormalUser() {
		var result = page.login("hans", "123");
		assertEquals("/", result.getPagePath());
		result.getGreeting().shouldHave(text("Xin chào, hans"));
	}

	@Test
	@AT("AT0011")
	void logoutUser() throws Exception {
		var result = page.login("hans", "123").logout();
		assertEquals("/", result.getPagePath());
		$(".account-nav").shouldHave(text("Đăng nhập"));
	}

	@Test
	@AT("AT0012")
	void loginWithWrongPassword() {
		var result = page.login("hans", "wrongpassword");
		assertEquals("/login?error", result.getPagePath());
		$(".flash.error").shouldHave(text("Tên đăng nhập hoặc mật khẩu chưa đúng."));
	}

	@Test
	@AT("AT0020")
	void registerNewUser() {
		var result = page.login("TestCustomer", "1234");
		assertEquals("/login?error", result.getPagePath());

		var registration = open("register", RegisterPage.class).register("TestCustomer", "1234", "Hà Nội");
		assertEquals("/login", registration.getPagePath());
		$(".flash.success").shouldHave(text("Đăng ký thành công."));
		assertEquals("/", page(LoginPage.class).login("TestCustomer", "1234").getPagePath());
	}

	@Test
	@AT("AT0021")
	void registerExistingUser() {
		var result = open("register", RegisterPage.class).register("hans", "1234", "Hà Nội");
		assertEquals("/register", result.getPagePath());
		$(".field-error").shouldHave(text("Tên đăng nhập đã được sử dụng."));
	}
}
