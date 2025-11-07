package com.project1.faq_chatbot_backend.repository;

import com.project1.faq_chatbot_backend.model.FaqBean;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.List;

public interface FaqRepository extends JpaRepository<FaqBean, Long> {
    List<FaqBean> findByQuestionContainingIgnoreCase(String question);
}
