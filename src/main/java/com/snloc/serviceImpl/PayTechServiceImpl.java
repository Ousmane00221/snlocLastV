package com.snloc.serviceImpl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.snloc.dto.PayTechRequestPaymentResponse;
import com.snloc.service.PayTechService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;

@Service
public class PayTechServiceImpl implements PayTechService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${paytech.base-url}")
    private String baseUrl;

    @Value("${paytech.api-key}")
    private String apiKey;

    @Value("${paytech.api-secret}")
    private String apiSecret;

    @Override
    public PayTechRequestPaymentResponse requestPayment(Map<String, String> fields) {
        String url = baseUrl + "/payment/request-payment";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        // accepte du JSON même si PayTech répond mal

        headers.setAccept(java.util.List.of(MediaType.APPLICATION_JSON, MediaType.ALL));

        headers.set("API_KEY", apiKey);
        headers.set("API_SECRET", apiSecret);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.setAll(fields);

        HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(body, headers);

        ResponseEntity<String> resp = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);

        String raw = resp.getBody();
        System.out.println("PAYTECH RAW RESPONSE => " + raw);
        try {
            if (raw == null || raw.isBlank()) {
                PayTechRequestPaymentResponse r = new PayTechRequestPaymentResponse();
                r.setSuccess(0);
                r.setMessage("Réponse PayTech vide.");
                return r;
            }
            return objectMapper.readValue(raw, PayTechRequestPaymentResponse.class);
        } catch (Exception e) {
            PayTechRequestPaymentResponse r = new PayTechRequestPaymentResponse();
            r.setSuccess(0);
            r.setMessage("Réponse PayTech non parsable: " + e.getMessage());
            return r;
        }
    }

    @Override
    public Map<String, Object> getPaymentStatus(String tokenPayment) {
        String url = baseUrl + "/payment/get-status?token_payment=" + tokenPayment;

        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(java.util.List.of(MediaType.APPLICATION_JSON, MediaType.ALL));
        headers.set("API_KEY", apiKey);
        headers.set("API_SECRET", apiSecret);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<String> resp = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

        try {
            return objectMapper.readValue(resp.getBody(), Map.class);
        } catch (Exception e) {
            return Map.of("error", "Non parsable", "raw", resp.getBody());
        }
    }

    @Override
    public String sha256Hex(String value) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException("SHA-256 indisponible", e);
        }
    }
}
