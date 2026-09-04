package com.sajhanews.api.helpers;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

@Component
public class EmailHelper {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;

    public EmailHelper(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendPasswordResetOtp(String toEmail, String username, String otpCode) {
        String resetLink = frontendUrl.replaceAll("/+$", "") + "/admin/reset-password?otp=" + otpCode;

        String htmlBody = """
            <div style="font-family: Arial, sans-serif; max-width: 540px; margin: 0 auto; padding: 28px; border: 1px solid #e2e8f0; border-radius: 12px; background-color: #ffffff;">
              <h2 style="color: #0f172a; margin-top: 0;">Your Password Reset OTP</h2>
              <p style="color: #475569; line-height: 1.6;">
                Hello <strong>%s</strong>,
              </p>
              <p style="color: #475569; line-height: 1.6;">
                Use the 6-digit OTP code below to reset your Sajha News Admin password. This code expires in <strong>10 minutes</strong>.
              </p>
              <div style="margin: 24px 0; text-align: center;">
                <span style="display: inline-block; background-color: #fff7ed; color: #ea580c; border: 1px solid #fed7aa; font-family: monospace; font-size: 32px; font-weight: 800; letter-spacing: 8px; padding: 14px 28px; border-radius: 10px;">
                  %s
                </span>
              </div>
              <p style="text-align: center; margin: 20px 0;">
                <a href="%s" style="display: inline-block; background-color: #f97316; color: #ffffff; text-decoration: none; font-weight: 700; padding: 11px 22px; border-radius: 8px;">
                  Open Reset Password Page
                </a>
              </p>
              <p style="color: #94a3b8; font-size: 12px; margin-top: 24px;">
                If you did not request this OTP, you can safely ignore this email.
              </p>
            </div>
            """.formatted(username, otpCode, resetLink);

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Sajha News - Password Reset OTP: " + otpCode);
            helper.setText(htmlBody, true);
            mailSender.send(message);
        } catch (MessagingException e) {
            throw new IllegalStateException("Failed to send OTP email.", e);
        }
    }
}
