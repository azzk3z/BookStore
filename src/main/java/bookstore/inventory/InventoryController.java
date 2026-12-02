/*
 * Copyright 2013-2019 the original author or authors.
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
package bookstore.inventory;

import bookstore.catalog.Book;

import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@PreAuthorize("hasRole('BOSS')")
class InventoryController {

	private final UniqueInventory<UniqueInventoryItem> inventory;
	private final StockManagement stock;

	InventoryController(UniqueInventory<UniqueInventoryItem> inventory, StockManagement stock) {
		this.inventory = inventory;
		this.stock = stock;
	}

	@GetMapping("/stock")
	String stock(Model model) {
		model.addAttribute("stock", inventory.findAll().stream()
				.sorted(java.util.Comparator.comparing(item -> item.getProduct().getName())).toList());
		return "stock";
	}

	@PostMapping("/stock/{book}")
	String update(@PathVariable Book book, @RequestParam int quantity, RedirectAttributes redirect) {
		if (quantity < 0 || quantity > 1_000_000) {
			redirect.addFlashAttribute("error", "Nhập số lượng tồn từ 0 đến 1.000.000.");
		} else if (stock.setQuantity(book.getId(), quantity)) {
			redirect.addFlashAttribute("notice", "Đã cập nhật tồn kho cho " + book.getName() + ".");
		} else {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND);
		}

		return "redirect:/stock";
	}
}
