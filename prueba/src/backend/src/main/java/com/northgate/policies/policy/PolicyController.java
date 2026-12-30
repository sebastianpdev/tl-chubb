package com.northgate.policies.policy;

import java.net.URI;

import com.northgate.policies.shared.AgentName;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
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

    @GetMapping("/{id}")
    PolicyDetailResponse get(@PathVariable Long id) {
        return service.get(id);
    }
}
