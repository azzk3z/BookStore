/*
 * Copyright 2013-2017 the original author or authors.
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

import jakarta.validation.Valid;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
class CustomerController {

	private final CustomerManagement customerManagement;

	CustomerController(CustomerManagement customerManagement) {
		this.customerManagement = customerManagement;
	}

	@PostMapping("/register")
	String registerNew(@Valid RegistrationForm form, Errors result, RedirectAttributes redirect) {
		form.validate(result);
		if (result.hasErrors()) {
			return "register";
		}

		try {
			customerManagement.createCustomer(form);
		} catch (IllegalArgumentException | DataIntegrityViolationException duplicate) {
			result.rejectValue("name", "duplicate", "Tên đăng nhập đã được sử dụng.");
			return "register";
		}

		redirect.addFlashAttribute("notice", "Đăng ký thành công. Bạn có thể đăng nhập ngay.");
		return "redirect:/login";
	}

	@GetMapping("/register")
	String register(RegistrationForm form) {
		return "register";
	}

	@GetMapping("/customers")
	@PreAuthorize("hasRole('BOSS')")
	String customers(Model model) {
		model.addAttribute("customerList", customerManagement.findAll());
		return "customers";
	}
}
