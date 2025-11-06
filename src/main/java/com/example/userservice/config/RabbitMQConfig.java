package com.example.userservice.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // Configuración para usuarios (existente)
    @Value("${app.rabbitmq.queue}")
    String userQueueName;

    @Value("${app.rabbitmq.exchange}")
    String exchange;

    @Value("${app.rabbitmq.routingkey}")
    private String userRoutingkey;
    
    // Configuración para estudiantes (nueva)
    @Value("${app.rabbitmq.student.queue:student-queue}")
    String studentQueueName;
    
    @Value("${app.rabbitmq.student.routingkey:student.notification}")
    private String studentRoutingkey;

    // Cola para usuarios (existente)
    @Bean
    Queue userQueue() {
        return new Queue(userQueueName, true);
    }
    
    // Cola para estudiantes (nueva)
    @Bean
    Queue studentQueue() {
        return new Queue(studentQueueName, true);
    }

    @Bean
    TopicExchange exchange() {
        return new TopicExchange(exchange);
    }

    // Binding para usuarios (existente)
    @Bean
    Binding userBinding(Queue userQueue, TopicExchange exchange) {
        return BindingBuilder.bind(userQueue).to(exchange).with(userRoutingkey);
    }
    
    // Binding para estudiantes (nuevo)
    @Bean
    Binding studentBinding(Queue studentQueue, TopicExchange exchange) {
        return BindingBuilder.bind(studentQueue).to(exchange).with(studentRoutingkey);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        final RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }
}