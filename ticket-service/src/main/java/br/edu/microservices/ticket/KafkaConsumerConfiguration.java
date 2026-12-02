package br.edu.microservices.ticket;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.listener.CommonErrorHandler;
import org.springframework.kafka.listener.CommonContainerStoppingErrorHandler;

@Configuration
public class KafkaConsumerConfiguration {
    @Bean CommonErrorHandler pararConsumoSemDescartarEvento() {
        return new CommonContainerStoppingErrorHandler();
    }
}
