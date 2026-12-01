package ma.enset.ecommerce.order.integration;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import ma.enset.ecommerce.common.event.OrderCreatedIntegrationEvent;
import ma.enset.ecommerce.order.domain.OrderLineData;
import ma.enset.ecommerce.order.event.OrderCreatedEvent;
import org.axonframework.eventhandling.EventHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class OrderIntegrationEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(OrderIntegrationEventPublisher.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String topicName;

    public OrderIntegrationEventPublisher(KafkaTemplate<String, String> kafkaTemplate,
                                          ObjectMapper objectMapper,
                                          @Value("${analytics.topic.orders:orders.created}") String topicName) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.topicName = topicName;
    }

    @EventHandler
    public void on(OrderCreatedEvent event) {
        BigDecimal totalAmount = event.lines().stream()
                .map(OrderIntegrationEventPublisher::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        OrderCreatedIntegrationEvent integrationEvent = new OrderCreatedIntegrationEvent(
                event.orderId(), event.customerId(), event.orderDate(), totalAmount);
        try {
            String payload = objectMapper.writeValueAsString(integrationEvent);
            kafkaTemplate.send(topicName, event.orderId().toString(), payload)
                    .whenComplete((result, error) -> {
                        if (error != null) {
                            log.error("Failed to publish order {} to Kafka topic {}", event.orderId(), topicName,
                                    error);
                        }
                    });
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not serialize order integration event", exception);
        }
    }

    private static BigDecimal lineTotal(OrderLineData line) {
        return line.unitPrice()
                .multiply(BigDecimal.valueOf(line.quantity()))
                .multiply(BigDecimal.ONE.subtract(line.discountPercent().movePointLeft(2)))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
