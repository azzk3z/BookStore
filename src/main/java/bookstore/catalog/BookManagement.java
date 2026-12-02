package bookstore.catalog;

import org.salespointframework.catalog.Product.ProductIdentifier;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
class BookManagement {

	private final BookCatalog catalog;
	private final UniqueInventory<UniqueInventoryItem> inventory;

	BookManagement(BookCatalog catalog, UniqueInventory<UniqueInventoryItem> inventory) {
		this.catalog = catalog;
		this.inventory = inventory;
	}

	void create(BookForm form) {
		var book = catalog.save(new Book(form));
		inventory.save(new UniqueInventoryItem(book, Quantity.NONE));
	}

	void update(ProductIdentifier id, BookForm form) {
		var book = catalog.findById(id).orElseThrow();
		book.update(form);
	}
}
