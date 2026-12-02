package bookstore.order;

import jakarta.persistence.Entity;

import java.util.stream.Stream;

import javax.money.MonetaryAmount;

import org.javamoney.moneta.Money;
import org.salespointframework.order.ChargeLine;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderLine;
import org.salespointframework.payment.Cash;
import org.salespointframework.useraccount.UserAccount.UserAccountIdentifier;

@Entity
class BookOrder extends Order {

	@SuppressWarnings("removal")
	protected BookOrder() {}

	BookOrder(UserAccountIdentifier customer) {
		super(customer, Cash.CASH);
	}

	@Override
	public MonetaryAmount getTotal() {
		// SalesPoint totals use EUR for empty line collections.
		return Stream.concat(getOrderLines().stream().map(OrderLine::getPrice),
						getAllChargeLines().stream().map(ChargeLine::getPrice))
				.reduce(Money.of(0, "VND"), MonetaryAmount::add);
	}
}
