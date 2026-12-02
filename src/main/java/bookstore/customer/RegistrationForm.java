/*
 * Copyright 2013-2021 the original author or authors.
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
package bookstore.customer;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.nio.charset.StandardCharsets;

import org.springframework.validation.Errors;

class RegistrationForm {

	private final @NotBlank(message = "Vui lòng nhập tên đăng nhập.")
			@Pattern(regexp = "[A-Za-z0-9._-]{3,64}",
					message = "Dùng 3–64 ký tự chữ cái, chữ số, dấu chấm, gạch ngang hoặc gạch dưới.") String name;

	private final @NotBlank(message = "Vui lòng nhập mật khẩu.")
			@Size(min = 4, max = 64, message = "Mật khẩu phải có từ 4 đến 64 ký tự.") String password;

	private final @NotBlank(message = "Vui lòng nhập địa chỉ.")
			@Size(max = 255, message = "Địa chỉ tối đa 255 ký tự.") String address;

	public RegistrationForm(String name, String password, String address) {
		this.name = name;
		this.password = password;
		this.address = address;
	}

	public String getName() {
		return name;
	}

	public String getPassword() {
		return password;
	}

	public String getAddress() {
		return address;
	}

	public void validate(Errors errors) {
		if (password != null && password.getBytes(StandardCharsets.UTF_8).length > 72) {
			errors.rejectValue("password", "tooLong", "Mật khẩu vượt quá 72 byte khi mã hóa UTF-8.");
		}
	}
}
