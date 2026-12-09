package inf.carvalho.museutrezedemaio.service;

import inf.carvalho.museutrezedemaio.model.Perfil;
import inf.carvalho.museutrezedemaio.model.Usuario;
import inf.carvalho.museutrezedemaio.repository.UsuarioRepository;
import org.mindrot.jbcrypt.BCrypt;

import javax.swing.event.TreeWillExpandListener;
import java.security.PrivilegedActionException;
import java.util.List;
import java.util.Locale;

public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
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


    public void cadastrarPeloAdministrador(Usuario novoUsuario,
                                           String senha,
                                           Perfil perfil,
                                           Usuario administrador) {

        validarAdministrador(administrador);
        validarUsuario(novoUsuario);
        validarSenha(senha);

        if (perfil == null) {
            throw new IllegalArgumentException("O perfil do usuário é orbigatório!");
        }

        String email = novoUsuario.getEmail().trim().toLowerCase();

        if (usuarioRepository.buscarPorEmail(email) != null) {
            throw new IllegalArgumentException("Já existe um usuário cadastrado com esse e-mail!");
        }

        novoUsuario.setEmail(email);
        novoUsuario.setSenhaHash(BCrypt.hashpw(senha, BCrypt.gensalt()));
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



    public List<Usuario> listarTodos(Usuario administrador) {

        validarAdministrador(administrador);
        return usuarioRepository.listarTodos();
    }



    public Usuario buscarPorId(int id) {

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

        if (usuario == null) {
            throw new IllegalArgumentException("Usuário não pode ser nulo!");
        }

        if (usuario.getId() <= 0) {
            throw new IllegalArgumentException("ID do usuário inválido!");
        }

        if (usuario.getNome() == null || usuario.getNome().isBlank()) {
            throw new IllegalArgumentException("O nome é orbigatório!");
        }

        Usuario existente = usuarioRepository.buscarPorId(usuario.getId());

        if (existente == null) {
            throw new IllegalArgumentException("Usuário não encontrado!");
        }

        String email = usuario.getEmail().trim().toLowerCase();

        Usuario usuarioComEmail = usuarioRepository.buscarPorEmail(email);

        if (usuarioComEmail != null && usuarioComEmail.getId() != usuario.getId()) {
            throw new IllegalArgumentException("Esse e-mail já pertence a outro usuário!");
        }

        usuario.setEmail(email);
        usuarioRepository.editar(usuario);
    }





    public void alterarSenha(int id, String senhaAtual, String novaSenha) {

        Usuario usuario = buscarPorId(id);

        if (senhaAtual == null || senhaAtual.isBlank() || !BCrypt.checkpw(senhaAtual, usuario.getSenhaHash())) {

            throw new IllegalArgumentException("A senha atual está incorreta!");
        }

        validarSenha(novaSenha);

        String novoHash = BCrypt.hashpw(novaSenha, BCrypt.gensalt());

        usuarioRepository.alterarSenha(id, novoHash);
    }




    public void alterarStatus(int id, boolean ativo, Usuario administrador) {

        validarAdministrador(administrador);

        Usuario usuario = buscarPorId(id);

        if (usuario.getId() == administrador.getId() && !ativo) {
            throw new IllegalArgumentException("O administrador não pode desativar a própria conta!");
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




    private void validarAdministrador(Usuario usuario) {

        if (usuario == null || usuario.getPerfil() != Perfil.ADMIN || !usuario.getAtivo()) {
            throw new IllegalArgumentException("Apenas administradores ativos podem realizar esta operação!");
        }
    }
}
