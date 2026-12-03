package com.stockadvisory.platform.stock.service;

import lombok.extern.slf4j.Slf4j;
import com.fasterxml.jackson.databind.JsonNode;
import com.stockadvisory.platform.client.AlphaVantageClient;
import com.stockadvisory.platform.report.dto.StockProfileResponse;
import org.springframework.stereotype.Service;


@Service
@Slf4j
public class StockService {

    private final AlphaVantageClient alphaVantageClient;

    public StockService(AlphaVantageClient alphaVantageClient) {
        this.alphaVantageClient = alphaVantageClient;
    }

    public StockProfileResponse getProfile(String stockSymbol) throws Exception {
        log.info("Fetching stock profile for symbol={}", stockSymbol);

        JsonNode quote = alphaVantageClient.getPrice(stockSymbol);

        if (quote == null) {
            log.info("No market data returned for symbol={}", stockSymbol);
            throw new RuntimeException("Price data not found for " + stockSymbol);
        }

        StockProfileResponse stock = new StockProfileResponse();

        stock.setCompanyName(stockSymbol);
        stock.setCurrentPrice(quote.get("05. price").asDouble());
        stock.setVolume(quote.get("06. volume").asLong());
        stock.setOverview("Live data from Alpha Vantage");
        stock.setAboutCompany("Live stock information");

        log.info("Stock profile prepared for symbol={} currentPrice={} volume={}", stockSymbol, stock.getCurrentPrice(), stock.getVolume());
        return stock;
    }

    public Double getCurrentPrice(String stockSymbol) throws Exception {
        log.info("Fetching current price for symbol={}", stockSymbol);
        StockProfileResponse stock = getProfile(stockSymbol);
        return stock.getCurrentPrice();
    }

    public Long getVolume(String stockSymbol) throws Exception {
        log.info("Fetching volume for symbol={}", stockSymbol);
        StockProfileResponse stock = getProfile(stockSymbol);
        return stock.getVolume();
    }
}
