package com.northgate.policies.quote;

import java.net.URI;

import com.northgate.policies.shared.AgentName;
import com.northgate.policies.shared.PageResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/quotes")
public class QuoteController {

    private final QuoteService service;

    public QuoteController(QuoteService service) {
        this.service = service;
    }

    @PostMapping
    ResponseEntity<QuoteResponse> create(
            @RequestHeader(value = AgentName.HEADER, required = false) String agent,
            @Valid @RequestBody CreateQuoteRequest request) {
        QuoteResponse quote = service.create(request, AgentName.parse(agent));
        return ResponseEntity.created(URI.create("/api/quotes/" + quote.id())).body(quote);
    }

    @PostMapping("/{id}/review")
    QuoteResponse review(@PathVariable Long id,
            @RequestHeader(value = AgentName.HEADER, required = false) String agent,
            @Valid @RequestBody ReviewRequest request) {
        return service.review(id, request, AgentName.parse(agent));
    }

    @GetMapping
    PageResponse<QuoteResponse> search(@RequestParam(required = false) QuoteStatus status,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return service.search(status, page, size);
    }

    @GetMapping("/{id}")
    QuoteResponse get(@PathVariable Long id) {
        return service.get(id);
    }
}
