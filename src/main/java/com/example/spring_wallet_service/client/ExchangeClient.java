package com.example.spring_wallet_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.util.Map;

@FeignClient(name = "exchange-api", url = "https://api.coingecko.com/api/v3")
public interface ExchangeClient {
    @GetMapping("/simple/price?ids=bitcoin&vs_currencies=brl")
    Map<String, Map<String, BigDecimal>> _getBitcoinPrice();

    default BigDecimal getBitcoinPrice() {
        return _getBitcoinPrice().get("bitcoin").get("brl");
    }
}