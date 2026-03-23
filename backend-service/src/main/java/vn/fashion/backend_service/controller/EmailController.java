package vn.fashion.backend_service.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.fashion.backend_service.service.EmailService;

import java.io.IOException;

@RestController
@RequiredArgsConstructor
@Slf4j(topic = "Email-Controller")
public class EmailController {
    private final EmailService emailService;

    @GetMapping("/send-email")
    public String sendEmail(@RequestParam String toEmail,
                            @RequestParam String subject,
                            @RequestParam String body) {
        return emailService.sendEmail(toEmail, subject, body);
    }

    @GetMapping("/verify-email")
    public void emailVerify(@RequestParam String toEmail, String name) throws IOException {
        log.info("Verifying email ");
        emailService.emailVerification(toEmail, name);
    }
}
