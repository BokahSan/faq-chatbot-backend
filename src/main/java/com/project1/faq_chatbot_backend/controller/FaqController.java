package com.project1.faq_chatbot_backend.controller;
import com.project1.faq_chatbot_backend.exception.ResourceNotFoundException;
import com.project1.faq_chatbot_backend.model.FaqBean;
import com.project1.faq_chatbot_backend.service.FaqService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping
public class FaqController {

    private final FaqService service;

    public FaqController(FaqService service) {
        this.service = service;
    }

    // GET /api/faqs        -> list all (or search with ?q=...)
    @GetMapping
    public ResponseEntity<List<FaqBean>> list(@RequestParam(value = "q", required = false) String q) {
        List<FaqBean> results = service.search(q);
        return ResponseEntity.ok(results);
    }

    // GET /api/faqs/{id}
    @GetMapping("/{id}")
    public ResponseEntity<FaqBean> getById(@PathVariable Long id) {
        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElseThrow (() -> new ResourceNotFoundException("Faq with id: " + id + " not found"));
    }

    // POST /api/faqs/admin  (simple - later protect with auth)
    @PostMapping("/admin")
    public ResponseEntity<FaqBean> create(@RequestBody FaqBean faq) {
        FaqBean created = service.create(faq);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // PUT /api/faqs/admin/{id}
    @PutMapping("/admin/{id}")
    public ResponseEntity<FaqBean> update(@PathVariable Long id, @RequestBody FaqBean faq) {
        return service.update(id, faq)
                .map(ResponseEntity::ok)
                .orElseThrow (() -> new ResourceNotFoundException("Faq with id: " + id + " not found"));
    }

    // DELETE /api/faqs/admin/{id}
    @DeleteMapping("/admin/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
