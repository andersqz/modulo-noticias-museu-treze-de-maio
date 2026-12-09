package inf.carvalho.museutrezedemaio.controller;

import inf.carvalho.museutrezedemaio.config.AppContext;
import inf.carvalho.museutrezedemaio.model.Usuario;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;

public class LoginController {
    private final AppContext appContext;

    @FXML private TextField emailField;
    @FXML private PasswordField senhaField;
    @FXML private Label mensagemLabel;

    public LoginController(AppContext appContext) {
        this.appContext = appContext;
    }

    @FXML
    private void onEntrar() {
        try {
            Usuario usuario = appContext.getUsuarioService().autenticar(
                    emailField.getText(), senhaField.getText());
            appContext.getSessaoUsuario().iniciar(usuario);
            Navegacao.abrir(emailField, appContext, "principal-view.fxml", "Início");
        } catch (IllegalArgumentException | SecurityException e) {
            mensagemLabel.setText(e.getMessage());
            senhaField.clear();
        } catch (IOException | RuntimeException e) {
            mensagemLabel.setText("Não foi possível abrir a área principal: " + e.getMessage());
        }
    }

    @FXML
    private void onAbrirCadastro() {
        try {
            Navegacao.abrir(emailField, appContext, "cadastro-leitor-view.fxml", "Criar conta");
        } catch (IOException | RuntimeException e) {
            AuxiliarTela.erro("Navegação", e.getMessage());
        }
    }
}
