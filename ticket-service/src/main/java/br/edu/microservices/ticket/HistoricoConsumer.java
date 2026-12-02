package br.edu.microservices.ticket;

import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class HistoricoConsumer {
    private final JsonMapper mapper;
    private final Validator validator;
    private final HistoricoService service;
    public HistoricoConsumer(JsonMapper mapper, Validator validator, HistoricoService service) {
        this.mapper=mapper; this.validator=validator; this.service=service;
    }

    @KafkaListener(id = "ticket-historico", topics = "${av03.topics.atualizado}", idIsGroup = false)
    public void consumir(ConsumerRecord<String,String> record) {
        EventoAtendimento evento = mapper.readValue(record.value(), EventoAtendimento.class);
        if (evento == null) throw new IllegalArgumentException("Evento ausente.");
        var violations = validator.validate(evento);
        if (!violations.isEmpty()) throw new ConstraintViolationException(violations);
        if (!evento.idChamado().toString().equals(record.key())) throw new IllegalArgumentException("Chave diferente do ID.");
        service.aplicar(evento);
    }
}
