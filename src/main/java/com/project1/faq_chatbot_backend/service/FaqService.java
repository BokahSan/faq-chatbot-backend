package com.project1.faq_chatbot_backend.service;

import com.project1.faq_chatbot_backend.model.FaqBean;
import com.project1.faq_chatbot_backend.repository.FaqRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class FaqService {
    private final FaqRepository repository;

    public FaqService(FaqRepository repository) {
        this.repository = repository;
    }

    public List<FaqBean> findAll() {
        return repository.findAll();
    }

    public List<FaqBean> search(String question) {
        if (question == null || question.isBlank()) return findAll();
        return repository.findByQuestionContainingIgnoreCase(question);
    }

    public Optional<FaqBean> findById(Long id) {
        return repository.findById(id);
    }

    public FaqBean create(FaqBean FaqBean) {
        FaqBean.setId(null); // ensure new
        return repository.save(FaqBean);
    }

    public Optional<FaqBean> update(Long id, FaqBean updated) {
        return repository.findById(id)
                .map(existing -> {
                    existing.setQuestion(updated.getQuestion());
                    existing.setAnswer(updated.getAnswer());
                    existing.setTags(updated.getTags());
                    return repository.save(existing);
                });
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}
