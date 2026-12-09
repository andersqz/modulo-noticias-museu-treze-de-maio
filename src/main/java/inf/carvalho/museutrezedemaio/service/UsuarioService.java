package inf.carvalho.museutrezedemaio.service;

import inf.carvalho.museutrezedemaio.model.Perfil;
import inf.carvalho.museutrezedemaio.model.Usuario;
import inf.carvalho.museutrezedemaio.repository.UsuarioRepository;
import org.mindrot.jbcrypt.BCrypt;

import javax.swing.event.TreeWillExpandListener;
import java.security.PrivilegedActionException;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final SessaoUsuario sessaoUsuario;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            SessaoUsuario sessaoUsuario) {

        this.usuarioRepository = usuarioRepository;
        this.sessaoUsuario = sessaoUsuario;
    }

    public void cadastrar(Usuario usuario, String senha) {

        validarUsuario(usuario);
        validarSenha(senha);

        String email = usuario.getEmail().trim().toLowerCase();

        if (usuarioRepository.buscarPorEmail(email) != null) {
            throw new IllegalArgumentException("Já existe um usuário cadastrado com esse e-mail!");
        }

        usuario.setEmail(email);
        usuario.setSenhaHash(BCrypt.hashpw(senha, BCrypt.gensalt()));
        usuario.setPerfil(Perfil.LEITOR);
        usuario.setAtivo(true);

        usuarioRepository.inserir(usuario);
    }



    public void cadastrarPeloAdministrador(
            Usuario novoUsuario,
            String senha,
            Perfil perfil) {

        exigirAdministrador();

        validarUsuario(novoUsuario);
        validarSenha(senha);

        if (perfil == null) {
            throw new IllegalArgumentException(
                    "O perfil do usuário é obrigatório!"
            );
        }

        String email = novoUsuario.getEmail().trim().toLowerCase();

        if (usuarioRepository.buscarPorEmail(email) != null) {
            throw new IllegalArgumentException(
                    "Já existe um usuário cadastrado com esse e-mail!"
            );
        }

        novoUsuario.setEmail(email);
        novoUsuario.setSenhaHash(
                BCrypt.hashpw(senha, BCrypt.gensalt())
        );
        novoUsuario.setPerfil(perfil);
        novoUsuario.setAtivo(true);

        usuarioRepository.inserir(novoUsuario);
    }




    public Usuario autenticar(String email, String senha) {

        if (email == null || email.isBlank()
                || senha == null || senha.isBlank()) {

            throw new IllegalArgumentException("Informe o e-mail e senha!");
        }

        Usuario usuario = usuarioRepository.buscarPorEmail(email.trim().toLowerCase());

        if (usuario == null) {
            throw new IllegalArgumentException("E-mail ou senha incorretos!");
        }

        if (!usuario.getAtivo()) {
            throw new IllegalArgumentException("Este usuário está desativado!");
        }

        if (!BCrypt.checkpw(senha, usuario.getSenhaHash())) {
            throw new IllegalArgumentException("E-mail ou senha incorretos!");
        }

        return usuario;
    }




    public List<Usuario> listarTodos() {

        exigirAdministrador();

        List<Usuario> usuarios = usuarioRepository.listarTodos();

        return usuarios != null
                ? usuarios
                : Collections.emptyList();
    }




    public Usuario buscarPorId(int id) {

        exigirAdministrador();

        if (id <= 0) {
            throw new IllegalArgumentException("ID do usuário inválido!");
        }

        Usuario usuario = usuarioRepository.buscarPorId(id);

        if (usuario == null) {
            throw new IllegalArgumentException("Usuário não encontrado!");
        }

        return usuario;
    }





    public void editar(Usuario usuario) {

        Usuario autenticado = exigirAutenticado();

        if (usuario == null || usuario.getId() <= 0) {
            throw new IllegalArgumentException(
                    "Usuário ou ID inválido!"
            );
        }

        if (usuario.getId() != autenticado.getId()) {
            throw new SecurityException(
                    "Você só pode editar seus próprios dados!"
            );
        }

        if (usuario.getNome() == null || usuario.getNome().isBlank()) {
            throw new IllegalArgumentException(
                    "O nome é obrigatório!"
            );
        }

        if (!emailValido(usuario.getEmail())) {
            throw new IllegalArgumentException(
                    "Informe um e-mail válido!"
            );
        }

        String email = usuario.getEmail().trim().toLowerCase();

        Usuario usuarioComEmail =
                usuarioRepository.buscarPorEmail(email);

        if (usuarioComEmail != null
                && usuarioComEmail.getId() != usuario.getId()) {

            throw new IllegalArgumentException(
                    "Esse e-mail já pertence a outro usuário!"
            );
        }

        usuario.setEmail(email);

        usuarioRepository.editar(usuario);
    }




    public Usuario buscarMeuPerfil() {

        return exigirAutenticado();
    }







    public void alterarMinhaSenha(
            String senhaAtual,
            String novaSenha) {

        Usuario usuario = exigirAutenticado();

        if (senhaAtual == null
                || senhaAtual.isBlank()
                || !BCrypt.checkpw(
                senhaAtual,
                usuario.getSenhaHash())) {

            throw new IllegalArgumentException(
                    "A senha atual está incorreta!"
            );
        }

        validarSenha(novaSenha);

        String novoHash = BCrypt.hashpw(
                novaSenha,
                BCrypt.gensalt()
        );

        usuarioRepository.alterarSenha(
                usuario.getId(),
                novoHash
        );
    }






    public void alterarStatus(int id, boolean ativo) {

        Usuario administrador = exigirAdministrador();

        Usuario usuario = buscarUsuarioExistente(id);

        if (usuario.getId() == administrador.getId() && !ativo) {
            throw new IllegalArgumentException(
                    "O administrador não pode desativar a própria conta!"
            );
        }

        usuarioRepository.alterarStatus(id, ativo);
    }







    private void validarUsuario(Usuario usuario) {

        if (usuario == null) {
            throw new IllegalArgumentException("O usuário não pode ser nulo!");
        }

        if (usuario.getNome() == null || usuario.getNome().isBlank()) {
            throw new IllegalArgumentException("O nome é obrigatório!");
        }

        if (!emailValido(usuario.getEmail())) {
            throw new IllegalArgumentException("Informe um e-mail válido!");
        }
    }






    private void validarSenha(String senha) {

        if (senha == null || senha.length() < 8) {
            throw new IllegalArgumentException("A senha deve possuir pelo menos 8 caracteres!");
        }
    }




    private boolean emailValido(String email) {
        return email != null
                && email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }














    private Usuario exigirAutenticado() {

        if (sessaoUsuario == null
                || !sessaoUsuario.estaAutenticado()) {

            throw new SecurityException(
                    "É necessário estar autenticado!"
            );
        }

        Usuario usuarioSessao = sessaoUsuario.getUsuarioLogado();

        Usuario usuarioAtual =
                usuarioRepository.buscarPorId(usuarioSessao.getId());

        if (usuarioAtual == null || !usuarioAtual.getAtivo()) {

            sessaoUsuario.encerrar();

            throw new SecurityException(
                    "Sua conta está indisponível. Faça login novamente."
            );
        }

        sessaoUsuario.iniciar(usuarioAtual);

        return usuarioAtual;
    }

    private Usuario exigirAdministrador() {

        Usuario usuario = exigirAutenticado();

        if (usuario.getPerfil() != Perfil.ADMIN) {
            throw new SecurityException(
                    "Somente administradores podem realizar esta operação!"
            );
        }

        return usuario;
    }

    private Usuario buscarUsuarioExistente(int id) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "ID do usuário inválido!"
            );
        }

        Usuario usuario = usuarioRepository.buscarPorId(id);

        if (usuario == null) {
            throw new IllegalArgumentException(
                    "Usuário não encontrado!"
            );
        }

        return usuario;
    }

}
