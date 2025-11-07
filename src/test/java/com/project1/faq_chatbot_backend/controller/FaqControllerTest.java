package com.project1.faq_chatbot_backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.project1.faq_chatbot_backend.exception.ResourceNotFoundException;
import com.project1.faq_chatbot_backend.model.FaqBean;
import com.project1.faq_chatbot_backend.repository.FaqRepository;
import com.project1.faq_chatbot_backend.service.FaqService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Collections;
import java.util.Optional;
import java.util.stream.LongStream;
import java.util.stream.Collectors;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc(addFilters = false)
@WebMvcTest(controllers = FaqController.class)
public class FaqControllerTest {

    @MockBean
    private FaqService faqService;
    @MockBean
    private FaqRepository faqRepository;
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;



    private FaqBean makeFaq(Long id, String q, String a) {
        return FaqBean.builder()
                .id(id)
                .question(q)
                .answer(a)
                .build();
    }

    /**
     * Unit tests for GET /{id}
     *
     */
    @Test
    @DisplayName("GET / (no q) -> returns all FAQs (200 + JSON array)")
    void get_list_NoQueryParam_ReturnsAll() throws Exception {
        List<FaqBean> all = List.of(
                makeFaq(1L, "Q1", "A1"),
                makeFaq(2L, "Q2", "A2")
        );

        // stub service: search(null) should return full list
        when(faqService.search(null)).thenReturn(all);

        mockMvc.perform(get("/")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id", is(1)))
                .andExpect(jsonPath("$[0].question", is("Q1")))
                .andExpect(jsonPath("$[1].id", is(2)));

        // verify controller called service.search with null (no param)
        verify(faqService).search(null);
        verifyNoMoreInteractions(faqService);
    }

    @Test
    @DisplayName("GET /?q=pass -> passes the query and returns matching items")
    void list_WithQueryParam_ReturnsFiltered() throws Exception {
        String query = "password";
        List<FaqBean> matches = List.of(
                makeFaq(11L, "How to reset password", "Follow steps")
        );

        when(faqService.search(eq(query))).thenReturn(matches);

        mockMvc.perform(get("/").param("q", query)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].question", containsString("password")));

        verify(faqService).search(eq(query));
    }

    @Test
    @DisplayName("GET /?q= (empty string) -> forwards empty string to service")
    void list_EmptyQueryParam_ForwardsEmptyString() throws Exception {
        String query = "";
        List<FaqBean> result = List.of(makeFaq(5L, "Q empty", "A"));

        when(faqService.search(eq(query))).thenReturn(result);

        mockMvc.perform(get("/").param("q", query)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        verify(faqService).search(eq(query));
    }

    @Test
    @DisplayName("GET /?q=nomatch -> returns empty array when no matches")
    void list_QueryNoMatches_ReturnsEmptyArray() throws Exception {
        String query = "no-such-question";
        when(faqService.search(eq(query))).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/").param("q", query)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        verify(faqService).search(eq(query));
    }

    @Test
    @DisplayName("GET / handles large query string without truncation (passes through)")
    void list_LargeQuery_PassedThrough() throws Exception {
        // create a 10k-char long query to stress parameter handling (edge case)
        String longQuery = LongStream.range(0, 10000).mapToObj(i -> "x").collect(Collectors.joining());
        List<FaqBean> empty = Collections.emptyList();

        when(faqService.search(eq(longQuery))).thenReturn(empty);

        mockMvc.perform(get("/").param("q", longQuery))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        verify(faqService).search(eq(longQuery));
    }

    @Test
    @DisplayName("GET / when service throws -> returns 500 Internal Server Error")
    void list_ServiceThrows_Returns500() throws Exception {
        String query = "anything";
        when(faqService.search(anyString())).thenThrow(new RuntimeException("DB down"));

        mockMvc.perform(get("/").param("q","anything").accept(MediaType.APPLICATION_JSON))

                .andDo(print())
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("DB down"));

        verify(faqService).search(eq(query));
    }

    @Test
    @DisplayName("GET /{id} -> 200 and correct body when FAQ exists")
    void getById_Found_Returns200() throws Exception {
        long id = 5L;
        FaqBean faq = makeFaq(id, "How to reset?", "Follow steps");
        when(faqService.findById(eq(id))).thenReturn(Optional.of(faq));

        mockMvc.perform(get("/{id}", id)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is((int) id))) // jsonPath returns ints for numbers
                .andExpect(jsonPath("$.question", is("How to reset?")))
                .andExpect(jsonPath("$.answer", is("Follow steps")));

        verify(faqService).findById(eq(id));
        verifyNoMoreInteractions(faqService);
    }

