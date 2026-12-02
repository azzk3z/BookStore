package bookstore.catalog;

import jakarta.validation.Valid;

import org.jspecify.annotations.Nullable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/books")
@PreAuthorize("hasRole('BOSS')")
class AdminCatalogController {

	private final BookCatalog catalog;
	private final BookManagement books;

	AdminCatalogController(BookCatalog catalog, BookManagement books) {
		this.catalog = catalog;
		this.books = books;
	}

	@ModelAttribute("genres")
	BookGenre[] genres() {
		return BookGenre.values();
	}

	@GetMapping
	String list(Model model) {
		model.addAttribute("catalog", catalog.searchBooks(null, "").toList());
		return "admin/books";
	}

	@GetMapping("/new")
	String createForm(Model model) {
		model.addAttribute("bookForm", new BookForm(null, null, null, null, null, null, null, null, null));
		return "admin/book-form";
	}

	@PostMapping
	String create(@Valid @ModelAttribute BookForm bookForm, BindingResult errors, RedirectAttributes redirect) {
		validateIsbn(bookForm, errors, null);
		if (!errors.hasErrors()) {
			try {
				books.create(bookForm);
				redirect.addFlashAttribute("notice", "Đã thêm sách vào danh mục.");
				return "redirect:/admin/books";
			} catch (DataIntegrityViolationException duplicate) {
				rejectDuplicateIsbn(errors);
			}
		}
		return "admin/book-form";
	}

	@GetMapping("/{book}/edit")
	String editForm(@PathVariable Book book, Model model) {
		model.addAttribute("book", book);
		model.addAttribute("bookForm", book.toForm());
		return "admin/book-form";
	}

	@PostMapping("/{book}")
	String edit(@PathVariable Book book, @Valid @ModelAttribute BookForm bookForm,
			BindingResult errors, Model model, RedirectAttributes redirect) {

		validateIsbn(bookForm, errors, book);
		if (!errors.hasErrors()) {
			try {
				books.update(book.getId(), bookForm);
				redirect.addFlashAttribute("notice", "Đã lưu thông tin sách.");
				return "redirect:/admin/books";
			} catch (DataIntegrityViolationException duplicate) {
				rejectDuplicateIsbn(errors);
			}
		}
		model.addAttribute("book", book);
		return "admin/book-form";
	}

	private void validateIsbn(BookForm form, BindingResult errors, @Nullable Book current) {
		if (errors.hasFieldErrors("isbn")) {
			return;
		}
		String isbn = form.isbn();
		int sum = 0;
		for (int i = 0; i < isbn.length(); i++) {
			sum += (isbn.charAt(i) - '0') * (i % 2 == 0 ? 1 : 3);
		}
		if (sum % 10 != 0) {
			errors.rejectValue("isbn", "invalid", "Chữ số kiểm tra của ISBN-13 không hợp lệ.");
			return;
		}
		if (catalog.findByIsbn(isbn).filter(book -> current == null || !book.getId().equals(current.getId())).isPresent()) {
			rejectDuplicateIsbn(errors);
		}
	}

	private void rejectDuplicateIsbn(BindingResult errors) {
		errors.rejectValue("isbn", "duplicate", "ISBN này đã có trong danh mục.");
	}
}
