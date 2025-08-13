package com.sadiqov.mail_mange.service;

import jakarta.mail.*;
import jakarta.mail.Flags.Flag;
import jakarta.mail.search.FlagTerm;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.Properties;

@Service
public class MailService {

    private Store store;
    private Folder inbox;
    private final JavaMailSender sender;

    public MailService(JavaMailSender sender) {
        this.sender = sender;
    }


    public void sendEmail(String to, String subject, String text)  {
        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom("sadiqovalim2000@gamil.com");
        message.setTo(to);
        message.setText(text);
        message.setSubject(subject);
        sender.send(message);
    }


    public void connect(String host, int port, String user, String pass, boolean ssl) throws Exception {
        Properties props = new Properties();
        props.put("mail.store.protocol", "imap");
        props.put("mail.imap.port", ssl ? "993" : String.valueOf(port));
        props.put("mail.imap.starttls.enable", "true");
        props.put("mail.imap.ssl.enable", String.valueOf(ssl));
        props.put("mail.imap.ssl.trust", "*");
        props.put("mail.imap.skipTrash", "true");
        Session session = Session.getInstance(props);
        store = session.getStore("imap");
        store.connect(host, user, pass);
    }



    public void openInbox(String folderName) throws Exception {
        inbox = store.getFolder(folderName);
        if (inbox == null || !inbox.exists()) {
            throw new MessagingException("Folder tapılmadı: " + folderName);
        }
        inbox.open(Folder.READ_WRITE);
    }

    public Message[] fetchUnread() throws Exception {
        if (inbox == null || !inbox.isOpen()) openInbox("INBOX");
        Flags seen = new Flags(Flag.SEEN);
        FlagTerm unseenFlagTerm = new FlagTerm(seen, false);
        return inbox.search(unseenFlagTerm);
    }

    public void markAsRead(Message message) throws Exception {
        message.setFlag(Flag.SEEN, true);
    }


    public void moveToFolder(Message message, String targetFolder) throws Exception {
        Folder dest = store.getFolder(targetFolder);
        if (!dest.exists()) dest.create(Folder.HOLDS_MESSAGES);
        dest.open(Folder.READ_WRITE);
        inbox.copyMessages(new Message[]{message}, dest);
        message.setFlag(Flag.DELETED, true);
        inbox.expunge();
        dest.close();
    }

    public int delete() throws MessagingException {
        ensureInboxOpen();

        Flags seen = new Flags(Flags.Flag.SEEN);
        FlagTerm seenFlagTerm = new FlagTerm(seen, true);
        Message[] readMessages = inbox.search(seenFlagTerm);

        if (readMessages == null || readMessages.length == 0)
            return 0;

        int cnt = 0;
        for (Message m : readMessages) {
            if (m != null && !m.isExpunged()) {
                m.setFlag(Flags.Flag.DELETED, true);
                cnt++;
            }
        }
        if (cnt > 0) inbox.expunge();

        try {
            String name = inbox.getFullName();
            inbox.close(true);
            inbox = store.getFolder(name);
            inbox.open(Folder.READ_WRITE);
        } catch (Exception ignored) { }

        return cnt;
    }

    public void ensureInboxOpen() throws MessagingException {
        if (inbox == null) {
            throw new MessagingException("Inbox açılmayıb. Əvvəl connect və openInbox çağırılmalıdır.");
        }
        if (!inbox.isOpen()) {
            inbox.open(Folder.READ_WRITE);
        }
    }
}
