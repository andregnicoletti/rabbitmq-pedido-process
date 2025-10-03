package com.nicoletti.processamento.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração mínima do RabbitMQ:
 * - Declara um TopicExchange (ponto de entrada para publicações)
 * - Declara uma Queue durável (persiste após restart do broker)
 * - Cria o Binding (regra que liga exchange -> queue via routing key)
 * - Define conversor JSON para serializar/deserializar mensagens
 *
 * Observações importantes:
 *  - As declarações são idempotentes: se já existem com os mesmos parâmetros, o broker mantém.
 *  - Producer publica em EXCHANGE com ROUTING_KEY; Consumer consome da QUEUE.
 *  - TopicExchange permite padrões ('*' e '#'), mas aqui usamos chave literal.
 */
@Configuration
public class RabbitConfig {

    /** Nome do exchange. Producers publicam aqui. */
    public static final String EXCHANGE = "pedido.exchange";

    /** Nome da fila. Listeners consomem daqui. */
    public static final String QUEUE = "pedido.queue";

    /**
     * Routing key usada pelo producer e pelo binding.
     * Tudo que chegar ao exchange com esta chave será roteado para a fila.
     */
    public static final String ROUTING_KEY = "pedido.created";

    /**
     * Cria um TopicExchange:
     * - durable = true  -> sobrevive a reinícios do broker
     * - autoDelete = false -> não apaga automaticamente quando ficar sem bindings
     */
    @Bean
    public TopicExchange pedidoExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    /**
     * Cria uma fila durável:
     * - durable = true  -> mensagens persistem no disco
     * - exclusive = false -> acessível por múltiplas conexões
     * - autoDelete = false -> não é removida automaticamente
     *
     * Dica: se quiser DLQ, adicione argumentos aqui (x-dead-letter-exchange/key).
     */
    @Bean
    public Queue pedidoQueue() {
        return QueueBuilder.durable(QUEUE).build();
    }

    /**
     * Binding: conecta a fila ao exchange usando a routing key.
     * Com TopicExchange, você poderia usar padrões:
     *   .with("pedido.*")  // created, updated, etc.
     *   .with("pedido.#")  // qualquer coisa que comece com 'pedido.'
     */
    @Bean
    public Binding pedidoBinding(Queue pedidoQueue, TopicExchange pedidoExchange) {
        return BindingBuilder
                .bind(pedidoQueue)
                .to(pedidoExchange)
                .with(ROUTING_KEY);
    }

    /**
     * Conversor JSON para o Spring AMQP:
     * - Producer: serializa seu DTO em JSON ao enviar
     * - Consumer: desserializa de JSON para seu DTO no @RabbitListener
     */
    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
