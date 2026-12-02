package br.edu.microservices.financial;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.listener.CommonErrorHandler;
import org.springframework.kafka.listener.CommonContainerStoppingErrorHandler;

@Configuration
public class KafkaConsumerConfiguration {
    @Bean
    CommonErrorHandler pararConsumoSemDescartarMensagem() {
        // One attempt per delivery; failed records require operational correction/restart.
        return new CommonContainerStoppingErrorHandler();
    }
}
