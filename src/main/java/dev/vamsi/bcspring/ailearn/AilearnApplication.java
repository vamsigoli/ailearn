package dev.vamsi.bcspring.ailearn;

import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class AilearnApplication {

	public static void main(String[] args) {
		SpringApplication.run(AilearnApplication.class, args);
	}

	@Bean
	SimpleLoggerAdvisor simpleLoggerAdvisor() {
		return new SimpleLoggerAdvisor();
	}

}
