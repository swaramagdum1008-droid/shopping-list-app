package com.example.shopping.service;

import com.example.shopping.dto.ItemDto;
import com.example.shopping.dto.ListResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import com.example.shopping.exception.EmailSendException;

import java.text.NumberFormat;
import java.util.Locale;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final ShoppingService shopping;
    private final String from;

    public EmailService(JavaMailSender mailSender, ShoppingService shopping, @Value("${app.mail.from}") String from) {
        this.mailSender = mailSender;
        this.shopping = shopping;
        this.from = from;
    }

    public void shareList(String username, String to) {
        ListResponse list = shopping.getList(username);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject("Shopping list shared with you");
        message.setText(buildBody(username, list));
        try {
            mailSender.send(message);
        } catch (MailException e) {
            throw new EmailSendException(e);
        }
    }

    public static String buildBody(String username, ListResponse list) {
        NumberFormat money = NumberFormat.getCurrencyInstance(Locale.UK);
        StringBuilder sb = new StringBuilder("Shopping list\n\n");
        if (list.items().isEmpty()) {
            sb.append("(the list is empty)\n");
        }
        for (ItemDto item : list.items()) {
            sb.append(item.purchased() ? "[x] " : "[ ] ")
              .append(item.name())
              .append(" x").append(item.quantity())
              .append(" - ").append(money.format(item.price())).append("\n");
        }
        sb.append("\nTotal: ").append(money.format(list.total()));
        if (list.spendingLimit() != null) {
            sb.append(" (limit ").append(money.format(list.spendingLimit())).append(")");
        }
        return sb.append("\n").toString();
    }
}
