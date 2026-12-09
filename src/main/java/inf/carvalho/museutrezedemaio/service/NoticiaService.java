package inf.carvalho.museutrezedemaio.service;

import inf.carvalho.museutrezedemaio.model.*;
import inf.carvalho.museutrezedemaio.repository.CategoriaRepository;
import inf.carvalho.museutrezedemaio.repository.NoticiaRepository;
import inf.carvalho.museutrezedemaio.repository.UsuarioRepository;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.IllformedLocaleException;
import java.util.List;

public class NoticiaService {

    private final NoticiaRepository noticiaRepository;
    private final CategoriaRepository categoriaRepository;
    private final UsuarioRepository usuarioRepository;
    private final SessaoUsuario sessaoUsuario;


    public NoticiaService(NoticiaRepository noticiaRepository,
                          CategoriaRepository categoriaRepository,
                          UsuarioRepository usuarioRepository,
                          SessaoUsuario sessaoUsuario) {
        this.noticiaRepository = noticiaRepository;
        this.categoriaRepository = categoriaRepository;
        this.usuarioRepository = usuarioRepository;
        this.sessaoUsuario = sessaoUsuario;
    }


    public void cadastrar(Noticia noticia) {

        Usuario autor = exigirEditorOuAdmin();

        validarConteudo(noticia);

        noticia.setTitulo(noticia.getTitulo().trim());
        noticia.setResumo(noticia.getResumo().trim());
        noticia.setTexto(noticia.getTexto().trim());

        noticia.setCategoria(validarCategoria(noticia.getCategoria()));

        if (noticia.getImagemCapa() != null && noticia.getImagemCapa().isBlank()) {
            noticia.setImagemCapa(null);
        }

        noticia.setAutor(autor);

        //TODA NOTIICA NOVA COMECA COMO RASCUNHO
        noticia.setStatus(StatusNoticia.RASCUNHO);
        noticia.setDestaque(false);
        noticia.setDataPublicacao(null);

        noticiaRepository.inserir(noticia);
    }






    public List<Noticia> listarTodos() {

        exigirEditorOuAdmin();

        List<Noticia> noticias = noticiaRepository.listarTodos();

        return noticias != null ? noticias : Collections.emptyList();
    }





    public List<Noticia> listarPublicadas() {

        exigirAutenticado();

        return noticiaRepository.listarPublicadas();
    }



    public List<Noticia> listarDestaques() {

        exigirAutenticado();

        return noticiaRepository.listarDestaques();
    }





    public List<Noticia> buscarPorCategoria(int categoriaId) {

        exigirAutenticado();

        if (categoriaId <= 0) {
            throw new IllegalArgumentException("ID da categoria inválido!");
        }

        validarCategoria(new Categoria(categoriaId, null, null));

        return noticiaRepository.buscarPorCategoria(categoriaId);
    }




    public List<Noticia> buscarPorPalavra(String palavra) {

        exigirAutenticado();

        if (palavra == null || palavra.isBlank()) {
            return Collections.emptyList();
        }

        return noticiaRepository.buscarPorPalavra(palavra.trim());
    }




    public Noticia buscarPorId(int id) {

        Usuario usuario = exigirAutenticado();

        if (id <= 0) {
            throw new IllegalArgumentException("ID da notícia inválido!");
        }

        Noticia noticia = buscarNoticiaExistente(id);

        if (usuario.getPerfil() == Perfil.LEITOR && noticia.getStatus() != StatusNoticia.PUBLICADA) {

            throw new IllegalArgumentException("Notícia não encontrada ou indisponível!");
        }

        return noticia;
    }





    public void editar(Noticia noticia) {

        exigirEditorOuAdmin();

        if (noticia == null || noticia.getId() <= 0) {
            throw new IllegalArgumentException("Notícia ou ID inválido!");
        }

        validarConteudo(noticia);

        Noticia existente = buscarNoticiaExistente(noticia.getId());

        Categoria categoria = validarCategoria(noticia.getCategoria());

        existente.setTitulo(noticia.getTitulo().trim());
        existente.setResumo(noticia.getResumo().trim());
        existente.setTexto(noticia.getTexto().trim());
        existente.setImagemCapa(noticia.getImagemCapa() == null || noticia.getImagemCapa().isBlank() ? null : noticia.getImagemCapa().trim());
        existente.setCategoria(categoria);

        noticiaRepository.editar(existente);
    }





