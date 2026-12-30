package com.northgate.policies.policy;

import java.net.URI;

import com.northgate.policies.shared.AgentName;
import com.northgate.policies.shared.PageResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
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
@RequestMapping("/api/policies")
public class PolicyController {

    private final PolicyService service;

    public PolicyController(PolicyService service) {
        this.service = service;
    }

    @PostMapping
    ResponseEntity<PolicyDetailResponse> issue(
            @RequestHeader(value = AgentName.HEADER, required = false) String agent,
            @Valid @RequestBody IssuePolicyRequest request) {
        PolicyDetailResponse policy = service.issue(request.quoteId(), AgentName.parse(agent));
        return ResponseEntity.created(URI.create("/api/policies/" + policy.id())).body(policy);
    }

    @PostMapping("/{id}/endorsements")
    ResponseEntity<PolicyDetailResponse> endorse(@PathVariable Long id,
            @RequestHeader(value = AgentName.HEADER, required = false) String agent,
            @Valid @RequestBody EndorsementRequest request) {
        PolicyDetailResponse policy = service.endorse(id, request, AgentName.parse(agent));
        return ResponseEntity.status(HttpStatus.CREATED).body(policy);
    }

    @PostMapping("/{id}/cancellation")
    PolicyDetailResponse cancel(@PathVariable Long id,
            @RequestHeader(value = AgentName.HEADER, required = false) String agent,
            @Valid @RequestBody CancellationRequest request) {
        return service.cancel(id, request, AgentName.parse(agent));
    }

    @GetMapping
    PageResponse<PolicySummaryResponse> search(@RequestParam(required = false) String q,
            @RequestParam(required = false) PolicyStatus status,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return service.search(q, status, page, size);
    }

    @GetMapping("/{id}")
    PolicyDetailResponse get(@PathVariable Long id) {
        return service.get(id);
    }
}
