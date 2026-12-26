package com.email_service.configuration;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MqConfig {

    public static final String DLX_EXCHANGE = "orderhub.dlx";

    @Value("${oh.email.queue}")
    private String emailQueue;

    @Value("${oh.email.payment.queue}")
    private String paymentEmailQueue;

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory factory) {
        return new RabbitTemplate(factory);
    }

    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(DLX_EXCHANGE);
    }

    @Bean
    public Queue emailDeadLetterQueue() {
        return QueueBuilder.durable(emailQueue + ".dlq").build();
    }

    @Bean
    public Binding emailDlqBinding() {
        return BindingBuilder.bind(emailDeadLetterQueue())
                .to(deadLetterExchange())
                .with("email.dlq");
    }

    @Bean
    public Queue paymentEmailDeadLetterQueue() {
        return QueueBuilder.durable(paymentEmailQueue + ".dlq").build();
    }

    @Bean
    public Binding paymentEmailDlqBinding() {
        return BindingBuilder.bind(paymentEmailDeadLetterQueue())
                .to(deadLetterExchange())
                .with("email.payment.dlq");
    }
}