    public void publicar(int id) {

        exigirEditorOuAdmin();

        Noticia noticia = buscarNoticiaExistente(id);

        validarConteudo(noticia);

        validarCategoria(noticia.getCategoria());

        if (noticia.getStatus() != StatusNoticia.PUBLICADA || noticia.getDataPublicacao() == null) {
            noticia.setDataPublicacao(LocalDateTime.now());
        }

        noticia.setStatus(StatusNoticia.PUBLICADA);

        noticiaRepository.editar(noticia);
    }






    public void arquivar(int id) {

        exigirEditorOuAdmin();

        Noticia noticia = buscarNoticiaExistente(id);

        noticia.setStatus(StatusNoticia.ARQUIVADA);
        noticia.setDestaque(false);

        noticiaRepository.editar(noticia);
    }




    public void alterarDestaque(int id, boolean destaque) {

        exigirEditorOuAdmin();

        Noticia noticia = buscarNoticiaExistente(id);

        if (destaque && noticia.getStatus() != StatusNoticia.PUBLICADA) {
            throw new IllegalArgumentException("Somente notícias publicadas podem ser destacadas!");
        }

        noticia.setDestaque(destaque);
        noticiaRepository.editar(noticia);
    }




    public void excluir(int id) {

        exigirAdministrador();

        buscarNoticiaExistente(id);

        noticiaRepository.excluir(id);
    }




    private void validarConteudo(Noticia noticia) {

        if (noticia == null) {
            throw new IllegalArgumentException("A notícia não pode ser nula!");
        }

        if (noticia.getTitulo() == null || noticia.getTitulo().isBlank()) {
            throw new IllegalArgumentException("O título é obrigatório!");
        }

        if (noticia.getTitulo().trim().length() > 200) {
            throw new IllegalArgumentException("O título deve possir no máximo 200 caracteres!");
        }

        if (noticia.getResumo() == null || noticia.getResumo().isBlank()) {
            throw new IllegalArgumentException("O resumo é obrigatório!");
        }

        if (noticia.getTexto() == null || noticia.getTexto().isBlank()) {
            throw new IllegalArgumentException("O texto da noticia é obrigatorio!");
        }

        if (noticia.getImagemCapa() != null && noticia.getImagemCapa().length() > 255) {
            throw new IllegalArgumentException("O caminho da imagem deve possuir no máximo 255 caracteres!");
        }

        if (noticia.getCategoria() == null) {
            throw new IllegalArgumentException("A categoria é obrigatória!");
        }

        if (noticia.getResumo().trim().length() > 500) {
            throw new IllegalArgumentException("O resumo deve possuir no máximo 500 caracteres!");
        }
    }






    private Categoria validarCategoria(Categoria categoria) {

        if (categoria == null || categoria.getId() <= 0) {
            throw new IllegalArgumentException("Categoria inválida!");
        }

        Categoria categoriaExistente = categoriaRepository.buscarPorId(categoria.getId());

        if (categoriaExistente == null) {
            throw new IllegalArgumentException("Categoria não encontrada!");
        }

        return categoriaExistente;
    }





    private Noticia buscarNoticiaExistente(int id) {

        if (id <= 0) {
            throw new IllegalArgumentException("ID da notícia inválido!");
        }

        Noticia noticia = noticiaRepository.buscarPorId(id);

        if (noticia == null) {
            throw new IllegalArgumentException("Notícia não encontrada!");
        }

        return noticia;
    }





    private Usuario exigirAutenticado() {

        if (sessaoUsuario == null || !sessaoUsuario.estaAutenticado()) {
            throw new SecurityException("É necessário estar autenticado para realizar esta operação!");
        }

        Usuario usuarioSessao = sessaoUsuario.getUsuarioLogado();

        Usuario usuarioAtual = usuarioRepository.buscarPorId(usuarioSessao.getId());

        if (usuarioAtual == null || !usuarioAtual.getAtivo()) {

            sessaoUsuario.encerrar();

            throw new SecurityException("Sua conta está indisponivel. Faça login novamente.");
        }

        sessaoUsuario.iniciar(usuarioAtual);

        return usuarioAtual;
    }







    private Usuario exigirEditorOuAdmin() {

        Usuario usuario = exigirAutenticado();

        if (usuario.getPerfil() != Perfil.ADMIN && usuario.getPerfil() != Perfil.EDITOR) {
            throw new SecurityException("Voce não possui permissão para gerenciar notícias!");
        }

        return usuario;
    }




    private Usuario exigirAdministrador() {

        Usuario usuario = exigirAutenticado();

        if (usuario.getPerfil() != Perfil.ADMIN) {
            throw new SecurityException("Somente administradores podem excluir noticias!");
        }

        return usuario;
    }

}
