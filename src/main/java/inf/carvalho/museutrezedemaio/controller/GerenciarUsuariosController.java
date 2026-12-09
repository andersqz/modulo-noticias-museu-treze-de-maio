package inf.carvalho.museutrezedemaio.controller;

import inf.carvalho.museutrezedemaio.config.AppContext;
import inf.carvalho.museutrezedemaio.model.Perfil;
import inf.carvalho.museutrezedemaio.model.Usuario;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class GerenciarUsuariosController {
    private final AppContext appContext;
    private final ObservableList<Usuario> usuarios = FXCollections.observableArrayList();
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML private TableView<Usuario> usuariosTable;
    @FXML private TableColumn<Usuario, String> nomeColumn;
    @FXML private TableColumn<Usuario, String> emailColumn;
    @FXML private TableColumn<Usuario, String> perfilColumn;
    @FXML private TableColumn<Usuario, String> ativoColumn;
    @FXML private TableColumn<Usuario, String> criadoEmColumn;
    @FXML private TextField nomeField;
    @FXML private TextField emailField;
    @FXML private PasswordField senhaField;
    @FXML private ComboBox<Perfil> perfilCombo;
    @FXML private Label mensagemLabel;

    public GerenciarUsuariosController(AppContext appContext) { this.appContext = appContext; }

    @FXML
    private void initialize() {
        nomeColumn.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getNome()));
        emailColumn.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getEmail()));
        perfilColumn.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getPerfil().name()));
        ativoColumn.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getAtivo() ? "Ativo" : "Inativo"));
        criadoEmColumn.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getCriadoEm() == null ? "—" : d.getValue().getCriadoEm().format(DATA)));
        usuariosTable.setItems(usuarios);
        perfilCombo.getItems().setAll(Perfil.values());
        perfilCombo.setValue(Perfil.LEITOR);
        carregar();
    }

    private void carregar() {
        try {
            List<Usuario> lista = appContext.getUsuarioService().listarTodos();
            usuarios.setAll(lista);
            mensagemLabel.setText(lista.size() + " usuário(s) cadastrado(s).");
        } catch (RuntimeException e) { mensagemLabel.setText(e.getMessage()); }
    }

    @FXML
    private void onCadastrar() {
        try {
            Usuario novo = new Usuario();
            novo.setNome(nomeField.getText());
            novo.setEmail(emailField.getText());
            appContext.getUsuarioService().cadastrarPeloAdministrador(
                    novo, senhaField.getText(), perfilCombo.getValue());
            limparFormulario();
            carregar();
            AuxiliarTela.informacao("Usuário cadastrado", "A conta foi criada com sucesso.");
        } catch (RuntimeException e) { AuxiliarTela.erro("Cadastrar usuário", e.getMessage()); }
    }

    @FXML
    private void onAlternarStatus() {
        Usuario selecionado = usuariosTable.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            AuxiliarTela.aviso("Selecione um usuário", "Escolha um usuário na tabela.");
            return;
        }
        boolean novoStatus = !selecionado.getAtivo();
        String acao = novoStatus ? "ativar" : "desativar";
        if (!AuxiliarTela.confirmar("Alterar situação", "Deseja " + acao + " " + selecionado.getNome() + "?")) return;
        try {
            appContext.getUsuarioService().alterarStatus(selecionado.getId(), novoStatus);
            carregar();
        } catch (RuntimeException e) { AuxiliarTela.erro("Alterar situação", e.getMessage()); }
    }

    @FXML private void onAtualizar() { carregar(); }
    @FXML private void onLimpar() { limparFormulario(); }

    private void limparFormulario() {
        nomeField.clear();
        emailField.clear();
        senhaField.clear();
        perfilCombo.setValue(Perfil.LEITOR);
    }

    @FXML private void onVoltar() {
        try { Navegacao.abrir(usuariosTable, appContext, "principal-view.fxml", "Início"); }
        catch (IOException | RuntimeException e) { AuxiliarTela.erro("Navegação", e.getMessage()); }
    }
}
