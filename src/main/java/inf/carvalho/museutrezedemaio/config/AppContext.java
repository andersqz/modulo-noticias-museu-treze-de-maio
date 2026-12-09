
package inf.carvalho.museutrezedemaio.config;

import inf.carvalho.museutrezedemaio.repository.CategoriaRepository;
import inf.carvalho.museutrezedemaio.repository.NoticiaRepository;
import inf.carvalho.museutrezedemaio.repository.UsuarioRepository;

import inf.carvalho.museutrezedemaio.service.CategoriaService;
import inf.carvalho.museutrezedemaio.service.NoticiaService;
import inf.carvalho.museutrezedemaio.service.UsuarioService;
import inf.carvalho.museutrezedemaio.service.SessaoUsuario;

import java.sql.SQLException;

public class AppContext {

    private final SessaoUsuario sessaoUsuario;

    private final UsuarioService usuarioService;
    private final CategoriaService categoriaService;
    private final NoticiaService noticiaService;

    public AppContext() {

        sessaoUsuario = new SessaoUsuario();

        UsuarioRepository usuarioRepository =
                new UsuarioRepository();

        CategoriaRepository categoriaRepository =
                new CategoriaRepository();

        NoticiaRepository noticiaRepository =
                new NoticiaRepository();

        usuarioService = new UsuarioService(
                usuarioRepository,
                sessaoUsuario
        );

        categoriaService = new CategoriaService(
                categoriaRepository,
                usuarioRepository,
                sessaoUsuario
        );

        noticiaService = new NoticiaService(
                noticiaRepository,
                categoriaRepository,
                usuarioRepository,
                sessaoUsuario
        );
    }

    public SessaoUsuario getSessaoUsuario() {
        return sessaoUsuario;
    }

    public UsuarioService getUsuarioService() {
        return usuarioService;
    }

    public CategoriaService getCategoriaService() {
        return categoriaService;
    }

    public NoticiaService getNoticiaService() {
        return noticiaService;
    }
}
