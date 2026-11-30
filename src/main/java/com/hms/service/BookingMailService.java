package com.hms.service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.*;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class BookingMailService {
    private static final Logger log = LoggerFactory.getLogger(BookingMailService.class);
    private final JavaMailSender mail;
    private final String sender;
    public BookingMailService(JavaMailSender mail, @Value("${spring.mail.username:}") String sender) {
        this.mail = mail; this.sender = sender;
    }
    public boolean sendBookingEmail(String email, String name, String dept, String dateVal,
            String time, String slot, String disease, String number) {
        try {
            var message = mail.createMimeMessage();
            var helper = new MimeMessageHelper(message, "UTF-8");
            helper.setFrom(sender);
            helper.setTo(email);
            helper.setSubject("✅ Appointment Confirmed — HMS");
            String html = """

        <div style="font-family:Arial,sans-serif; max-width:600px; margin:auto;
                    border:1px solid #ddd; border-radius:8px; overflow:hidden;">

          <div style="background:#343a40; padding:20px; text-align:center;">
            <h2 style="color:white; margin:0;">🏥 Hospital Management System</h2>
          </div>

          <div style="padding:30px;">
            <h3 style="color:#28a745;">Appointment Confirmed!</h3>
            <p>Dear <strong>{name}</strong>,</p>
            <p>Your appointment has been successfully booked. Here are your details:</p>

            <table style="width:100%; border-collapse:collapse; margin:20px 0;">
              <tr style="background:#f8f9fa;">
                <td style="padding:10px; border:1px solid #ddd;"><strong>Name</strong></td>
                <td style="padding:10px; border:1px solid #ddd;">{name}</td>
              </tr>
              <tr>
                <td style="padding:10px; border:1px solid #ddd;"><strong>Department</strong></td>
                <td style="padding:10px; border:1px solid #ddd;">{dept}</td>
              </tr>
              <tr style="background:#f8f9fa;">
                <td style="padding:10px; border:1px solid #ddd;"><strong>Date</strong></td>
                <td style="padding:10px; border:1px solid #ddd;">{date_val}</td>
              </tr>
              <tr>
                <td style="padding:10px; border:1px solid #ddd;"><strong>Time</strong></td>
                <td style="padding:10px; border:1px solid #ddd;">{time}</td>
              </tr>
              <tr style="background:#f8f9fa;">
                <td style="padding:10px; border:1px solid #ddd;"><strong>Slot</strong></td>
                <td style="padding:10px; border:1px solid #ddd;">{slot}</td>
              </tr>
              <tr>
                <td style="padding:10px; border:1px solid #ddd;"><strong>Disease / Reason</strong></td>
                <td style="padding:10px; border:1px solid #ddd;">{disease}</td>
              </tr>
              <tr style="background:#f8f9fa;">
                <td style="padding:10px; border:1px solid #ddd;"><strong>Contact</strong></td>
                <td style="padding:10px; border:1px solid #ddd;">{number}</td>
              </tr>
            </table>

            <p style="color:#6c757d; font-size:14px;">
              Please arrive <strong>10 minutes</strong> before your scheduled time.<br>
              Carry a valid ID and any previous medical records.
            </p>

            <div style="background:#fff3cd; padding:15px; border-radius:5px;
                        border-left:4px solid #ffc107; margin-top:20px;">
              <strong>⚠️ Note:</strong> If you need to cancel or reschedule,
              please contact us at least 2 hours before your appointment.
            </div>
          </div>

          <div style="background:#f8f9fa; padding:15px; text-align:center;
                      color:#6c757d; font-size:12px;">
            This is an automated message from HMS. Please do not reply to this email.
          </div>

        </div>
        
                """;
            // A matcher avoids interpreting replacement text as additional placeholders.
            var values = java.util.Map.of("name", name, "dept", dept, "date_val", dateVal,
                    "time", time, "slot", slot, "disease", disease, "number", number);
            var matcher = java.util.regex.Pattern.compile("\\{(name|dept|date_val|time|slot|disease|number)\\}").matcher(html);
            html = matcher.replaceAll(match -> java.util.regex.Matcher.quoteReplacement(values.get(match.group(1))));
            helper.setText(html, true);
            mail.send(message);
            return true;
        } catch (Exception e) {
            log.warn("Email error: {}", e.getClass().getSimpleName());
            return false;
        }
    }
}
