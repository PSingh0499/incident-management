package com.rmg.incident_management.service;

import com.rmg.incident_management.dto.user.PincodeResponse;
import com.rmg.incident_management.exception.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class PincodeService {

    // Used only when the India Post API is down or unreachable
    private static final Map<String, String[]> FALLBACK = Map.ofEntries(
            Map.entry("201001", new String[]{"Ghaziabad", "Uttar Pradesh"}),
            Map.entry("201301", new String[]{"Gautam Buddha Nagar", "Uttar Pradesh"}),
            Map.entry("110001", new String[]{"New Delhi", "Delhi"}),
            Map.entry("400001", new String[]{"Mumbai", "Maharashtra"}),
            Map.entry("411001", new String[]{"Pune", "Maharashtra"}),
            Map.entry("560001", new String[]{"Bengaluru", "Karnataka"}),
            Map.entry("600001", new String[]{"Chennai", "Tamil Nadu"}),
            Map.entry("700001", new String[]{"Kolkata", "West Bengal"}),
            Map.entry("500001", new String[]{"Hyderabad", "Telangana"}),
            Map.entry("380001", new String[]{"Ahmedabad", "Gujarat"}),
            Map.entry("302001", new String[]{"Jaipur", "Rajasthan"}),
            Map.entry("226001", new String[]{"Lucknow", "Uttar Pradesh"})
    );

    private final RestClient restClient;

    public PincodeService() {
        HttpClient httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(Duration.ofSeconds(10));
        this.restClient = RestClient.builder()
                .requestFactory(factory)
                .defaultHeader("User-Agent", "Mozilla/5.0")
                .defaultHeader("Accept", "application/json")
                .build();
    }

    @SuppressWarnings("unchecked")
    public PincodeResponse lookup(String pin) {
        if (pin == null || !pin.matches("^[0-9]{6}$")) {
            throw new IllegalArgumentException("Pincode must be 6 digits");
        }

        List<Map<String, Object>> body;
        try {
            body = restClient.get()
                    .uri("https://api.postalpincode.in/pincode/{pin}", pin)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<Map<String, Object>>>() {});
        } catch (RestClientException e) {
            log.warn("Pincode API failed for {}, trying local fallback: {}", pin, e.getMessage());
            String[] local = FALLBACK.get(pin);
            if (local != null) {
                return new PincodeResponse(pin, local[0], local[1], "India");
            }
            throw new IllegalStateException("Pincode service is unavailable, try again later");
        }

        if (body == null || body.isEmpty() || body.get(0) == null ||
                !"Success".equals(body.get(0).get("Status"))) {
            throw new ResourceNotFoundException("No location found for this pincode");
        }

        List<Map<String, Object>> offices = (List<Map<String, Object>>) body.get(0).get("PostOffice");

        if (offices == null || offices.isEmpty()) {
            throw new ResourceNotFoundException("No location found for this pincode");
        }

        Map<String, Object> first = offices.get(0);

        if (first == null) {
            throw new ResourceNotFoundException("No location found for this pincode");
        }

        return new PincodeResponse(pin, (String) first.get("District"),
                (String) first.get("State"), (String) first.get("Country"));
    }
}