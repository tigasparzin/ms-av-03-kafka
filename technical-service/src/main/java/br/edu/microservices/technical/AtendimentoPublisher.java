package br.edu.microservices.technical;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

@Service
public class AtendimentoPublisher {
    private final KafkaTemplate<String,String> kafka;
    private final JsonMapper mapper;
    private final String topico;
    private final long timeoutMs;
    public AtendimentoPublisher(KafkaTemplate<String,String> kafka, JsonMapper mapper,
            @Value("${av03.topics.atualizado}") String topico, @Value("${av03.kafka.publish-timeout-ms}") long timeoutMs) {
        if (timeoutMs <= 0) throw new IllegalArgumentException("Prazo de publicação deve ser positivo.");
        this.kafka=kafka; this.mapper=mapper; this.topico=topico; this.timeoutMs=timeoutMs;
    }
    public EventoAtendimento publicar(ChamadoTecnicoResponse chamado, boolean encerrar) {
        var dados = new LinkedHashMap<String,Object>();
        dados.put("tipoConexao", chamado.tipoConexao());
        dados.put("velocidadeContratada", chamado.velocidadeContratada());
        dados.put("velocidadeInformada", chamado.velocidadeInformada());
        dados.put("possuiSinal", chamado.possuiSinal());
        dados.put("enderecoInstalacao", chamado.enderecoInstalacao());
        dados.put("necessitaVisita", chamado.necessitaVisita());
        var evento = new EventoAtendimento(UUID.randomUUID(), chamado.id(), "TECNICO",
                encerrar ? "ENCERRADO" : "ATUALIZADO", Instant.now().truncatedTo(ChronoUnit.MILLIS), dados);
        try {
            kafka.send(topico, chamado.id().toString(), mapper.writeValueAsString(evento))
                    .get(timeoutMs, TimeUnit.MILLISECONDS);
            return evento;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new RetornoNaoConfirmadoException(evento, chamado.status(), exception);
        } catch (ExecutionException | TimeoutException | RuntimeException exception) {
            throw new RetornoNaoConfirmadoException(evento, chamado.status(), exception);
        }
    }
}
