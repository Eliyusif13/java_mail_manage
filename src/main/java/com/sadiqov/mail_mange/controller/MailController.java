package com.sadiqov.mail_mange.controller;

import com.sadiqov.mail_mange.dto.EmailRequest;
import com.sadiqov.mail_mange.service.MailService;
import jakarta.mail.Message;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/email")
public class MailController {


    private final MailService mailService;

    public MailController(MailService mailService) {
        this.mailService = mailService;
    }

    @PostMapping("/send")
    public String sendEmail(@RequestBody EmailRequest request) {
        try {
            mailService.sendEmail(request.getTo(), request.getSubject(), request.getText());
            return "E-poçt uğurla göndərildi!";
        } catch (Exception e) {
            return "E-poçt göndərilə bilmədi: " + e.getMessage();
        }
    }

    @PostMapping("/manage")
    public String manageEmail(
            @RequestParam String action, @RequestBody EmailRequest request) {

        try {
            mailService.connect("imap.gmail.com", 993, "sadiqovalim2000@gmail.com", "xcmfshbhebbklwjf", true);
            mailService.openInbox("INBOX");

            switch (action.toLowerCase()) {
                case "markasread":
                    Message[] unreadMessages = mailService.fetchUnread();
                    for (Message message : unreadMessages) {
                        mailService.markAsRead(message);
                    }
                    System.out.println("Butun mesajlar oxxundu ...");
                    break;

                case "move":
                    Message[] messagesToMove = mailService.fetchUnread();
                    for (Message message : messagesToMove) {
                        mailService.moveToFolder(message, "Processed");
                    }
                    break;

                case "delete":
                    int removed = mailService.delete();
                    return removed + " read message(s) deleted";

                default:
                    return "Invalid action specified!";
            }
            return "Email əməliyyatı uğurla başa çatdı!";
        } catch (Exception e) {
            return "Xəta baş verdi: " + e.getMessage();
        }
    }
}
