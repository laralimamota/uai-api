package br.com.uai.financas.service;

import br.com.uai.financas.dto.PagamentoTransacaoRequest;
import br.com.uai.financas.dto.TransacaoRequest;
import br.com.uai.financas.exception.RecursoNaoEncontradoException;
import br.com.uai.financas.exception.RegraNegocioException;
import br.com.uai.financas.model.Conta;
import br.com.uai.financas.model.Parcelamento;
import br.com.uai.financas.model.Recorrencia;
import br.com.uai.financas.model.Transacao;
import br.com.uai.financas.model.Usuario;
import br.com.uai.financas.repository.ParcelamentoRepository;
import br.com.uai.financas.repository.RecorrenciaRepository;
import br.com.uai.financas.repository.TransacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

@Service
public class TransacaoService {

    private static final String STATUS_PENDENTE = "pendente";
    private static final String STATUS_PAGO = "pago";

    private final TransacaoRepository transacaoRepository;
    private final UsuarioService usuarioService;
    private final ContaService contaService;
    private final RecorrenciaRepository recorrenciaRepository;
    private final ParcelamentoRepository parcelamentoRepository;

    public TransacaoService(TransacaoRepository transacaoRepository,
                            UsuarioService usuarioService,
                            ContaService contaService,
                            RecorrenciaRepository recorrenciaRepository,
                            ParcelamentoRepository parcelamentoRepository) {
        this.transacaoRepository = transacaoRepository;
        this.usuarioService = usuarioService;
        this.contaService = contaService;
        this.recorrenciaRepository = recorrenciaRepository;
        this.parcelamentoRepository = parcelamentoRepository;
    }

    @Transactional
    public Transacao salvar(TransacaoRequest request) {
        Usuario usuario = usuarioService.buscarPorId(request.getUsuarioId());
        Conta conta = request.getContaId() != null ? contaService.buscarPorId(request.getContaId()) : null;
        Recorrencia recorrencia = request.getRecorrenciaId() != null ? buscarRecorrencia(request.getRecorrenciaId()) : null;
        Parcelamento parcelamento = request.getParcelamentoId() != null ? buscarParcelamento(request.getParcelamentoId()) : null;

        validarRelacionamentos(usuario, recorrencia, parcelamento);

        Transacao transacao = new Transacao();
        preencherDadosBasicos(transacao, usuario, conta, recorrencia, parcelamento, request.getDescricao(), request.getValor(),
                request.getTipo(), request.getCompetencia(), request.getDataPagamento(), request.getStatus());

        return transacaoRepository.save(transacao);
    }

