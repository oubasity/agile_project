package com.umi.reporting.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String QUEUE_REPORTING = "reporting_queue";
    public static final String EXCHANGE_AGILE = "agile_exchange";
    public static final String ROUTING_KEY_TASK = "task.#";
    public static final String ROUTING_KEY_TIME = "time.#";

    @Bean
    public Queue queue() {
        return new Queue(QUEUE_REPORTING);
    }

    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(EXCHANGE_AGILE);
    }

    @Bean
    public Binding bindingTask(Queue queue, TopicExchange exchange) {
        return BindingBuilder.bind(queue).to(exchange).with(ROUTING_KEY_TASK);
    }

    @Bean
    public Binding bindingTime(Queue queue, TopicExchange exchange) {
        return BindingBuilder.bind(queue).to(exchange).with(ROUTING_KEY_TIME);
    }

    @Bean
    public MessageConverter converter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public AmqpTemplate template(ConnectionFactory connectionFactory) {
        final RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(converter());
        return rabbitTemplate;
    }
}
