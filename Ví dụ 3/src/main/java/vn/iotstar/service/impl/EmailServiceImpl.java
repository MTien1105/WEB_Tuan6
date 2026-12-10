package vn.iotstar.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import vn.iotstar.service.EmailService;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {
    private final JavaMailSender mailSender;

    @Override
    public void sendOtp(String email, String otp, String subject) {
        log.info("=== [OTP] Email: {} | Subject: {} | Mã OTP: {} ===", email, subject, otp);
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject(subject);
            message.setText("""
                    Xin chào,

                    Mã OTP của bạn là: %s

                    OTP có hiệu lực trong 5 phút và chỉ sử dụng một lần.
                    Không chia sẻ mã này cho người khác.
                    """.formatted(otp));
            mailSender.send(message);
        } catch (Exception e) {
            log.warn("Không gửi được email SMTP tới {} ({}). Hãy dùng mã OTP in ở console trên để test hoặc cấu hình lại MAIL_USERNAME/MAIL_PASSWORD trong .env.", email, e.getMessage());
        }
    }
}
