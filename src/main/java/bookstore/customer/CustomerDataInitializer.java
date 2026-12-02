/*
q * Copyright 2017-2019 the original author or authors.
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
package bookstore.customer;

import org.salespointframework.core.DataInitializer;
import org.salespointframework.useraccount.Password.UnencryptedPassword;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Order(10)
@ConditionalOnProperty(name = "bookstore.demo-accounts.enabled", havingValue = "true", matchIfMissing = true)
class CustomerDataInitializer implements DataInitializer {

	private static final String DEMO_PASSWORD = "123";

	private final UserAccountManagement accounts;
	private final CustomerManagement customers;

	CustomerDataInitializer(UserAccountManagement accounts, CustomerManagement customers) {
		this.accounts = accounts;
		this.customers = customers;
	}

	@Override
	@Transactional
	public void initialize() {
		if (accounts.findByUsername("boss").isEmpty()) {
			accounts.create("boss", UnencryptedPassword.of(DEMO_PASSWORD), Role.of("BOSS"));
		}
		if (accounts.findByUsername("hans").isEmpty()) {
			customers.createCustomer(new RegistrationForm("hans", DEMO_PASSWORD, "12 Nguyễn Du, Hà Nội"));
		}
		if (accounts.findByUsername("mai").isEmpty()) {
			customers.createCustomer(new RegistrationForm("mai", DEMO_PASSWORD, "24 Lê Lợi, Đà Nẵng"));
		}
	}
}
