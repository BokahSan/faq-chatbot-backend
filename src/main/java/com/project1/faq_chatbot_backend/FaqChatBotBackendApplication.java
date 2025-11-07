package com.project1.faq_chatbot_backend;

import com.project1.faq_chatbot_backend.model.FaqBean;
import com.project1.faq_chatbot_backend.repository.FaqRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class FaqChatBotBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(FaqChatBotBackendApplication.class, args);
    }

    @Bean
    CommandLineRunner seed(FaqRepository repo) {
        return args -> {
            if (repo.count() == 0) {
                repo.save(FaqBean.builder()
                        .question("How do I reset my password?")
                        .answer("Click 'Forgot password' on the sign-in page and follow instructions.")
                        .tags("account,security")
                        .build());

                repo.save(FaqBean.builder()
                        .question("How can I contact support?")
                        .answer("Email support@company.com or use the contact form.")
                        .tags("support")
                        .build());
            }
        };
    }


}
