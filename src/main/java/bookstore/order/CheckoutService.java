package bookstore.order;

import bookstore.inventory.StockManagement;

import java.util.Comparator;

import org.salespointframework.order.Cart;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderCompletionFailure;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class CheckoutService {

	private final OrderManagement<Order> orders;
	private final StockManagement stock;

	CheckoutService(OrderManagement<Order> orders, StockManagement stock) {
		this.orders = orders;
		this.stock = stock;
	}

	@Transactional
	void placeOrder(Cart cart, UserAccount account) {
		var order = cart.addItemsTo(new BookOrder(account.getId()));
		var lines = order.getOrderLines().stream()
				.sorted(Comparator.comparing(line -> line.getProductIdentifier().toString())).toList();

		for (var line : lines) {
			boolean sufficient = stock.lockItem(line.getProductIdentifier())
					.filter(item -> item.hasSufficientQuantity(line.getQuantity())).isPresent();

			if (!sufficient) {
				throw new OrderCompletionFailure(order, "Tồn kho đã thay đổi. Vui lòng kiểm tra lại giỏ hàng.");
			}
		}

		if (!orders.payOrder(order)) {
			throw new IllegalStateException("Không thể chuyển trạng thái đơn hàng.");
		}
		orders.completeOrder(order);
	}
}
