package inf.carvalho.museutrezedemaio.controller;

import inf.carvalho.museutrezedemaio.config.AppContext;
import inf.carvalho.museutrezedemaio.model.Perfil;
import inf.carvalho.museutrezedemaio.model.Usuario;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import java.io.IOException;

public class PrincipalController {
    private final AppContext appContext;

    @FXML private Label saudacaoLabel;
    @FXML private Label perfilLabel;
    @FXML private Button gerenciarNoticiasButton;
    @FXML private Button categoriasButton;
    @FXML private Button usuariosButton;

    public PrincipalController(AppContext appContext) {
        this.appContext = appContext;
    }

    @FXML
    private void initialize() {
        Usuario usuario = appContext.getSessaoUsuario().getUsuarioLogado();
        if (usuario == null) {
            saudacaoLabel.setText("Sessão não encontrada. Faça login novamente.");
            ocultarMenus();
            return;
        }

        saudacaoLabel.setText("Olá, " + usuario.getNome() + "!");
        perfilLabel.setText("Perfil: " + usuario.getPerfil());

        boolean admin = usuario.getPerfil() == Perfil.ADMIN;
        boolean editorOuAdmin = admin || usuario.getPerfil() == Perfil.EDITOR;

        gerenciarNoticiasButton.setVisible(editorOuAdmin);
        gerenciarNoticiasButton.setManaged(editorOuAdmin);
        categoriasButton.setVisible(admin);
        categoriasButton.setManaged(admin);
        usuariosButton.setVisible(admin);
        usuariosButton.setManaged(admin);
    }

    private void ocultarMenus() {
        gerenciarNoticiasButton.setVisible(false);
        gerenciarNoticiasButton.setManaged(false);
        categoriasButton.setVisible(false);
        categoriasButton.setManaged(false);
        usuariosButton.setVisible(false);
        usuariosButton.setManaged(false);
    }

    @FXML private void onAbrirFeed() { abrir("feed-view.fxml", "Feed de notícias"); }
    @FXML private void onGerenciarNoticias() { abrir("gerenciar-noticias-view.fxml", "Gerenciar notícias"); }
    @FXML private void onGerenciarCategorias() { abrir("gerenciar-categorias-view.fxml", "Gerenciar categorias"); }
    @FXML private void onGerenciarUsuarios() { abrir("gerenciar-usuarios-view.fxml", "Gerenciar usuários"); }
    @FXML private void onMeuPerfil() { abrir("meu-perfil-view.fxml", "Meu perfil"); }

    @FXML
    private void onSair() {
        appContext.getSessaoUsuario().encerrar();
        abrir("login-view.fxml", "Login");
    }

    private void abrir(String arquivo, String titulo) {
        try {
            Navegacao.abrir(saudacaoLabel, appContext, arquivo, titulo);
        } catch (IOException | RuntimeException e) {
            AuxiliarTela.erro("Navegação", e.getMessage());
        }
    }
}
