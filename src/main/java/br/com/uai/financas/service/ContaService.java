package br.com.uai.financas.service;

import br.com.uai.financas.dto.ContaRequest;
import br.com.uai.financas.exception.RecursoNaoEncontradoException;
import br.com.uai.financas.model.Conta;
import br.com.uai.financas.model.Usuario;
import br.com.uai.financas.repository.ContaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ContaService {

    private final ContaRepository contaRepository;
    private final UsuarioService usuarioService;

    public ContaService(ContaRepository contaRepository, UsuarioService usuarioService) {
        this.contaRepository = contaRepository;
        this.usuarioService = usuarioService;
    }

    @Transactional
    public Conta salvar(ContaRequest request) {
        Usuario usuario = usuarioService.buscarPorId(request.getUsuarioId());

        Conta conta = new Conta();
        conta.setNome(request.getNome());
        conta.setTipo(request.getTipo());
        conta.setSaldo(request.getSaldo());
        conta.setUsuario(usuario);

        return contaRepository.save(conta);
    }

    @Transactional
    public Conta atualizar(Long id, ContaRequest request) {
        Conta existente = buscarPorId(id);
        Usuario usuario = usuarioService.buscarPorId(request.getUsuarioId());

        existente.setNome(request.getNome());
        existente.setTipo(request.getTipo());
        existente.setSaldo(request.getSaldo());
        existente.setUsuario(usuario);

        return contaRepository.save(existente);
    }

    @Transactional
    public void deletar(Long id) {
        Conta conta = buscarPorId(id);
        contaRepository.delete(conta);
    }

    @Transactional(readOnly = true)
    public Conta buscarPorId(Long id) {
        return contaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Conta não encontrada"));
    }

    @Transactional(readOnly = true)
    public List<Conta> listar() {
        return contaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Conta> listarPorUsuario(Long usuarioId) {
        usuarioService.buscarPorId(usuarioId);
        return contaRepository.findByUsuarioId(usuarioId);
    }
}
