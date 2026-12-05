package com.docmind.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:docmind;DB_CLOSE_DELAY=-1",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.jpa.hibernate.ddl-auto=create-drop",
		"JWT_SECRET=unit-test-secret-with-at-least-32-bytes-long",
		"spring.ai.openai.api-key=test-key-not-used",
		"spring.ai.vectorstore.pgvector.initialize-schema=false"
})
class BackendApplicationTests {

	@Test
	void contextLoads() {
	}

}
