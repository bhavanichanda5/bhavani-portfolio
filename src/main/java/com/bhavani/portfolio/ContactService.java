package com.bhavani.portfolio;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/** Emails every contact-form message to the portfolio owner using the Resend HTTPS API. */
@Service
public class ContactService {

    private static final Logger log = LoggerFactory.getLogger(ContactService.class);
    private static final URI RESEND_URL = URI.create("https://api.resend.com/emails");

    private final ObjectMapper mapper;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private final String apiKey;
    private final String to;
    private final String from;

    public ContactService(ObjectMapper mapper,
                          @Value("${portfolio.mail.resend-api-key:}") String apiKey,
                          @Value("${portfolio.mail.to}") String to,
                          @Value("${portfolio.mail.from}") String from) {
        this.mapper = mapper;
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.to = to;
        this.from = from;
    }

    public void handle(ContactRequest req) {
        String name = clean(req.name());
        String email = clean(req.email());
        log.info("NEW CONTACT MESSAGE | name={} | email={}", name, email);

        if (apiKey.isEmpty()) {
            // Local development: no key configured, so just print the message.
            log.warn("RESEND_API_KEY not set - email not sent. Message: {}", clean(req.message()));
            return;
        }
        try {
            String body = mapper.writeValueAsString(Map.of(
                    "from", from,
                    "to", List.of(to),
                    "reply_to", email,
                    "subject", "Portfolio message from " + name,
                    "text", "Name: " + name + "\nEmail: " + email + "\n\n" + req.message()));

            HttpRequest request = HttpRequest.newBuilder(RESEND_URL)
                    .timeout(Duration.ofSeconds(15))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> res = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() / 100 != 2) {
                log.error("Resend rejected the email: {} {}", res.statusCode(), res.body());
                throw unavailable();
            }
        } catch (ResponseStatusException e) {
            throw e;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw unavailable();
        } catch (Exception e) {
            log.error("Could not send email: {}", e.getMessage());
            throw unavailable();
        }
    }

    private static ResponseStatusException unavailable() {
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "Sorry, your message could not be sent right now. Please email me directly.");
    }

    private static String clean(String s) {
        return s == null ? "" : s.replaceAll("[\\r\\n]+", " ").trim();
    }
}
