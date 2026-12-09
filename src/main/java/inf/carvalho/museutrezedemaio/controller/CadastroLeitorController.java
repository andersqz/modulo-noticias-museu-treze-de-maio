package inf.carvalho.museutrezedemaio.controller;

import inf.carvalho.museutrezedemaio.config.AppContext;
import inf.carvalho.museutrezedemaio.model.Usuario;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;

public class CadastroLeitorController {
    private final AppContext appContext;

    @FXML private TextField nomeField;
    @FXML private TextField emailField;
    @FXML private PasswordField senhaField;
    @FXML private PasswordField confirmarSenhaField;
    @FXML private Label mensagemLabel;

    public CadastroLeitorController(AppContext appContext) {
        this.appContext = appContext;
    }

    @FXML
    private void onCadastrar() {
        String senha = senhaField.getText();
        if (senha == null || !senha.equals(confirmarSenhaField.getText())) {
            mensagemLabel.setText("As senhas não coincidem.");
            return;
        }

        try {
            Usuario usuario = new Usuario();
            usuario.setNome(nomeField.getText());
            usuario.setEmail(emailField.getText());
            appContext.getUsuarioService().cadastrar(usuario, senha);
            AuxiliarTela.informacao("Cadastro realizado", "Sua conta de leitor foi criada. Faça login para continuar.");
            Navegacao.abrir(nomeField, appContext, "login-view.fxml", "Login");
        } catch (IllegalArgumentException e) {
            mensagemLabel.setText(e.getMessage());
        } catch (IOException | RuntimeException e) {
            mensagemLabel.setText("Não foi possível concluir o cadastro: " + e.getMessage());
        }
    }

    @FXML
    private void onVoltar() {
        try {
            Navegacao.abrir(nomeField, appContext, "login-view.fxml", "Login");
        } catch (IOException | RuntimeException e) {
            AuxiliarTela.erro("Navegação", e.getMessage());
        }
    }
}
