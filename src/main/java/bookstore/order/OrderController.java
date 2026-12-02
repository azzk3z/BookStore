/*
 * Copyright 2013-2018 the original author or authors.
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
package bookstore.order;

import bookstore.catalog.Book;
import bookstore.inventory.StockManagement;

import java.util.Comparator;
import java.util.Optional;
import java.util.stream.Collectors;

import org.salespointframework.order.Cart;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderCompletionFailure;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@PreAuthorize("hasRole('CUSTOMER')")
@SessionAttributes("cart")
class OrderController {

	private final OrderManagement<Order> orders;
	private final StockManagement stock;
	private final CheckoutService checkout;

	OrderController(OrderManagement<Order> orders, StockManagement stock, CheckoutService checkout) {
		this.orders = orders;
		this.stock = stock;
		this.checkout = checkout;
	}

	@ModelAttribute("cart")
	Cart initializeCart() {
		return new Cart();
	}

	@PostMapping("/cart")
	String addBook(@RequestParam("pid") Book book, @RequestParam int number,
			@ModelAttribute Cart cart, RedirectAttributes redirect) {
		synchronized (cart) {
			var quantity = Quantity.of(number);
			var total = cart.getQuantity(book).add(quantity);
			if (number > 0 && stock.available(book.getId()).isGreaterThanOrEqualTo(total)) {
				cart.addOrUpdateItem(book, quantity);
				redirect.addFlashAttribute("notice", "Đã thêm sách vào giỏ hàng.");
			} else {
				redirect.addFlashAttribute("error", "Số lượng yêu cầu vượt quá tồn kho hoặc không hợp lệ.");
			}
		}
		return "redirect:/cart";
	}

	@GetMapping("/cart")
	String basket(@ModelAttribute Cart cart, Model model) {
		populateCart(cart, model);
		return "cart";
	}

	@PostMapping("/cart/{item}/quantity")
	String update(@PathVariable String item, @RequestParam int number, @ModelAttribute Cart cart,
			RedirectAttributes redirect) {

		synchronized (cart) {
			cart.getItem(item).ifPresent(line -> {
				var quantity = Quantity.of(number);
				var available = stock.available(line.getProduct().getId());
				if (number > 0 && (available.isGreaterThanOrEqualTo(quantity)
						|| line.getQuantity().isGreaterThan(quantity))) {
					cart.addOrUpdateItem(line.getProduct(), quantity.subtract(line.getQuantity()));
				} else {
					redirect.addFlashAttribute("error", "Số lượng yêu cầu vượt quá tồn kho hoặc không hợp lệ.");
				}
			});
		}
		return "redirect:/cart";
	}

	@PostMapping("/cart/{item}/remove")
	String remove(@PathVariable String item, @ModelAttribute Cart cart) {
		synchronized (cart) {
			cart.removeItem(item);
		}
		return "redirect:/cart";
	}

	@GetMapping("/checkout")
	String confirm(@ModelAttribute Cart cart, Model model) {
		return populateCart(cart, model) ? "checkout" : "redirect:/cart";
	}

	@PostMapping("/checkout")
	String buy(@ModelAttribute Cart cart, @LoggedIn Optional<UserAccount> account, RedirectAttributes redirect) {
		synchronized (cart) {
			if (cart.isEmpty() || account.isEmpty()) {
				return "redirect:/cart";
			}

			try {
				checkout.placeOrder(cart, account.get());
				cart.clear();
			} catch (OrderCompletionFailure failure) {
				redirect.addFlashAttribute("error", "Tồn kho đã thay đổi. Vui lòng kiểm tra lại giỏ hàng.");
				return "redirect:/cart";
			}
		}
		redirect.addFlashAttribute("notice", "Đặt hàng thành công.");
		return "redirect:/history";
	}

	@GetMapping("/history")
	String history(@LoggedIn Optional<UserAccount> account, Model model) {
		var customer = account.orElseThrow();
		model.addAttribute("orders", orders.findBy(customer).stream()
				.sorted(Comparator.comparing(Order::getDateCreated).reversed()).toList());
		return "history";
	}

	private boolean populateCart(Cart cart, Model model) {
		synchronized (cart) {
			var items = cart.toList();
			model.addAttribute("items", items);
			model.addAttribute("total", cart.getPrice());
			model.addAttribute("available", items.stream().collect(Collectors.toMap(
					item -> item.getId(),
					item -> stock.available(item.getProduct().getId()).getAmount().intValueExact())));
			return !items.isEmpty();
		}
	}
}
