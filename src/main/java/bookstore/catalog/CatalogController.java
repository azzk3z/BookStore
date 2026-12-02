/*
 * Copyright 2013-2026 the original author or authors.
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
package bookstore.catalog;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.jspecify.annotations.Nullable;
import org.salespointframework.catalog.Product.ProductIdentifier;
import org.salespointframework.inventory.InventoryItem;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

@Controller
class CatalogController {

	private final BookCatalog catalog;
	private final UniqueInventory<UniqueInventoryItem> inventory;

	CatalogController(BookCatalog catalog, UniqueInventory<UniqueInventoryItem> inventory) {
		this.catalog = catalog;
		this.inventory = inventory;
	}

	@GetMapping("/")
	String home(Model model) {
		var featured = catalog.searchBooks(null, "").stream().limit(4).toList();
		populateCatalog(model, featured);
		model.addAttribute("genres", BookGenre.values());
		return "index";
	}

	@GetMapping("/books")
	String books(@RequestParam(defaultValue = "") String q,
			@RequestParam(required = false) @Nullable BookGenre genre, Model model) {

		var books = catalog.searchBooks(genre, q).toList();
		populateCatalog(model, books);
		model.addAttribute("query", q);
		model.addAttribute("selectedGenre", genre);
		model.addAttribute("genres", BookGenre.values());
		return "catalog";
	}

	@GetMapping("/books/{id}")
	String detail(@PathVariable String id, Model model) {
		var book = catalog.findById(ProductIdentifier.of(id))
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
		var quantity = inventory.findByProduct(book).map(InventoryItem::getQuantity).orElse(Quantity.NONE);
		model.addAttribute("book", book);
		model.addAttribute("quantity", quantity.getAmount().intValueExact());
		return "detail";
	}

	private void populateCatalog(Model model, List<Book> books) {
		Map<String, Integer> quantities = inventory.findAll().stream()
				.collect(Collectors.toMap(item -> item.getProduct().getId().toString(),
						item -> item.getQuantity().getAmount().intValueExact()));

		model.addAttribute("catalog", books);
		model.addAttribute("quantities", quantities);
	}
}
