package com.snloc.service;

import com.snloc.dto.PayTechRequestPaymentResponse;

import java.util.Map;

public interface PayTechService {

    PayTechRequestPaymentResponse requestPayment(Map<String, String> fields);

    Map<String, Object> getPaymentStatus(String tokenPayment);

    String sha256Hex(String value);
}