    @Transactional(readOnly = true)
    public List<Transacao> listarTodos() {
        return transacaoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Transacao> listarPorUsuarioECompetencia(Long usuarioId, YearMonth competencia) {
        LocalDate inicio = competencia.atDay(1);
        LocalDate fim = competencia.atEndOfMonth();
        return transacaoRepository.findByUsuarioIdAndCompetenciaBetweenOrderByCompetenciaAsc(usuarioId, inicio, fim);
    }

    @Transactional(readOnly = true)
    public List<Transacao> listarPorRecorrencia(Long recorrenciaId) {
        return transacaoRepository.findByRecorrenciaIdOrderByCompetenciaAsc(recorrenciaId);
    }

    @Transactional(readOnly = true)
    public List<Transacao> listarPorParcelamento(Long parcelamentoId) {
        return transacaoRepository.findByParcelamentoIdOrderByCompetenciaAsc(parcelamentoId);
    }

    @Transactional(readOnly = true)
    public Transacao buscarPorId(Long id) {
        return transacaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Transação não encontrada"));
    }

    @Transactional
    public Transacao atualizar(Long id, TransacaoRequest request) {
        Transacao existente = buscarPorId(id);
        Usuario usuario = usuarioService.buscarPorId(request.getUsuarioId());
        Conta conta = request.getContaId() != null ? contaService.buscarPorId(request.getContaId()) : null;
        Recorrencia recorrencia = request.getRecorrenciaId() != null ? buscarRecorrencia(request.getRecorrenciaId()) : null;
        Parcelamento parcelamento = request.getParcelamentoId() != null ? buscarParcelamento(request.getParcelamentoId()) : null;

        validarRelacionamentos(usuario, recorrencia, parcelamento);

        preencherDadosBasicos(existente, usuario, conta, recorrencia, parcelamento, request.getDescricao(), request.getValor(),
                request.getTipo(), request.getCompetencia(), request.getDataPagamento(), request.getStatus());

        return transacaoRepository.save(existente);
    }

    @Transactional
    public void deletar(Long id) {
        Transacao transacao = buscarPorId(id);
        transacaoRepository.delete(transacao);
    }

    @Transactional
    public Transacao registrarPagamento(Long id, PagamentoTransacaoRequest request) {
        Transacao transacao = buscarPorId(id);
        Conta conta = contaService.buscarPorId(request.getContaId());

        transacao.setConta(conta);
        transacao.setStatus(STATUS_PAGO);
        transacao.setDataPagamento(Optional.ofNullable(request.getDataPagamento()).orElse(LocalDate.now()));

        return transacaoRepository.save(transacao);
    }

    @Transactional
    public Transacao gerarPorRecorrencia(Recorrencia recorrencia, YearMonth competencia) {
        if (!recorrencia.isAtivo()) {
            throw new RegraNegocioException("Recorrência inativa");
        }

        LocalDate competenciaDate = competencia.atDay(1);
        boolean jaExiste = transacaoRepository.findByRecorrenciaIdOrderByCompetenciaAsc(recorrencia.getId()).stream()
                .anyMatch(t -> t.getCompetencia().equals(competenciaDate));

        if (jaExiste) {
            throw new RegraNegocioException("Transação da recorrência já gerada para a competência");
        }

        Transacao transacao = new Transacao();
        Conta conta = recorrencia.getContaPadrao();
        preencherDadosBasicos(transacao,
                recorrencia.getUsuario(),
                conta,
                recorrencia,
                null,
                recorrencia.getNome(),
                recorrencia.getValorMensal(),
                "despesa",
                competenciaDate,
                null,
                STATUS_PENDENTE);

        return transacaoRepository.save(transacao);
    }

    @Transactional
    public Transacao gerarParcela(Parcelamento parcelamento, int numeroParcela, YearMonth competencia, BigDecimal valorParcela) {
        LocalDate competenciaDate = competencia.atDay(1);
        boolean jaExiste = transacaoRepository.findByParcelamentoIdOrderByCompetenciaAsc(parcelamento.getId()).stream()
                .anyMatch(t -> t.getCompetencia().equals(competenciaDate));
        if (jaExiste) {
            throw new RegraNegocioException("Parcela já gerada para a competência informada");
        }

        Transacao transacao = new Transacao();
        Conta conta = parcelamento.getContaPadrao();
        String descricao = parcelamento.getNome() + " (" + numeroParcela + "/" + parcelamento.getQtdParcelas() + ")";

        preencherDadosBasicos(transacao,
                parcelamento.getUsuario(),
                conta,
                null,
                parcelamento,
                descricao,
                valorParcela,
                "despesa",
                competenciaDate,
                null,
                STATUS_PENDENTE);

        return transacaoRepository.save(transacao);
    }

    private void preencherDadosBasicos(Transacao transacao,
                                       Usuario usuario,
                                       Conta conta,
                                       Recorrencia recorrencia,
                                       Parcelamento parcelamento,
                                       String descricao,
                                       BigDecimal valor,
                                       String tipo,
                                       LocalDate competencia,
                                       LocalDate dataPagamento,
                                       String statusInformado) {
        if (competencia == null) {
            throw new RegraNegocioException("Competência é obrigatória");
        }
        LocalDate competenciaNormalizada = competencia.withDayOfMonth(1);

        transacao.setUsuario(usuario);
        transacao.setConta(conta);
        transacao.setRecorrencia(recorrencia);
        transacao.setParcelamento(parcelamento);
        transacao.setDescricao(descricao);
        transacao.setValor(valor);
        transacao.setTipo(tipo);

        String status = Optional.ofNullable(statusInformado).map(String::toLowerCase).orElse(STATUS_PENDENTE);
        if (!STATUS_PENDENTE.equals(status) && !STATUS_PAGO.equals(status)) {
            throw new RegraNegocioException("Status inválido");
        }
        if (STATUS_PAGO.equals(status) && conta == null) {
            throw new RegraNegocioException("Transações pagas precisam de uma conta informada");
        }

        transacao.setStatus(status);
        transacao.setCompetencia(competenciaNormalizada);
        transacao.setDataPagamento(STATUS_PAGO.equals(status)
                ? Optional.ofNullable(dataPagamento).orElse(LocalDate.now())
                : null);
    }

    private void validarRelacionamentos(Usuario usuario, Recorrencia recorrencia, Parcelamento parcelamento) {
        if (recorrencia != null && !recorrencia.getUsuario().getId().equals(usuario.getId())) {
            throw new RegraNegocioException("Recorrência não pertence ao usuário informado");
        }
        if (parcelamento != null && !parcelamento.getUsuario().getId().equals(usuario.getId())) {
            throw new RegraNegocioException("Parcelamento não pertence ao usuário informado");
        }
    }

    private Recorrencia buscarRecorrencia(Long id) {
        return recorrenciaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Recorrência não encontrada"));
    }

    private Parcelamento buscarParcelamento(Long id) {
        return parcelamentoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Parcelamento não encontrado"));
    }
}
