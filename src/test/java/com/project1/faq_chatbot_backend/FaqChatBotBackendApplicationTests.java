package com.project1.faq_chatbot_backend;

import com.project1.faq_chatbot_backend.controller.FaqController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest
class FaqChatBotBackendApplicationTests {

    @Autowired
    private FaqController faqController;

    @Test
    void contextLoads() throws Exception{
        assertThat(faqController).isNotNull();
    }



}
