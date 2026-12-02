package bookstore.inventory;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import java.util.Optional;

import org.salespointframework.catalog.Product.ProductIdentifier;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StockManagement {

	private final UniqueInventory<UniqueInventoryItem> inventory;
	private final EntityManager entityManager;

	StockManagement(UniqueInventory<UniqueInventoryItem> inventory, EntityManager entityManager) {
		this.inventory = inventory;
		this.entityManager = entityManager;
	}

	public Quantity available(ProductIdentifier id) {
		return inventory.findByProductIdentifier(id).map(UniqueInventoryItem::getQuantity).orElse(Quantity.NONE);
	}

	@Transactional(propagation = Propagation.MANDATORY)
	public Optional<UniqueInventoryItem> lockItem(ProductIdentifier id) {
		var item = entityManager.createQuery("""
				select item from UniqueInventoryItem item where item.product.id = :id
				""", UniqueInventoryItem.class)
				.setParameter("id", id)
				.setLockMode(LockModeType.PESSIMISTIC_WRITE)
				.getSingleResultOrNull();

		return Optional.ofNullable(item);
	}

	@Transactional
	boolean setQuantity(ProductIdentifier id, int amount) {
		return lockItem(id).map(item -> {
			var change = Quantity.of(amount).subtract(item.getQuantity());
			if (change.isPositive()) {
				inventory.save(item.increaseQuantity(change));
			} else if (change.isNegative()) {
				inventory.save(item.decreaseQuantity(change.negate()));
			}
			return true;
		}).orElse(false);
	}
}
