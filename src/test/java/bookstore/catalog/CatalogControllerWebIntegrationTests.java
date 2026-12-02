/*
 * Copyright 2013-2021 the original author or authors.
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

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class CatalogControllerWebIntegrationTests {

	@Autowired MockMvc mvc;
	@Autowired BookCatalog catalog;

	@Test
	void rendersSearchAndBookDetailForGuest() throws Exception {
		mvc.perform(get("/books").param("q", "minh hà").param("genre", "KY_NANG"))
				.andExpect(status().isOk())
				.andExpect(model().attributeExists("catalog"))
				.andExpect(content().string(containsString("Chọn việc quan trọng")))
				.andExpect(content().string(containsString("139.000 ₫")))
				.andExpect(content().string(containsString("Còn 10 cuốn")));

		var book = catalog.findByIsbn("9780000000033").orElseThrow();
		mvc.perform(get("/books/{id}", book.getId()))
				.andExpect(status().isOk())
				.andExpect(view().name("detail"))
				.andExpect(content().string(containsString(book.getIsbn())))
				.andExpect(content().string(containsString("Còn 10 cuốn")));
	}
}
