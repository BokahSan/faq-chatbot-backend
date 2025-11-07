package com.project1.faq_chatbot_backend.service;

import com.project1.faq_chatbot_backend.model.FaqBean;
import com.project1.faq_chatbot_backend.repository.FaqRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;


import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class FaqServiceTest {
    @Mock
    private FaqRepository faqRepository;
    @InjectMocks
    private FaqService faqService;

    @Test
    @DisplayName("findAll returns all FAQs")
    void findAll() {
        FaqBean faqBean1 = FaqBean.builder().id(1L).question("Q1").answer("A1").build();
        FaqBean faqBean2 = FaqBean.builder().id(2L).question("Q2").answer("B2").build();

        when(faqRepository.findAll()).thenReturn(List.of(faqBean1, faqBean2));
        List<FaqBean> result = faqService.findAll();

        assertThat(result).hasSize(2).extracting(FaqBean::getQuestion).contains("Q1", "Q2");
        verify(faqRepository).findAll();

    }

    @Test
    @DisplayName("findAll returns empty when no FAQs exist")
    void findAllReturnsEmpty() {
        when(faqRepository.findAll()).thenReturn(Collections.emptyList());

        List<FaqBean> result = faqService.findAll();

        assertThat(result).isEmpty();
        verify(faqRepository).findAll();
    }


    @Test
    @DisplayName("findById returns FAQ")
    void findById() {
        when(faqRepository.findById(1L)).thenReturn(Optional.ofNullable(FaqBean.builder().id(1L).question("Q1").answer("A1").build()));
        Optional<FaqBean> result = faqService.findById(1L);
        assertThat(result).contains(FaqBean.builder().id(1L).question("Q1").answer("A1").build());
        verify(faqRepository).findById(1L);
    }

    @Test
    @DisplayName("findById returns FAQ not found")
    void findByIdNotFound() {
        when(faqRepository.findById(1L)).thenReturn(Optional.empty());
        Optional<FaqBean> result = faqService.findById(1L);
        assertThat(result).isEmpty();
        verify(faqRepository).findById(1L);

    }

    @Test
    @DisplayName("search delegates to repository when query present")
    void searchWithQuery() {
        when(faqRepository.findByQuestionContainingIgnoreCase("pass")).thenReturn(List.of(
                FaqBean.builder().id(1L).question("password").answer("reset").build()
        ));

        List<FaqBean> result = faqService.search("pass");
        assertThat(result).hasSize(1);
        verify(faqRepository).findByQuestionContainingIgnoreCase("pass");
    }

    @Test
    @DisplayName("search returns all when query is blank")
    void searchBlank() {
        when(faqRepository.findAll()).thenReturn(List.of());
        List<FaqBean> result = faqService.search("  ");
        verify(faqRepository).findAll();
    }

    @Test
    @DisplayName("create a new faq bean")
    void createNewFaq() {
        FaqBean faqBean =  FaqBean.builder().id(5L).question("Q1").answer("A1").build();
        FaqBean saved= FaqBean.builder().id(1L).question("Q1").answer("A1").build();
        when(faqRepository.save(any(FaqBean.class))).thenReturn(saved);

        FaqBean result = faqService.create(faqBean); //execute the method with mocked dependencies for test
        assertNotNull(result.getId()); //test the result id is not null
        assertEquals(1L, result.getId());
        assertEquals("Q1", result.getQuestion());
        assertEquals("A1", result.getAnswer());

        // capture the object that was passed to the repository
        ArgumentCaptor<FaqBean> captor = ArgumentCaptor.forClass(FaqBean.class);
        verify(faqRepository).save(captor.capture());
        FaqBean passedToRepo = captor.getValue();
        assertNull(passedToRepo.getId(), "ID should be null before saving (to ensure new entity)");

        //verify(faqRepository).save(any(FaqBean.class)); //verify if the method was called
        //verify(any(FaqBean.class)).setId(null);
    }

    @Test
    @DisplayName("update replaces mutable fields when present")
    void updateFaq() {
        FaqBean existing = FaqBean.builder().id(1L).question("Old").answer("OldA").build();
        FaqBean incoming = FaqBean.builder().question("New").answer("NewA").build();

        when(faqRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(faqRepository.save(any(FaqBean.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Optional<FaqBean> updated = faqService.update(1L, incoming);
        assertThat(updated).isPresent();
        assertThat(updated.get().getQuestion()).isEqualTo("New");
        verify(faqRepository).findById(1L);
        verify(faqRepository).save(any(FaqBean.class));
    }

    @Test
    @DisplayName("update returns empty when id not present")
    void updateNotFound() {
        when(faqRepository.findById(99L)).thenReturn(Optional.empty());
        Optional<FaqBean> res = faqService.update(99L, FaqBean.builder().question("X").answer("Y").build());
        assertThat(res).isEmpty();
        verify(faqRepository).findById(99L);
        verify(faqRepository, never()).save(any());
    }

    @Test
    @DisplayName("delete a faq bean")
    void deleteFaq() {
        faqService.delete(1L);
        verify(faqRepository).deleteById(1L);
        verifyNoMoreInteractions(faqRepository);

    }







}
