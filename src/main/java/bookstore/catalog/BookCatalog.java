/*
 * Copyright 2013-2017 the original author or authors.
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

import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.salespointframework.catalog.Catalog;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.util.Streamable;

public interface BookCatalog extends Catalog<Book> {

	Optional<Book> findByIsbn(String isbn);

	@Query("""
			select b from Book b
			where (:genre is null or :genre member of b.categories)
			  and (upper(b.name) like upper(:pattern) escape '!'
			       or upper(b.author) like upper(:pattern) escape '!')
			order by b.name, b.id
			""")
	Streamable<Book> search(@Nullable String genre, String pattern);

	default Streamable<Book> searchBooks(@Nullable BookGenre genre, String query) {
		var escaped = query.strip().replace("!", "!!").replace("%", "!%").replace("_", "!_");
		return search(genre == null ? null : genre.name(), "%" + escaped + "%");
	}
}
