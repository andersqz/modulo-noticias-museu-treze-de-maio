
package inf.carvalho.museutrezedemaio.service;

import inf.carvalho.museutrezedemaio.model.Categoria;
import inf.carvalho.museutrezedemaio.model.Perfil;
import inf.carvalho.museutrezedemaio.model.Usuario;

import inf.carvalho.museutrezedemaio.repository.CategoriaRepository;
import inf.carvalho.museutrezedemaio.repository.UsuarioRepository;

import java.util.Collections;
import java.util.List;

public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final UsuarioRepository usuarioRepository;
    private final SessaoUsuario sessaoUsuario;

    public CategoriaService(
            CategoriaRepository categoriaRepository,
            UsuarioRepository usuarioRepository,
            SessaoUsuario sessaoUsuario) {

        this.categoriaRepository = categoriaRepository;
        this.usuarioRepository = usuarioRepository;
        this.sessaoUsuario = sessaoUsuario;
    }

    // CADASTRAR CATEGORIA
    public void cadastrar(Categoria categoria) {

        exigirAdministrador();

        validarCategoria(categoria);

        String nome = categoria.getNome().trim();

        if (categoriaRepository.existeNome(nome)) {
            throw new IllegalArgumentException(
                    "Já existe uma categoria com esse nome!"
            );
        }

        categoria.setNome(nome);
        categoria.setDescricao(normalizarDescricao(categoria.getDescricao()));

        categoriaRepository.inserir(categoria);
    }

    // LISTAR CATEGORIAS
    public List<Categoria> listarTodas() {

        exigirAutenticado();

        List<Categoria> categorias = categoriaRepository.listarTodas();

        return categorias != null
                ? categorias
                : Collections.emptyList();
    }

    // BUSCAR CATEGORIA POR ID
    public Categoria buscarPorId(int id) {

        exigirAutenticado();

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "ID da categoria inválido!"
            );
        }

        Categoria categoria = categoriaRepository.buscarPorId(id);

        if (categoria == null) {
            throw new IllegalArgumentException(
                    "Categoria não encontrada!"
            );
        }

        return categoria;
    }

    // EDITAR CATEGORIA
    public void editar(Categoria categoria) {

        exigirAdministrador();

        validarCategoria(categoria);

        if (categoria.getId() <= 0) {
            throw new IllegalArgumentException(
                    "ID da categoria inválido!"
            );
        }

        Categoria existente =
                categoriaRepository.buscarPorId(categoria.getId());

        if (existente == null) {
            throw new IllegalArgumentException(
                    "Categoria não encontrada!"
            );
        }

        String nomeAtual = existente.getNome().trim();
        String novoNome = categoria.getNome().trim();

        if (!nomeAtual.equalsIgnoreCase(novoNome)
                && categoriaRepository.existeNome(novoNome)) {

            throw new IllegalArgumentException(
                    "Já existe outra categoria com esse nome!"
            );
        }

        categoria.setNome(novoNome);
        categoria.setDescricao(
                normalizarDescricao(categoria.getDescricao())
        );

        categoriaRepository.editar(categoria);
    }

    // EXCLUIR CATEGORIA
    public void excluir(int id) {

        exigirAdministrador();

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "ID da categoria inválido!"
            );
        }

        Categoria categoria = categoriaRepository.buscarPorId(id);

        if (categoria == null) {
            throw new IllegalArgumentException(
                    "Categoria não encontrada!"
            );
        }

        categoriaRepository.excluir(id);
    }

    // VALIDAR CAMPOS
    private void validarCategoria(Categoria categoria) {

        if (categoria == null) {
            throw new IllegalArgumentException(
                    "A categoria não pode ser nula!"
            );
        }

        if (categoria.getNome() == null
                || categoria.getNome().isBlank()) {

            throw new IllegalArgumentException(
                    "O nome da categoria é obrigatório!"
            );
        }

        if (categoria.getNome().trim().length() > 60) {
            throw new IllegalArgumentException(
                    "O nome deve possuir no máximo 60 caracteres!"
            );
        }

        if (categoria.getDescricao() != null
                && categoria.getDescricao().trim().length() > 255) {

            throw new IllegalArgumentException(
                    "A descrição deve possuir no máximo 255 caracteres!"
            );
        }
    }

    private String normalizarDescricao(String descricao) {

        if (descricao == null || descricao.isBlank()) {
            return null;
        }

        return descricao.trim();
    }

    // VERIFICAR SE EXISTE USUÁRIO AUTENTICADO E ATIVO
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

    // SOMENTE ADMINISTRADOR PODE GERENCIAR CATEGORIAS
    private Usuario exigirAdministrador() {

        Usuario usuario = exigirAutenticado();

        if (usuario.getPerfil() != Perfil.ADMIN) {
            throw new SecurityException(
                    "Somente administradores podem gerenciar categorias!"
            );
        }

        return usuario;
    }
}
