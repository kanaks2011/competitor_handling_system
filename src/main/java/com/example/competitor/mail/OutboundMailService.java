package com.example.competitor.mail;

import java.util.List;

public interface OutboundMailService {

    void sendHtml(List<String> recipients, String subject, String htmlBody);
}
