package com.snloc.dto;

public class PayDunyaResponse {
    private String url;
    private String token;

    public PayDunyaResponse(String url, String token) {
        this.url = url;
        this.token = token;
    }

    public String getUrl() {
        return url;
    }

    public String getToken() {
        return token;
    }
}
