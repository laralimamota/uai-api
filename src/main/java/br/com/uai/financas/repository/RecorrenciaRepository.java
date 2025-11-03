package br.com.uai.financas.repository;

import br.com.uai.financas.model.Recorrencia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecorrenciaRepository extends JpaRepository<Recorrencia, Long> {

    List<Recorrencia> findByUsuarioId(Long usuarioId);

    List<Recorrencia> findByUsuarioIdAndAtivoTrue(Long usuarioId);
}
