package bookstore.order;

import java.util.Comparator;
import java.util.stream.Collectors;

import org.salespointframework.order.Order;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@PreAuthorize("hasRole('BOSS')")
class OrderAdministrationController {

	private final OrderManagement<Order> orders;
	private final UserAccountManagement accounts;

	OrderAdministrationController(OrderManagement<Order> orders, UserAccountManagement accounts) {
		this.orders = orders;
		this.accounts = accounts;
	}

	@GetMapping("/orders")
	String orders(Model model) {
		model.addAttribute("orders", orders.findAll(Pageable.unpaged()).stream()
				.sorted(Comparator.comparing(Order::getDateCreated).reversed()).toList());
		var usernames = accounts.findAll().stream()
				.collect(Collectors.toMap(account -> account.getId().toString(), UserAccount::getUsername));
		model.addAttribute("usernames", usernames);
		return "orders";
	}
}
