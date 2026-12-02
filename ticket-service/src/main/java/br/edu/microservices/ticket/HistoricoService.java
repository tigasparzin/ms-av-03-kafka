package br.edu.microservices.ticket;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

@Service
public class HistoricoService {
    private final HistoricoRepository historico;
    private final ChamadoRepository chamados;
    private final JsonMapper mapper;
    public HistoricoService(HistoricoRepository historico, ChamadoRepository chamados, JsonMapper mapper) {
        this.historico=historico; this.chamados=chamados; this.mapper=mapper;
    }

    @Transactional
    public void registrarLocal(ChamadoResponse chamado, String tipo, Object dados) {
        historico.save(new HistoricoChamado(UUID.randomUUID(), chamado.id(), "CENTRAL", tipo,
                "ABERTO".equals(tipo) ? chamado.dataAbertura() : Instant.now().truncatedTo(ChronoUnit.MILLIS),
                mapper.writeValueAsString(dados)));
    }

    @Transactional(readOnly = true)
    public List<HistoricoResponse> consultar(Long id) {
        if (!chamados.existsById(id)) throw new ChamadoNaoEncontradoException(id);
        return historico.findByIdChamadoOrderBySequenciaAsc(id).stream()
                .map(h -> new HistoricoResponse(h.getIdEvento(), h.getIdChamado(), h.getOrigem(),
                        h.getTipo(), h.getDataEvento(), mapper.readTree(h.getDados()))).toList();
    }

    @Transactional
    public boolean aplicar(EventoAtendimento evento) {
        if (!evento.dados().isObject()) throw new IllegalArgumentException("Dados do evento devem ser objeto JSON.");
        Chamado chamado = chamados.buscarParaAtualizar(evento.idChamado())
                .orElseThrow(() -> new ChamadoNaoEncontradoException(evento.idChamado()));
        if (chamado.getCategoria() != evento.origem()) {
            throw new IllegalArgumentException("Origem incompatível com a categoria do chamado.");
        }
        var existente = historico.findByIdEvento(evento.idEvento());
        if (existente.isPresent()) {
            var h = existente.get();
            if (!h.getIdChamado().equals(evento.idChamado()) || !h.getOrigem().equals(evento.origem().name())
                    || !h.getTipo().equals(evento.tipo().name()) || !mapper.readTree(h.getDados()).equals(evento.dados())
                    || !h.getDataEvento().equals(evento.dataEvento().truncatedTo(ChronoUnit.MILLIS))) {
                throw new IllegalArgumentException("UUID reutilizado com conteúdo diferente.");
            }
            return false;
        }
        historico.save(new HistoricoChamado(evento.idEvento(), evento.idChamado(), evento.origem().name(),
                evento.tipo().name(), evento.dataEvento(), mapper.writeValueAsString(evento.dados())));
        if (evento.tipo() == EventoAtendimento.Tipo.ENCERRADO) chamado.encerrar();
        // A late ATUALIZADO event is audited but never reopens a closed ticket.
        return true;
    }
}
