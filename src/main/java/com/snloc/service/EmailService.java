package com.snloc.service;

public interface EmailService {
    void sendVerificationEmail(String to, String link);

	void sendEmail(String to, String subject, String body);

	void sendHtmlEmail(String to, String subject, String htmlContent);
}
