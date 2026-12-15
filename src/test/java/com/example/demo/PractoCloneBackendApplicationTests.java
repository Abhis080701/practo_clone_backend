package com.example.demo;

import com.practoclone.PractoCloneBackendApplication;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = PractoCloneBackendApplication.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class PractoCloneBackendApplicationTests {

	@Test
	void contextLoads() {
	}

}
