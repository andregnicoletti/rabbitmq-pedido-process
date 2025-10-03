package com.nicoletti.processamento.consumer;

import com.nicoletti.processamento.config.RabbitConfig;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
public class ProcessamentoConsumer {

    @RabbitListener(queues = RabbitConfig.QUEUE)
    public void handle(@Payload Message message) {
        String json = new String(message.getBody(), java.nio.charset.StandardCharsets.UTF_8);
        System.out.println("consumer: " + json);
    }

}
