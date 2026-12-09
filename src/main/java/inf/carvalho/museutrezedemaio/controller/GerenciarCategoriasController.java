package inf.carvalho.museutrezedemaio.controller;

import inf.carvalho.museutrezedemaio.config.AppContext;
import inf.carvalho.museutrezedemaio.model.Categoria;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.util.List;

public class GerenciarCategoriasController {
    private final AppContext appContext;
    private final ObservableList<Categoria> categorias = FXCollections.observableArrayList();
    private Integer categoriaIdSelecionada;

    @FXML private TableView<Categoria> categoriasTable;
    @FXML private TableColumn<Categoria, String> nomeColumn;
    @FXML private TableColumn<Categoria, String> descricaoColumn;
    @FXML private TextField nomeField;
    @FXML private TextArea descricaoArea;
    @FXML private Label mensagemLabel;

    public GerenciarCategoriasController(AppContext appContext) { this.appContext = appContext; }

    @FXML
    private void initialize() {
        nomeColumn.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getNome()));
        descricaoColumn.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getDescricao() == null ? "—" : d.getValue().getDescricao()));
        categoriasTable.setItems(categorias);
        categoriasTable.getSelectionModel().selectedItemProperty().addListener((obs, antigo, atual) -> preencherFormulario(atual));
        carregar();
    }

    private void carregar() {
        try {
            List<Categoria> lista = appContext.getCategoriaService().listarTodas();
            categorias.setAll(lista);
            mensagemLabel.setText(lista.size() + " categoria(s).");
        } catch (RuntimeException e) { mensagemLabel.setText(e.getMessage()); }
    }

    private void preencherFormulario(Categoria c) {
        if (c == null) return;
        categoriaIdSelecionada = c.getId();
        nomeField.setText(c.getNome());
        descricaoArea.setText(c.getDescricao() == null ? "" : c.getDescricao());
    }

    @FXML
    private void onSalvar() {
        try {
            Categoria c = new Categoria(
                    categoriaIdSelecionada == null ? 0 : categoriaIdSelecionada,
                    nomeField.getText(), descricaoArea.getText());
            if (categoriaIdSelecionada == null) {
                appContext.getCategoriaService().cadastrar(c);
                mensagemLabel.setText("Categoria cadastrada.");
            } else {
                appContext.getCategoriaService().editar(c);
                mensagemLabel.setText("Categoria atualizada.");
            }
            limparFormulario();
            carregar();
        } catch (RuntimeException e) { AuxiliarTela.erro("Salvar categoria", e.getMessage()); }
    }

    @FXML private void onNova() { limparFormulario(); }

    @FXML
    private void onExcluir() {
        if (categoriaIdSelecionada == null) {
            AuxiliarTela.aviso("Selecione uma categoria", "Escolha uma categoria para excluir.");
            return;
        }
        if (!AuxiliarTela.confirmar("Excluir categoria", "Deseja excluir esta categoria? Categorias vinculadas a notícias podem ser protegidas pela chave estrangeira.")) return;
        try {
            appContext.getCategoriaService().excluir(categoriaIdSelecionada);
            limparFormulario();
            carregar();
        } catch (RuntimeException e) { AuxiliarTela.erro("Excluir categoria", e.getMessage()); }
    }

    private void limparFormulario() {
        categoriaIdSelecionada = null;
        categoriasTable.getSelectionModel().clearSelection();
        nomeField.clear();
        descricaoArea.clear();
    }

    @FXML private void onAtualizar() { carregar(); }
    @FXML private void onVoltar() {
        try { Navegacao.abrir(categoriasTable, appContext, "principal-view.fxml", "Início"); }
        catch (IOException | RuntimeException e) { AuxiliarTela.erro("Navegação", e.getMessage()); }
    }
}
