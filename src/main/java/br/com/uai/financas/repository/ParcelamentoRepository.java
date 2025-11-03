package br.com.uai.financas.repository;

import br.com.uai.financas.model.Parcelamento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ParcelamentoRepository extends JpaRepository<Parcelamento, Long> {

    List<Parcelamento> findByUsuarioId(Long usuarioId);

    List<Parcelamento> findByUsuarioIdAndAtivoTrue(Long usuarioId);
}
