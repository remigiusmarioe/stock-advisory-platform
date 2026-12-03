package com.stockadvisory.platform.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
@Slf4j
public class AlphaVantageClient {

    @Value("${alphavantage.api-key}")
    private String apiKey;

    private final RestClient restClient;

    public AlphaVantageClient(RestClient.Builder builder) {
        this.restClient = builder.build();
    }

    public JsonNode getPrice(String symbol) throws Exception {
        log.info("Requesting live market data for symbol={}", symbol);

        String response = restClient.get()
                .uri("https://www.alphavantage.co/query?function=GLOBAL_QUOTE&symbol={symbol}&apikey={key}",
                        symbol, apiKey)
                .retrieve()
                .body(String.class);

        ObjectMapper mapper = new ObjectMapper();
        log.info("Received live market data for symbol={}", symbol);
        return mapper.readTree(response).get("Global Quote");
    }

}