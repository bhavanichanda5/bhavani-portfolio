package com.bhavani.portfolio;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class PortfolioController {

    private static final int MAX_MESSAGES_PER_HOUR = 5;

    private final PortfolioService portfolioService;
    private final ContactService contactService;
    private final Map<String, Deque<Instant>> hits = new ConcurrentHashMap<>();

    public PortfolioController(PortfolioService portfolioService, ContactService contactService) {
        this.portfolioService = portfolioService;
        this.contactService = contactService;
    }

    @GetMapping("/portfolio")
    public JsonNode portfolio() {
        return portfolioService.getPortfolio();
    }

    @PostMapping("/contact")
    public ResponseEntity<Map<String, String>> contact(@Valid @RequestBody ContactRequest req,
                                                       HttpServletRequest http) {
        // Honeypot: bots fill hidden fields. Pretend success, do nothing.
        if (req.website() != null && !req.website().isBlank()) {
            return ResponseEntity.ok(Map.of("message", "Thanks! Your message has been sent."));
        }
        if (tooManyRequests(clientIp(http))) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(Map.of("message", "Too many messages. Please try again later or email me directly."));
        }
        contactService.handle(req);
        return ResponseEntity.ok(Map.of("message", "Thanks! Your message has been sent."));
    }

    private String clientIp(HttpServletRequest http) {
        String fwd = http.getHeader("X-Forwarded-For");
        return (fwd != null && !fwd.isBlank()) ? fwd.split(",")[0].trim() : http.getRemoteAddr();
    }

    private boolean tooManyRequests(String ip) {
        Instant cutoff = Instant.now().minusSeconds(3600);
        Deque<Instant> q = hits.computeIfAbsent(ip, k -> new ArrayDeque<>());
        synchronized (q) {
            while (!q.isEmpty() && q.peekFirst().isBefore(cutoff)) {
                q.pollFirst();
            }
            if (q.size() >= MAX_MESSAGES_PER_HOUR) {
                return true;
            }
            q.addLast(Instant.now());
            return false;
        }
    }
}
