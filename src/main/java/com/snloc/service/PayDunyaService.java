package com.snloc.service;

import com.snloc.paydunya.PayDunyaConfig;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class PayDunyaService {

    private final RestTemplate restTemplate = new RestTemplate();

    public Map<String, String> initierPaiementEtRetourneTokenEtUrl(
            String reference, String description, int montant, String retourUrl) {

        Map<String, Object> invoice = new HashMap<>();
        invoice.put("total_amount", montant);
        invoice.put("description", description);

        Map<String, Object> actions = Map.of(
                "return_url",  retourUrl,
                "cancel_url",  retourUrl.replace("/success", "/cancel"),
                "callback_url","https://bd4542243176.ngrok-free.app/api/paydunya/callback"
        );
        invoice.put("actions", actions);

        Map<String, Object> store = Map.of(
                "name", "SNLoc",
                "tagline", "Réservation de logement au Sénégal"
        );

        Map<String, Object> request = Map.of(
                "invoice", invoice,
                "store", store
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("PAYDUNYA-MASTER-KEY",  PayDunyaConfig.MASTER_KEY);
        headers.set("PAYDUNYA-PRIVATE-KEY", PayDunyaConfig.PRIVATE_KEY);
        headers.set("PAYDUNYA-TOKEN",       PayDunyaConfig.TOKEN);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);

        try {
            ResponseEntity<Map> response =
                    restTemplate.postForEntity(PayDunyaConfig.BASE_URL, entity, Map.class);

            Map<String, Object> body = response.getBody();
            if (response.getStatusCode().is2xxSuccessful() && body != null) {
                String code  = String.valueOf(body.get("response_code"));
                String token = (String) body.get("token");
                String url   = (String) body.get("response_text"); 

                if ("00".equals(code) && token != null && url != null && url.startsWith("http")) {
                    return Map.of("token", token, "url", url);
                } else {
                    System.err.println("PayDunya non OK: " + body);
                }
            } else {
                System.err.println("HTTP non 2xx: " + response.getStatusCode());
            }
        } catch (Exception e) {
            System.err.println("❌ Erreur appel PayDunya : " + e.getMessage());
        }

        return Map.of("token", null, "url", null);
    }
}

