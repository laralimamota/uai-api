package br.com.uai.financas.service;

import br.com.uai.financas.dto.RecorrenciaRequest;
import br.com.uai.financas.exception.RecursoNaoEncontradoException;
import br.com.uai.financas.exception.RegraNegocioException;
import br.com.uai.financas.model.Conta;
import br.com.uai.financas.model.Recorrencia;
import br.com.uai.financas.model.Usuario;
import br.com.uai.financas.repository.RecorrenciaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.util.List;

@Service
public class RecorrenciaService {

    private final RecorrenciaRepository recorrenciaRepository;
    private final UsuarioService usuarioService;
    private final ContaService contaService;
    private final TransacaoService transacaoService;

    public RecorrenciaService(RecorrenciaRepository recorrenciaRepository,
                              UsuarioService usuarioService,
                              ContaService contaService,
                              TransacaoService transacaoService) {
        this.recorrenciaRepository = recorrenciaRepository;
        this.usuarioService = usuarioService;
        this.contaService = contaService;
        this.transacaoService = transacaoService;
    }

    @Transactional(readOnly = true)
    public List<Recorrencia> listarTodos() {
        return recorrenciaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Recorrencia> listarPorUsuario(Long usuarioId) {
        return recorrenciaRepository.findByUsuarioId(usuarioId);
    }

    @Transactional(readOnly = true)
    public List<Recorrencia> listarAtivasPorUsuario(Long usuarioId) {
        return recorrenciaRepository.findByUsuarioIdAndAtivoTrue(usuarioId);
    }

    @Transactional
    public Recorrencia criar(RecorrenciaRequest request) {
        Usuario usuario = usuarioService.buscarPorId(request.getUsuarioId());
        Conta contaPadrao = request.getContaPadraoId() != null ? contaService.buscarPorId(request.getContaPadraoId()) : null;

        Recorrencia recorrencia = new Recorrencia();
        preencherDados(recorrencia, usuario, contaPadrao, request);

        return recorrenciaRepository.save(recorrencia);
    }

    @Transactional
    public Recorrencia atualizar(Long id, RecorrenciaRequest request) {
        Recorrencia recorrencia = buscarPorId(id);
        Usuario usuario = usuarioService.buscarPorId(request.getUsuarioId());
        Conta contaPadrao = request.getContaPadraoId() != null ? contaService.buscarPorId(request.getContaPadraoId()) : null;

        preencherDados(recorrencia, usuario, contaPadrao, request);

        return recorrenciaRepository.save(recorrencia);
    }

    @Transactional
    public void encerrar(Long id) {
        Recorrencia recorrencia = buscarPorId(id);
        recorrencia.setAtivo(false);
        recorrenciaRepository.save(recorrencia);
    }

    @Transactional
    public void gerarTransacoesDoMes(Long usuarioId, YearMonth competencia) {
        listarAtivasPorUsuario(usuarioId).stream()
                .filter(recorrencia -> deveGerarParaCompetencia(recorrencia, competencia))
                .forEach(recorrencia -> {
                    try {
                        transacaoService.gerarPorRecorrencia(recorrencia, competencia);
                    } catch (RegraNegocioException e) {
                        // ignora recorrências que já possuem transação para a competência
                    }
                });
    }

    @Transactional
    public void gerarTransacaoIndividual(Long recorrenciaId, YearMonth competencia) {
        Recorrencia recorrencia = buscarPorId(recorrenciaId);
        if (!deveGerarParaCompetencia(recorrencia, competencia)) {
            throw new RegraNegocioException("Competência fora do intervalo da recorrência");
        }
        transacaoService.gerarPorRecorrencia(recorrencia, competencia);
    }

    @Transactional(readOnly = true)
    public Recorrencia buscarPorId(Long id) {
        return recorrenciaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Recorrência não encontrada"));
    }

    private void preencherDados(Recorrencia recorrencia,
                                Usuario usuario,
                                Conta contaPadrao,
                                RecorrenciaRequest request) {
        recorrencia.setUsuario(usuario);
        recorrencia.setContaPadrao(contaPadrao);
        recorrencia.setNome(request.getNome());
        recorrencia.setCategoria(request.getCategoria());
        recorrencia.setValorMensal(request.getValorMensal());
        recorrencia.setDescricao(request.getDescricao());
        recorrencia.setInicio(request.getInicio());
        recorrencia.setFim(request.getFim());
        if (recorrencia.getId() == null) {
            recorrencia.setAtivo(true);
        }
    }

    private boolean deveGerarParaCompetencia(Recorrencia recorrencia, YearMonth competencia) {
        YearMonth inicio = YearMonth.from(recorrencia.getInicio());
        if (competencia.isBefore(inicio)) {
            return false;
        }
        if (recorrencia.getFim() != null) {
            YearMonth fim = YearMonth.from(recorrencia.getFim());
            if (competencia.isAfter(fim)) {
                return false;
            }
        }
        return recorrencia.isAtivo();
    }
}
