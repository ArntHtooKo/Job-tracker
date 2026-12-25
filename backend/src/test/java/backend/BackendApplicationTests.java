package backend;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// Needs a running PostgreSQL. Run it with Docker Compose, then remove @Disabled.
@Disabled("Requires PostgreSQL")
@SpringBootTest
class BackendApplicationTests {

	@Test
	void contextLoads() {
	}

}
