/*
 * Copyright 2013-2020 the original author or authors.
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

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;

@Entity
public class Book extends Product {

	@Column(nullable = false, unique = true, length = 13)
	private String isbn;
	private String author;
	private String publisher;
	private int publicationYear;

	@Column(length = 2000)
	private String description;

	private String image;

	@SuppressWarnings("removal")
	protected Book() {}

	Book(BookForm form) {
		super(form.name().strip(), Money.of(form.price(), "VND"));
		update(form);
	}

	void update(BookForm form) {
		setName(form.name().strip());
		setPrice(Money.of(form.price(), "VND"));
		isbn = form.isbn();
		author = form.author().strip();
		publisher = form.publisher().strip();
		publicationYear = form.publicationYear();
		description = form.description().strip();
		image = form.cover().getCover();

		getCategories().toList().forEach(this::removeCategory);
		addCategory(form.genre().name());
	}

	public String getIsbn() {
		return isbn;
	}

	public String getAuthor() {
		return author;
	}

	public String getPublisher() {
		return publisher;
	}

	public int getPublicationYear() {
		return publicationYear;
	}

	public BookGenre getGenre() {
		return BookGenre.valueOf(getCategories().stream().findFirst().orElseThrow());
	}

	public String getDescription() {
		return description;
	}

	public String getImage() {
		return image;
	}

	BookForm toForm() {
		var cover = java.util.Arrays.stream(BookGenre.values())
				.filter(option -> option.getCover().equals(image))
				.findFirst().orElse(getGenre());
		return new BookForm(getName(), isbn, author, publisher, publicationYear,
				getGenre(), getPrice().getNumber().longValueExact(), description, cover);
	}
}
