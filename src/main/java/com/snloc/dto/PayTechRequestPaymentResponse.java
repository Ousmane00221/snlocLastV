package com.snloc.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PayTechRequestPaymentResponse {

    private int success;
    private String token;
    private String message;

    private String redirectUrl;

    public int getSuccess() { return success; }
    public void setSuccess(int success) { this.success = success; }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getRedirectUrl() { return redirectUrl; }

    @JsonProperty("redirect_url")
    public void setRedirectUrlFromSnake(String v) { this.redirectUrl = v; }

    @JsonProperty("redirectUrl")
    public void setRedirectUrlFromCamel(String v) { this.redirectUrl = v; }
}
