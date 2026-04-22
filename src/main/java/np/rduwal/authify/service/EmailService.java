package np.rduwal.authify.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender javaMailSender;

    @Value("${spring.mail.properties.mail.smtp.from}")
    private String fromEmail;

    public void sendWelcomeMail(String toEmail, String name) throws MessagingException {
        MimeMessage message = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(fromEmail);
        helper.setTo(toEmail);
        helper.setSubject("Welcome to Authify");
        helper.setText(buildWelcomeEmailHtml(name, toEmail), true);

        javaMailSender.send(message);
    }

    private String buildWelcomeEmailHtml(String name, String email) {
        return """
            <!DOCTYPE html>
            <html>
            <body style="margin:0;padding:0;background:#e8e8e6;font-family:Arial,sans-serif;">
              <table width="100%%" cellpadding="0" cellspacing="0">
                <tr><td align="center" style="padding:2.5rem;">
                  <table width="580" cellpadding="0" cellspacing="0" style="border-radius:8px;overflow:hidden;">

                    <tr><td style="background:#0f0f0f;padding:1.25rem 2rem;">
                      <table width="100%%" cellpadding="0" cellspacing="0">
                        <tr>
                          <td style="font-size:15px;font-weight:500;color:#fff;letter-spacing:0.02em;">AUTHIFY</td>
                          <td align="right" style="font-size:11px;color:#888;letter-spacing:0.06em;">SECURE · RELIABLE · FAST</td>
                        </tr>
                      </table>
                    </td></tr>

                    <tr><td style="background:#1a1a2e;padding:3rem 2rem;">
                      <p style="font-size:11px;color:#6c7aff;letter-spacing:0.12em;text-transform:uppercase;margin:0 0 1rem;">Account Confirmed</p>
                      <h1 style="font-size:26px;font-weight:500;color:#fff;margin:0 0 1rem;line-height:1.3;">Welcome aboard, %s</h1>
                      <p style="font-size:14px;color:#a0a0b8;line-height:1.8;margin:0 0 2rem;">Your Authify account is active and ready to use. We've set up everything you need to get started securely.</p>
                      <a href="http://localhost:3000/dashboard" style="display:inline-block;background:#6c7aff;color:#fff;font-size:13px;font-weight:500;padding:11px 24px;border-radius:6px;text-decoration:none;">Access your account →</a>
                    </td></tr>

                    <tr><td style="background:#ffffff;padding:2rem;border-left:1px solid #e0e0e0;border-right:1px solid #e0e0e0;">
                      <p style="font-size:11px;color:#888;letter-spacing:0.1em;text-transform:uppercase;margin:0 0 1.25rem;">Account summary</p>
                      <table width="100%%" cellpadding="0" cellspacing="0" style="font-size:13px;">
                        <tr><td style="padding:10px 0;color:#888;border-bottom:1px solid #e8e8e8;">Account holder</td>
                            <td align="right" style="padding:10px 0;color:#111;font-weight:500;border-bottom:1px solid #e8e8e8;">%s</td></tr>
                        <tr><td style="padding:10px 0;color:#888;border-bottom:1px solid #e8e8e8;">Email address</td>
                            <td align="right" style="padding:10px 0;color:#111;font-weight:500;border-bottom:1px solid #e8e8e8;">%s</td></tr>
                        <tr><td style="padding:10px 0;color:#888;border-bottom:1px solid #e8e8e8;">Account status</td>
                            <td align="right" style="padding:10px 0;border-bottom:1px solid #e8e8e8;">
                              <span style="background:#f0fdf4;color:#16a34a;font-size:11px;font-weight:500;padding:3px 10px;border-radius:20px;">ACTIVE</span>
                            </td></tr>
                        <tr><td style="padding:10px 0;color:#888;">Verification</td>
                            <td align="right" style="padding:10px 0;">
                              <span style="background:#fff7ed;color:#c2410c;font-size:11px;font-weight:500;padding:3px 10px;border-radius:20px;">PENDING</span>
                            </td></tr>
                      </table>
                    </td></tr>

                    <tr><td style="background:#f8f8f6;padding:1.5rem 2rem;border:1px solid #e0e0e0;border-top:none;">
                      <p style="font-size:11px;color:#888;letter-spacing:0.08em;text-transform:uppercase;margin:0 0 1rem;">Next steps</p>
                      <p style="font-size:13px;color:#333;margin:0 0 10px;">① Verify your email address to unlock all features</p>
                      <p style="font-size:13px;color:#333;margin:0 0 10px;">② Complete your profile to personalize your experience</p>
                      <p style="font-size:13px;color:#333;margin:0;">③ Enable two-factor authentication for added security</p>
                    </td></tr>

                    <tr><td style="background:#0f0f0f;padding:1.25rem 2rem;">
                      <table width="100%%" cellpadding="0" cellspacing="0">
                        <tr>
                          <td style="font-size:11px;color:#555;">© 2026 Authify. All rights reserved.</td>
                          <td align="right">
                            <a href="#" style="font-size:11px;color:#555;text-decoration:none;margin-left:16px;">Privacy</a>
                            <a href="#" style="font-size:11px;color:#555;text-decoration:none;margin-left:16px;">Terms</a>
                            <a href="#" style="font-size:11px;color:#555;text-decoration:none;margin-left:16px;">Unsubscribe</a>
                          </td>
                        </tr>
                      </table>
                    </td></tr>

                  </table>
                </td></tr>
              </table>
            </body>
            </html>
        """.formatted(name, name, email);
    }


    public void sendVerifyOtpMail(String toEmail, String name, String otp) throws MessagingException {
        MimeMessage message = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        helper.setFrom(fromEmail);
        helper.setTo(toEmail);
        helper.setSubject("Verify your account");
        helper.setText(buildOtpEmailHtml(name, otp, "verify"), true);
        javaMailSender.send(message);
    }

    public void sendResetPasswordOtpMail(String toEmail, String name, String otp) throws MessagingException {
        MimeMessage message = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        helper.setFrom(fromEmail);
        helper.setTo(toEmail);
        helper.setSubject("Reset your password: ");
        helper.setText(buildOtpEmailHtml(name, otp, "reset"), true);
        javaMailSender.send(message);
    }

    private String buildOtpEmailHtml(String name, String otp, String type) {
        boolean isReset = type.equals("reset");
        String expiry = java.time.LocalTime.now().plusMinutes(5)
                .format(java.time.format.DateTimeFormatter.ofPattern("hh:mm a"));

        return """
        <!DOCTYPE html>
        <html>
        <body style="margin:0;padding:0;background:#f5f5f3;font-family:Arial,sans-serif;">
          <table width="100%%" cellpadding="0" cellspacing="0">
            <tr><td align="center" style="padding:2rem;">
              <table width="480" cellpadding="0" cellspacing="0" style="background:#fff;border-radius:8px;border:1px solid #e0e0e0;">
                <tr><td style="padding:1.25rem 2rem;border-bottom:1px solid #e0e0e0;">
                  <span style="font-size:15px;font-weight:500;color:#111;">AUTHIFY</span>
                </td></tr>
                <tr><td style="padding:2rem;">
                  <h2 style="font-size:18px;font-weight:500;color:#111;margin:0 0 0.5rem;">Hi %s,</h2>
                  <p style="font-size:13px;color:#555;margin:0 0 1.5rem;">%s</p>
                  <div style="background:#f8f8f6;border-radius:8px;padding:1.5rem;text-align:center;margin:0 0 1rem;">
                    <p style="font-size:32px;font-weight:500;color:#111;letter-spacing:0.4em;margin:0;">%s</p>
                  </div>
                  <p style="font-size:12px;color:#888;margin:0;">Expires at <strong>%s</strong>. %s</p>
                </td></tr>
                <tr><td style="padding:1rem 2rem;border-top:1px solid #e0e0e0;">
                  <p style="font-size:11px;color:#aaa;margin:0;">© 2026 Authify · Do not reply.</p>
                </td></tr>
              </table>
            </td></tr>
          </table>
        </body>
        </html>
    """.formatted(
                name,
                isReset ? "Use this code to reset your password." : "Use this code to verify your account.",
                otp,
                expiry,
                isReset ? "If you didn't request this, secure your account immediately." : "If this wasn't you, ignore this email."
        );
    }
}