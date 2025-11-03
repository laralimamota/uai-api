package br.com.uai.financas.service;

import br.com.uai.financas.dto.LoginRequest;
import br.com.uai.financas.dto.UsuarioRequest;
import br.com.uai.financas.exception.AutenticacaoException;
import br.com.uai.financas.exception.RecursoNaoEncontradoException;
import br.com.uai.financas.exception.RegraNegocioException;
import br.com.uai.financas.model.Usuario;
import br.com.uai.financas.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public Usuario salvar(UsuarioRequest request) {
        usuarioRepository.findByEmail(request.getEmail())
                .ifPresent(usuario -> {
                    throw new RegraNegocioException("E-mail já cadastrado");
                });

        Usuario usuario = new Usuario();
        usuario.setNome(request.getNome());
        usuario.setEmail(request.getEmail());
        usuario.setSenha(request.getSenha());

        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario atualizar(Long id, UsuarioRequest request) {
        Usuario existente = buscarPorId(id);

        if (!existente.getEmail().equalsIgnoreCase(request.getEmail())) {
            usuarioRepository.findByEmail(request.getEmail())
                    .ifPresent(usuario -> {
                        throw new RegraNegocioException("E-mail já cadastrado");
                    });
        }

        existente.setNome(request.getNome());
        existente.setEmail(request.getEmail());
        existente.setSenha(request.getSenha());
        return usuarioRepository.save(existente);
    }

    @Transactional
    public void deletar(Long id) {
        Usuario existente = buscarPorId(id);
        usuarioRepository.delete(existente);
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado"));
    }

    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return usuarioRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Usuario autenticar(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new AutenticacaoException("Credenciais inválidas"));

        if (!usuario.getSenha().equals(request.getSenha())) {
            throw new AutenticacaoException("Credenciais inválidas");
        }

        return usuario;
    }
}
