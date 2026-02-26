package org.example.classattendance.service;

import org.example.classattendance.config.RabbitMQConfig;
import org.example.classattendance.dto.AttendanceUpdateMessage;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class MessagingService {

    private final RabbitTemplate rabbitTemplate;

    public MessagingService(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishAttendanceUpdate(AttendanceUpdateMessage message) {
        rabbitTemplate.convertAndSend(RabbitMQConfig.ATTENDANCE_QUEUE, message);
    }
}