    @Test
    @DisplayName("GET /{id} -> 404 when not found")
    void getById_NotFound_Returns404() throws Exception {
        long id = 999L;
        when(faqService.findById(eq(id))).thenReturn(Optional.empty());

        mockMvc.perform(get("/{id}", id))
                .andExpect(status().isNotFound());

        verify(faqService).findById(eq(id));
    }

    @Test
    @DisplayName("GET /{id} -> 500 when service throws exception")
    void getById_ServiceThrows_Returns500() throws Exception {
        long id = 10L;
        when(faqService.findById(eq(id))).thenThrow(new RuntimeException("DB error"));

        mockMvc.perform(get("/{id}", id))
                .andExpect(status().isInternalServerError());

        verify(faqService).findById(eq(id));
    }

    @Test
    @DisplayName("GET /{id} -> 400 when id path variable is not a number")
    void getById_InvalidId_Returns400() throws Exception {
        // non-numeric id should cause type mismatch and 400 Bad Request
        mockMvc.perform(get("/{id}", "not-a-number"))
                .andExpect(status().isBadRequest());

        // service must not be called in this case because binding fails before controller method
        verifyNoInteractions(faqService);
    }

    /**
     * Unit tests for POST /admin/
     *
     */
    @Test
    @DisplayName("POST /admin -> 201 Created and returns created FAQ")
    void createFaq_Returns201() throws Exception {
        // Given
        FaqBean input = makeFaq(null, "What is Chatbot?", "AI assistant");
        FaqBean saved = makeFaq(10L, "What is Chatbot?", "AI assistant");

        when(faqService.create(any(FaqBean.class))).thenReturn(saved);

        // When / Then
        mockMvc.perform(post("/admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(10)))
                .andExpect(jsonPath("$.question", is("What is Chatbot?")))
                .andExpect(jsonPath("$.answer", is("AI assistant")));

        // Verify service called with correct values
        ArgumentCaptor<FaqBean> captor = ArgumentCaptor.forClass(FaqBean.class);
        verify(faqService).create(captor.capture());
        FaqBean captured = captor.getValue();

        // Assert input integrity
        assert captured.getId() == null;
        assert captured.getQuestion().equals("What is Chatbot?");
        verifyNoMoreInteractions(faqService);
    }

    @Test
    @DisplayName("POST /admin -> 400 Bad Request when body is missing or invalid JSON")
    void createFaq_BadRequest_MissingBody() throws Exception {
        // Missing body
        mockMvc.perform(post("/admin")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        // Invalid JSON format
        mockMvc.perform(post("/admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("\"invalid_json\""))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(faqService);
    }

    @Test
    @DisplayName("POST /admin -> 500 Internal Server Error when service throws exception")
    void createFaq_ServiceThrows_Returns500() throws Exception {
        FaqBean input = makeFaq(null, "What is Chatbot?", "AI assistant");
        when(faqService.create(any(FaqBean.class)))
                .thenThrow(new RuntimeException("DB insert failed"));

        mockMvc.perform(post("/admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isInternalServerError());

        verify(faqService).create(any(FaqBean.class));
    }

    /**
     * Unit tests for PUT /admin/{id}
     *
     */
    @Test
    @DisplayName("PUT /admin/{id} -> 200 and returns updated FAQ when present")
    void update_Found_Returns200() throws Exception {
        long id = 7L;
        FaqBean request = makeFaq(null, "Updated question", "Updated answer"); // body typically without id
        FaqBean updated = makeFaq(id, "Updated question", "Updated answer");

        when(faqService.update(eq(id), any(FaqBean.class))).thenReturn(Optional.of(updated));

        mockMvc.perform(put("/admin/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is((int) id)))
                .andExpect(jsonPath("$.question", is("Updated question")))
                .andExpect(jsonPath("$.answer", is("Updated answer")));

        // verify service was called with correct args
        ArgumentCaptor<FaqBean> captor = ArgumentCaptor.forClass(FaqBean.class);
        verify(faqService).update(eq(id), captor.capture());
        FaqBean passed = captor.getValue();
        // request id was null (or ignored), question matches
        assert passed.getQuestion().equals("Updated question");
        verifyNoMoreInteractions(faqService);
    }

    @Test
    @DisplayName("PUT /admin/{id} -> 404 when update target not found")
    void update_NotFound_Returns404() throws Exception {
        long id = 999L;
        FaqBean request = makeFaq(null, "Doesn't matter", "Nope");

        when(faqService.update(eq(id), any(FaqBean.class))).thenReturn(Optional.empty());

        mockMvc.perform(put("/admin/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());

        verify(faqService).update(eq(id), any(FaqBean.class));
    }

    @Test
    @DisplayName("PUT /admin/{id} -> 400 Bad Request when body is missing or invalid JSON")
    void update_BadRequest_InvalidJson() throws Exception {
        long id = 5L;

        // Missing body
        mockMvc.perform(put("/admin/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        // Malformed JSON
        mockMvc.perform(put("/admin/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(" \"invalid json\" "))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(faqService);
    }

    @Test
    @DisplayName("PUT /admin/{id} -> 500 Internal Server Error when service throws")
    void update_ServiceThrows_Returns500() throws Exception {
        long id = 3L;
        FaqBean request = makeFaq(null, "Q", "A");

        when(faqService.update(eq(id), any(FaqBean.class))).thenThrow(new RuntimeException("DB error"));

        mockMvc.perform(put("/admin/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isInternalServerError());

        verify(faqService).update(eq(id), any(FaqBean.class));
    }

    /**
     * Unit tests for DELETE /admin/{id}
     */

    @Test
    @DisplayName("DELETE /admin/{id} -> 204 No Content and calls service.delete(id)")
    void delete_Found_Returns204() throws Exception {
        long id = 42L;

        mockMvc.perform(delete("/admin/{id}", id))
                .andExpect(status().isNoContent());

        // verify service.delete was called with the exact id
        ArgumentCaptor<Long> captor = ArgumentCaptor.forClass(Long.class);
        verify(faqService).delete(captor.capture());
        Long passed = captor.getValue();
        assert passed.equals(id);

        verifyNoMoreInteractions(faqService);
    }

    @Test
    @DisplayName("DELETE /admin/{id} -> 500 Internal Server Error when service throws")
    void delete_ServiceThrows_Returns500() throws Exception {
        long id = 7L;
        doThrow(new RuntimeException("DB failure")).when(faqService).delete(eq(id));

        mockMvc.perform(delete("/admin/{id}", id))
                .andExpect(status().isInternalServerError());

        verify(faqService).delete(eq(id));
        verifyNoMoreInteractions(faqService);
    }

    @Test
    @DisplayName("DELETE /admin/{id} -> 400 Bad Request when id path variable is not a number")
    void delete_InvalidId_Returns400() throws Exception {
        // non-numeric id should produce 400 and the service must not be called
        mockMvc.perform(delete("/admin/{id}", "not-a-number"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(faqService);
    }

    @Test
    @DisplayName("DELETE /admin/{id} -> service throws NotFound 404.")
    void delete_ServiceThrowsNotFound_Default404() throws Exception {
        long id = 99L;
        doThrow(new ResourceNotFoundException("Faq already deleted")).when(faqService).delete(eq(id));

        mockMvc.perform(delete("/admin/{id}", id))
                .andExpect(status().isNotFound());

        verify(faqService).delete(eq(id));
    }


}
