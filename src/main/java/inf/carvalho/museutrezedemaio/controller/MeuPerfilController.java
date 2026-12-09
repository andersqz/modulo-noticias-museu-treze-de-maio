package inf.carvalho.museutrezedemaio.controller;

import inf.carvalho.museutrezedemaio.config.AppContext;
import inf.carvalho.museutrezedemaio.model.Usuario;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;

public class MeuPerfilController {
    private final AppContext appContext;

    @FXML private TextField nomeField;
    @FXML private TextField emailField;
    @FXML private PasswordField senhaAtualField;
    @FXML private PasswordField novaSenhaField;
    @FXML private PasswordField confirmarSenhaField;
    @FXML private Label mensagemLabel;

    public MeuPerfilController(AppContext appContext) { this.appContext = appContext; }

    @FXML
    private void initialize() {
        try {
            Usuario usuario = appContext.getUsuarioService().buscarMeuPerfil();
            nomeField.setText(usuario.getNome());
            emailField.setText(usuario.getEmail());
        } catch (RuntimeException e) { mensagemLabel.setText(e.getMessage()); }
    }

    @FXML
    private void onSalvarDados() {
        try {
            Usuario usuario = appContext.getUsuarioService().buscarMeuPerfil();
            usuario.setNome(nomeField.getText());
            usuario.setEmail(emailField.getText());
            appContext.getUsuarioService().editar(usuario);
            mensagemLabel.setText("Seus dados foram atualizados.");
        } catch (RuntimeException e) { mensagemLabel.setText(e.getMessage()); }
    }

    @FXML
    private void onAlterarSenha() {
        if (novaSenhaField.getText() == null
                || !novaSenhaField.getText().equals(confirmarSenhaField.getText())) {
            mensagemLabel.setText("A nova senha e a confirmação não coincidem.");
            return;
        }
        try {
            appContext.getUsuarioService().alterarMinhaSenha(
                    senhaAtualField.getText(), novaSenhaField.getText());
            senhaAtualField.clear();
            novaSenhaField.clear();
            confirmarSenhaField.clear();
            mensagemLabel.setText("Senha alterada com sucesso.");
        } catch (RuntimeException e) { mensagemLabel.setText(e.getMessage()); }
    }

    @FXML private void onVoltar() {
        try { Navegacao.abrir(nomeField, appContext, "principal-view.fxml", "Início"); }
        catch (IOException | RuntimeException e) { AuxiliarTela.erro("Navegação", e.getMessage()); }
    }
}
