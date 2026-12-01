package ma.enset.ecommerce.analytics;

import ma.enset.ecommerce.common.event.OrderCreatedIntegrationEvent;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.common.utils.Bytes;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.Grouped;
import org.apache.kafka.streams.kstream.KStream;
import org.apache.kafka.streams.kstream.KTable;
import org.apache.kafka.streams.kstream.Materialized;
import org.apache.kafka.streams.kstream.Produced;
import org.apache.kafka.streams.kstream.TimeWindows;
import org.apache.kafka.streams.kstream.Windowed;
import org.apache.kafka.streams.state.WindowStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.support.serializer.JsonSerde;
import org.apache.kafka.streams.StreamsBuilder;

import java.time.Duration;

@Configuration
public class OrderAnalyticsTopology {
    private static final String AGGREGATE_STORE = "orders-count-and-total-by-five-seconds";

    @Bean
    public KStream<String, AnalyticsWindowResult> orderAnalyticsStream(
            StreamsBuilder streamsBuilder,
            @Value("${analytics.topic.orders:orders.created}") String inputTopic,
            @Value("${analytics.topic.results:orders.analytics.5s}") String outputTopic,
            @Value("${analytics.window.duration-ms:5000}") long windowDurationMs) {
        JsonSerde<OrderCreatedIntegrationEvent> eventSerde =
                new JsonSerde<>(OrderCreatedIntegrationEvent.class);
        JsonSerde<OrderWindowAggregate> aggregateSerde = new JsonSerde<>(OrderWindowAggregate.class);
        JsonSerde<AnalyticsWindowResult> resultSerde = new JsonSerde<>(AnalyticsWindowResult.class);

        KTable<Windowed<String>, OrderWindowAggregate> aggregate = streamsBuilder
                .stream(inputTopic, Consumed.with(Serdes.String(), eventSerde))
                .selectKey((orderId, event) -> "all-orders")
                .groupByKey(Grouped.with(Serdes.String(), eventSerde))
                .windowedBy(TimeWindows.ofSizeWithNoGrace(Duration.ofMillis(windowDurationMs)))
                .aggregate(
                        OrderWindowAggregate::empty,
                        (key, event, current) -> current.add(event),
                        Materialized.<String, OrderWindowAggregate, WindowStore<Bytes, byte[]>>as(AGGREGATE_STORE)
                                .withKeySerde(Serdes.String())
                                .withValueSerde(aggregateSerde));

        KStream<String, AnalyticsWindowResult> results = aggregate.toStream()
                .map((windowedKey, value) -> KeyValue.pair(
                        windowedKey.key() + "@" + windowedKey.window().start(),
                        new AnalyticsWindowResult(value.orderCount(), value.totalAmount(),
                                windowedKey.window().start(), windowedKey.window().end())));
        results.to(outputTopic, Produced.with(Serdes.String(), resultSerde));
        return results;
    }
}
