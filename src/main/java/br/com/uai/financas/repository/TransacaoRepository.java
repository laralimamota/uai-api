package br.com.uai.financas.repository;

import br.com.uai.financas.model.Transacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface TransacaoRepository extends JpaRepository<Transacao, Long> {
    List<Transacao> findByContaId(Long contaId);

    List<Transacao> findByUsuarioIdAndCompetenciaBetweenOrderByCompetenciaAsc(Long usuarioId, LocalDate inicio, LocalDate fim);

    List<Transacao> findByRecorrenciaIdOrderByCompetenciaAsc(Long recorrenciaId);

    List<Transacao> findByParcelamentoIdOrderByCompetenciaAsc(Long parcelamentoId);
}
