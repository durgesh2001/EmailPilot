package com.email.EmailPilot.service;


import com.email.EmailPilot.dto.EmailAnalysisResult;
import com.email.EmailPilot.model.SupportTicket;
import com.email.EmailPilot.Repository.TicketRepository;
import jakarta.mail.*;
import jakarta.mail.search.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Properties;

@Slf4j
@Service
@RequiredArgsConstructor
@EnableScheduling
public class EmailWorker {

    private final TicketRepository ticketRepository;
    private final AIService aiService;

    @Value("${mail.imap.host}") private String host;
    @Value("${mail.imap.port}") private String port;
    @Value("${mail.imap.username}") private String username;
    @Value("${mail.imap.password}") private String password;

    @Scheduled(fixedRate = 30000)
    public void processIncomingMailboxLogs() {
        if (username.contains("your-business-email") || username.isEmpty()) {
            return; // Clean bypass loop if properties parameters are unconfigured
        }

        log.info("Running standard unread email triage evaluation sweep...");
        Properties props = new Properties();
        props.put("mail.imap.ssl.enable", "true");
        System.out.println("Entry mail Session: ");

        try {
            System.out.println("Try mail Session: ");
            Session session = Session.getInstance(props);
            Store store = session.getStore("imap");
            store.connect(host, Integer.parseInt(port), username, password);
            System.out.println("Store: "+store);

            Folder inbox = store.getFolder("INBOX");
            inbox.open(Folder.READ_WRITE);


            // Fetch all messages that haven't been read/seen yet
            //FlagTerm unreadTerm= new FlagTerm(new Flags(Flags.Flag.SEEN), false);
            //Message[] unreadMessages = inbox.search(unreadTerm);
            Message[] unreadMessages = inbox.getMessages();
            System.out.println("Lenth-: "+unreadMessages.length);
            for (Message message : unreadMessages) {
                String subject = message.getSubject() != null ? message.getSubject() : "No Subject Logged";
                System.out.println("message: "+message);
                if (matchesFilterCriteria(subject)) {
                    String body = parseEmailTextStructure(message);
                    System.out.println("mail subject: " +body);

                    java.util.Date emailRemoteDate = message.getReceivedDate();
                    if (emailRemoteDate == null) {
                        emailRemoteDate = message.getSentDate(); // Fallback if internal server headers are masked
                    }

                    // Convert java.util.Date to java.time.LocalDateTime
                    java.time.LocalDateTime actualEmailTime = emailRemoteDate != null
                            ? emailRemoteDate.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDateTime()
                            : java.time.LocalDateTime.now(); // Safe absolute baseline fallback

                    // Single unified LLM analysis call
                    EmailAnalysisResult analysis = aiService.analyzeEmailPayload(subject, body);
                    String groundedKbContext = aiService.searchKnowledgeBase(subject + " " + body);
                    String generatedReplyDraft = aiService.generateDraftReply(body, analysis.getSentiment(), groundedKbContext);

                    SupportTicket ticket = SupportTicket.builder()
                            .senderAddress(message.getFrom()[0].toString())
                            .subject(subject)
                            .bodyContent(body)
                            .sentimentStatus(analysis.getSentiment())
                            .priorityTier(analysis.getPriority())
                            .extractedPhone(analysis.getExtractedPhone())
                            .extractedAltEmail(analysis.getExtractedAltEmail())
                            .keyRequirements(analysis.getKeyRequirements())
                            .aiGeneratedDraft(generatedReplyDraft)
                            .isResolved(false)
                            .receivedAt(actualEmailTime)
                            .build();

                    ticketRepository.save(ticket);
                    log.info("Persisted AI Categorized Support Ticket Reference ID: {}", ticket.getId());
                }
                // Flag message state to read to prevent dual-processing cycles
                message.setFlag(Flags.Flag.SEEN, true);
            }
            inbox.close(true);
            store.close();
        } catch (Exception e) {
            log.error("Exception thrown processing target remote mail inbox state: ", e);
        }
        System.out.println("Exit mail Session: ");
    }

    private boolean matchesFilterCriteria(String subject) {
        String lower = subject.toLowerCase();
        return lower.contains("support") || lower.contains("query") || lower.contains("request") || lower.contains("help");
    }

    private String parseEmailTextStructure(Part p) throws Exception {
        if (p.isMimeType("text/plain")) {
            return p.getContent().toString();
        } else if (p.isMimeType("multipart/*")) {
            Multipart mp = (Multipart) p.getContent();
            if (mp.getCount() > 0) {
                return parseEmailTextStructure(mp.getBodyPart(0));
            }
        }
        return "Empty Text Email Payload Body Asset";
    }
}