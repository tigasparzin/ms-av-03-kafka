package br.edu.microservices.financial;

import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class ChamadoFinanceiroConsumer {
    private static final Logger log = LoggerFactory.getLogger(ChamadoFinanceiroConsumer.class);
    private final JsonMapper mapper;
    private final Validator validator;
    private final ChamadoFinanceiroService service;
    public ChamadoFinanceiroConsumer(JsonMapper mapper, Validator validator, ChamadoFinanceiroService service) {
        this.mapper = mapper;
        this.validator = validator;
        this.service = service;
    }

    @KafkaListener(id = "financial-chamados", topics = "${av03.topics.financeiro}", idIsGroup = false)
    public void consumir(ConsumerRecord<String, String> record) {
        try {
            ChamadoMensagem mensagem = mapper.readValue(record.value(), ChamadoMensagem.class);
            if (mensagem == null) throw new IllegalArgumentException("Mensagem ausente.");
            var violations = validator.validate(mensagem);
            if (!violations.isEmpty()) throw new ConstraintViolationException(violations);
            if (!mensagem.id().toString().equals(record.key())) {
                throw new IllegalArgumentException("Chave Kafka diferente do ID do chamado.");
            }
            boolean criado = service.receber(mensagem);
            log.info("Chamado financeiro {}: id={}, particao={}, offset={}",
                    criado ? "persistido" : "reentregue sem alteração", mensagem.id(), record.partition(), record.offset());
        } catch (RuntimeException exception) {
            log.error("Falha no consumo financeiro: topico={}, particao={}, offset={}, causa={}",
                    record.topic(), record.partition(), record.offset(), exception.getClass().getSimpleName());
            throw exception;
        }
    }
}
