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

import static org.assertj.core.api.Assertions.assertThat;

import bookstore.AbstractIntegrationTests;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class BookCatalogIntegrationTests extends AbstractIntegrationTests {

	@Autowired BookCatalog catalog;

	@Test
	void seedsTwelveBooksInSixGenres() {
		assertThat(catalog.findAll()).hasSize(12);
		for (BookGenre genre : BookGenre.values()) {
			assertThat(catalog.searchBooks(genre, "")).hasSize(2)
					.allSatisfy(book -> assertThat(book.getCategories()).containsExactly(genre.name()));
		}
	}

	@Test
	void findsByNameOrAuthorAndCombinesWithGenre() {
		assertThat(catalog.searchBooks(null, "  ÁNH ĐÈN ")).extracting(Book::getName)
				.containsExactly("Ánh đèn trên phố nhỏ");
		assertThat(catalog.searchBooks(BookGenre.KHOA_HOC, "phú vinh")).extracting(Book::getName)
				.containsExactly("Bản đồ của những vì sao");
		assertThat(catalog.searchBooks(BookGenre.KINH_TE, "phú vinh")).isEmpty();
		assertThat(catalog.searchBooks(null, "%")).isEmpty();
	}
}
