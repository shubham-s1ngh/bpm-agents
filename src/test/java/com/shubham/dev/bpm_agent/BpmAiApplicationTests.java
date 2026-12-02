package com.shubham.dev.bpm_agent;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "app.ai.retrieval.enabled=false")
class BpmAiApplicationTests {

	@Test
	void contextLoads() {
	}

}
