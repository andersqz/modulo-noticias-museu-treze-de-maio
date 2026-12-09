package inf.carvalho.museutrezedemaio.service;

import inf.carvalho.museutrezedemaio.model.Perfil;
import inf.carvalho.museutrezedemaio.model.Usuario;

public class SessaoUsuario {

    private Usuario usuarioLogado;

    public void iniciar(Usuario usuario) {

        if (usuario == null || !usuario.getAtivo()) {

            throw new IllegalArgumentException("Não é possível iniciar uma sessão com este usuário!");
        }

        this.usuarioLogado = usuario;
    }

    public void encerrar() {
        usuarioLogado = null;
    }


    public Usuario getUsuarioLogado() {
        return usuarioLogado;
    }

    public boolean estaAutenticado() {
        return usuarioLogado != null;
    }

    public boolean possuiPerfil(Perfil perfil) {

        return estaAutenticado() && usuarioLogado.getPerfil() == perfil;
    }
}
