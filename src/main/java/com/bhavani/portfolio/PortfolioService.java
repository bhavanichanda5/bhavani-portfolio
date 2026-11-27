package com.bhavani.portfolio;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

/** Loads portfolio content from resources/portfolio.json once at startup. */
@Service
public class PortfolioService {

    private final JsonNode data;

    public PortfolioService(ObjectMapper mapper) throws IOException {
        try (InputStream in = new ClassPathResource("portfolio.json").getInputStream()) {
            this.data = mapper.readTree(in);
        }
    }

    public JsonNode getPortfolio() {
        return data;
    }
}
