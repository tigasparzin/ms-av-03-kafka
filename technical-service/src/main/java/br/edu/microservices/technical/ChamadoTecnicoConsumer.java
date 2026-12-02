package br.edu.microservices.technical;

import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class ChamadoTecnicoConsumer {
    private static final Logger log = LoggerFactory.getLogger(ChamadoTecnicoConsumer.class);
    private final JsonMapper mapper;
    private final Validator validator;
    private final ChamadoTecnicoService service;
    public ChamadoTecnicoConsumer(JsonMapper mapper, Validator validator, ChamadoTecnicoService service) {
        this.mapper = mapper;
        this.validator = validator;
        this.service = service;
    }

    @KafkaListener(id = "technical-chamados", topics = "${av03.topics.tecnico}", idIsGroup = false)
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
            log.info("Chamado técnico {}: id={}, particao={}, offset={}",
                    criado ? "persistido" : "reentregue sem alteração", mensagem.id(), record.partition(), record.offset());
        } catch (RuntimeException exception) {
            log.error("Falha no consumo técnico: topico={}, particao={}, offset={}, causa={}",
                    record.topic(), record.partition(), record.offset(), exception.getClass().getSimpleName());
            throw exception;
        }
    }
}
