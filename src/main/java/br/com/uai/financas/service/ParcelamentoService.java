package br.com.uai.financas.service;

import br.com.uai.financas.dto.ParcelamentoRequest;
import br.com.uai.financas.dto.PagamentoTransacaoRequest;
import br.com.uai.financas.dto.RegistroPagamentoRequest;
import br.com.uai.financas.exception.RecursoNaoEncontradoException;
import br.com.uai.financas.exception.RegraNegocioException;
import br.com.uai.financas.model.Conta;
import br.com.uai.financas.model.Parcelamento;
import br.com.uai.financas.model.Transacao;
import br.com.uai.financas.model.Usuario;
import br.com.uai.financas.repository.ParcelamentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.List;

@Service
public class ParcelamentoService {

    private final ParcelamentoRepository parcelamentoRepository;
    private final UsuarioService usuarioService;
    private final ContaService contaService;
    private final TransacaoService transacaoService;

    public ParcelamentoService(ParcelamentoRepository parcelamentoRepository,
                               UsuarioService usuarioService,
                               ContaService contaService,
                               TransacaoService transacaoService) {
        this.parcelamentoRepository = parcelamentoRepository;
        this.usuarioService = usuarioService;
        this.contaService = contaService;
        this.transacaoService = transacaoService;
    }

    @Transactional(readOnly = true)
    public List<Parcelamento> listarTodos() {
        return parcelamentoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Parcelamento> listarPorUsuario(Long usuarioId) {
        return parcelamentoRepository.findByUsuarioId(usuarioId);
    }

    @Transactional
    public Parcelamento criar(ParcelamentoRequest request) {
        Usuario usuario = usuarioService.buscarPorId(request.getUsuarioId());
        Conta contaPadrao = request.getContaPadraoId() != null ? contaService.buscarPorId(request.getContaPadraoId()) : null;

        Parcelamento parcelamento = new Parcelamento();
        preencherDados(parcelamento, usuario, contaPadrao, request);
        parcelamento.setValorParcela(calcularValorParcela(request.getValorTotal(), request.getQtdParcelas()));

        Parcelamento salvo = parcelamentoRepository.save(parcelamento);
        gerarParcelas(salvo.getId());
        return salvo;
    }

    @Transactional
    public Parcelamento atualizar(Long id, ParcelamentoRequest request) {
        Parcelamento parcelamento = buscarPorId(id);
        Usuario usuario = usuarioService.buscarPorId(request.getUsuarioId());
        Conta contaPadrao = request.getContaPadraoId() != null ? contaService.buscarPorId(request.getContaPadraoId()) : null;

        preencherDados(parcelamento, usuario, contaPadrao, request);
        parcelamento.setValorParcela(calcularValorParcela(request.getValorTotal(), request.getQtdParcelas()));

        return parcelamentoRepository.save(parcelamento);
    }

    @Transactional
    public void encerrar(Long id) {
        Parcelamento parcelamento = buscarPorId(id);
        parcelamento.setAtivo(false);
        parcelamentoRepository.save(parcelamento);
    }

    @Transactional
    public void gerarParcelas(Long parcelamentoId) {
        Parcelamento parcelamento = buscarPorId(parcelamentoId);
        YearMonth inicio = YearMonth.from(parcelamento.getInicio());
        BigDecimal valorRestante = parcelamento.getValorTotal();
        BigDecimal valorBase = parcelamento.getValorParcela();

        for (int i = 0; i < parcelamento.getQtdParcelas(); i++) {
            YearMonth competencia = inicio.plusMonths(i);
            BigDecimal valorParcela;
            if (i == parcelamento.getQtdParcelas() - 1) {
                valorParcela = valorRestante;
            } else {
                valorParcela = valorBase;
                valorRestante = valorRestante.subtract(valorBase);
            }
            transacaoService.gerarParcela(parcelamento, i + 1, competencia, valorParcela);
        }
    }

    @Transactional
    public Transacao registrarPagamento(Long parcelamentoId, RegistroPagamentoRequest request) {
        Parcelamento parcelamento = buscarPorId(parcelamentoId);
        Transacao transacao = transacaoService.buscarPorId(request.getTransacaoId());

        if (transacao.getParcelamento() == null || !transacao.getParcelamento().getId().equals(parcelamentoId)) {
            throw new RegraNegocioException("Transação não pertence a este parcelamento");
        }

        boolean jaPago = "pago".equalsIgnoreCase(transacao.getStatus());

        PagamentoTransacaoRequest pagamentoRequest = new PagamentoTransacaoRequest();
        pagamentoRequest.setContaId(request.getContaId());
        pagamentoRequest.setDataPagamento(request.getDataPagamento());

        Transacao atualizada = transacaoService.registrarPagamento(transacao.getId(), pagamentoRequest);

        if (!jaPago) {
            parcelamento.setQtdPagas(parcelamento.getQtdPagas() + 1);
            parcelamentoRepository.save(parcelamento);
        }

        return atualizada;
    }

    @Transactional(readOnly = true)
    public Parcelamento buscarPorId(Long id) {
        return parcelamentoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Parcelamento não encontrado"));
    }

    private void preencherDados(Parcelamento parcelamento,
                                 Usuario usuario,
                                 Conta contaPadrao,
                                 ParcelamentoRequest request) {
        parcelamento.setUsuario(usuario);
        parcelamento.setContaPadrao(contaPadrao);
        parcelamento.setNome(request.getNome());
        parcelamento.setCategoria(request.getCategoria());
        parcelamento.setValorTotal(request.getValorTotal());
        parcelamento.setQtdParcelas(request.getQtdParcelas());
        parcelamento.setInicio(request.getInicio());
        if (parcelamento.getId() == null) {
            parcelamento.setQtdPagas(0);
            parcelamento.setAtivo(true);
        }
    }

    private BigDecimal calcularValorParcela(BigDecimal valorTotal, Integer qtdParcelas) {
        return valorTotal.divide(BigDecimal.valueOf(qtdParcelas), 2, RoundingMode.HALF_UP);
    }
}
