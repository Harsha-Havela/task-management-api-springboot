
package com.example.task_management_api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mockStatic;

@SpringBootTest
@ActiveProfiles("test")
class TaskManagementApiApplicationTests {

	@Autowired
	private ApplicationContext applicationContext;

	@Test
	void shouldLoadApplicationContext() {
		assertNotNull(
				applicationContext.getBean(TaskManagementApiApplication.class)
		);
	}

	@Test
	void shouldRunMainMethod() {

		String[] args = {"--spring.main.web-application-type=none"};

		try (var mocked = mockStatic(SpringApplication.class)) {

			TaskManagementApiApplication.main(args);

			mocked.verify(() ->
					SpringApplication.run(TaskManagementApiApplication.class, args)
			);
		}
	}
}
