package com.mavasbel.template.controllers.web;

import com.mavasbel.template.domain.models.GreetingRecord;
import com.mavasbel.template.ports.inbound.GreetUseCase;
import com.mavasbel.template.ports.outbound.PersistencePort;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/greetings")
public final class GreetingController {

    private final GreetUseCase useCase;
    private final PersistencePort persistence;

    public GreetingController(GreetUseCase useCase, PersistencePort persistence) {
        this.useCase = useCase;
        this.persistence = persistence;
    }

    @PostMapping
    public ResponseEntity<GreetingResponse> create(@Valid @RequestBody GreetingRequest request) {
        String locale = request.locale() == null || request.locale().isBlank() ? "en" : request.locale();
        GreetingRecord record = useCase.greetAndSave(locale, request.name());
        return ResponseEntity.status(HttpStatus.CREATED).body(GreetingResponse.from(record));
    }

    @GetMapping("/{id}")
    public GreetingResponse get(@PathVariable long id) {
        return persistence.findById(id).map(GreetingResponse::from).orElseThrow(() -> new GreetingNotFound(id));
    }

    @GetMapping
    public List<GreetingResponse> list() {
        return persistence.findAll().stream().map(GreetingResponse::from).toList();
    }

    @GetMapping("/health")
    public String health() {
        return "ok";
    }
}
