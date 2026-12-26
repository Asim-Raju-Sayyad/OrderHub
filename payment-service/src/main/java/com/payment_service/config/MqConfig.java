package com.payment_service.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MqConfig {

    public static final String DLX_EXCHANGE = "orderhub.dlx";

    @Value("${rabbitmq.payment.queue}")
    private String paymentQueue;

    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(DLX_EXCHANGE);
    }

    @Bean
    public Queue paymentDeadLetterQueue() {
        return QueueBuilder.durable(paymentQueue + ".dlq").build();
    }

    @Bean
    public Binding paymentDlqBinding() {
        return BindingBuilder.bind(paymentDeadLetterQueue())
                .to(deadLetterExchange())
                .with("payment.dlq");
    }
}
