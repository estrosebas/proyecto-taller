package com.programa.AutoGuest;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
	"spring.datasource.password=${AUTOGEST_DB_PASSWORD:1234}",
	"autogest.bootstrap.enabled=false"
})
class AutoGuestApplicationTests {

	@Test
	void contextLoads() {
	}

}
