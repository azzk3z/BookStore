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

import static org.assertj.core.api.Assertions.assertThat;

import bookstore.AbstractIntegrationTests;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.ExtendedModelMap;

class CatalogControllerIntegrationTests extends AbstractIntegrationTests {

	@Autowired CatalogController controller;

	@Test
	void populatesCatalogAndStock() {
		var model = new ExtendedModelMap();
		assertThat(controller.books("", BookGenre.VAN_HOC, model)).isEqualTo("catalog");
		assertThat((Iterable<?>) model.get("catalog")).hasSize(2);
		assertThat(model).containsKeys("quantities", "genres", "selectedGenre");
	}
}
