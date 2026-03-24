package com.roommate.platform.common.geo;

import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class CurrencyService {

    private static final Map<String, String> COUNTRY_CURRENCY_MAP = Map.ofEntries(
            Map.entry("US", "USD"),
            Map.entry("GB", "GBP"),
            Map.entry("NG", "NGN"),
            Map.entry("CA", "CAD"),
            Map.entry("AU", "AUD"),
            Map.entry("DE", "EUR"),
            Map.entry("FR", "EUR")
            // In a real app, use a complete library or DB table
    );

    public String getDefaultCurrencyForCountry(String countryCode) {
        return COUNTRY_CURRENCY_MAP.getOrDefault(countryCode.toUpperCase(), "USD");
    }
}
