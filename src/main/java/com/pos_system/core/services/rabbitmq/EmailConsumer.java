package com.pos_system.core.services.rabbitmq;

import com.pos_system.api.config.RabbitMQConfig;
import com.pos_system.core.dtos.email.EmailMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailConsumer {
    private final JavaMailSender mailSender;

    @RabbitListener(queues = RabbitMQConfig.EMAIL_QUEUE)
    public void consume(EmailMessage message) {
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setTo(message.getTo());
        msg.setSubject(message.getSubject());
        msg.setText(message.getContent());

        mailSender.send(msg);
    }
}
