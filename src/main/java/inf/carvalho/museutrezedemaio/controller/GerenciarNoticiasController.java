package inf.carvalho.museutrezedemaio.controller;

import inf.carvalho.museutrezedemaio.config.AppContext;
import inf.carvalho.museutrezedemaio.model.Noticia;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class GerenciarNoticiasController {
    private final AppContext appContext;
    private final ObservableList<Noticia> noticias = FXCollections.observableArrayList();
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML private TableView<Noticia> noticiasTable;
    @FXML private TableColumn<Noticia, String> tituloColumn;
    @FXML private TableColumn<Noticia, String> categoriaColumn;
    @FXML private TableColumn<Noticia, String> statusColumn;
    @FXML private TableColumn<Noticia, String> autorColumn;
    @FXML private TableColumn<Noticia, String> dataColumn;
    @FXML private TableColumn<Noticia, String> destaqueColumn;
    @FXML private Label mensagemLabel;

    public GerenciarNoticiasController(AppContext appContext) { this.appContext = appContext; }

    @FXML
    private void initialize() {
        tituloColumn.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getTitulo()));
        categoriaColumn.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getCategoria() == null ? "—" : d.getValue().getCategoria().getNome()));
        statusColumn.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getStatus().name()));
        autorColumn.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getAutor() == null ? "—" : d.getValue().getAutor().getNome()));
        dataColumn.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getDataPublicacao() == null ? "—" : d.getValue().getDataPublicacao().format(DATA)));
        destaqueColumn.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().isDestaque() ? "Sim" : "Não"));
        noticiasTable.setItems(noticias);
        carregar();
    }

    private void carregar() {
        try {
            List<Noticia> lista = appContext.getNoticiaService().listarTodos();
            noticias.setAll(lista);
            mensagemLabel.setText(lista.size() + " notícia(s) cadastrada(s).");
        } catch (RuntimeException e) {
            mensagemLabel.setText(e.getMessage());
        }
    }

    private Noticia selecionada() {
        Noticia n = noticiasTable.getSelectionModel().getSelectedItem();
        if (n == null) AuxiliarTela.aviso("Selecione uma notícia", "Escolha uma notícia na tabela.");
        return n;
    }

    @FXML private void onNova() {
        try { Navegacao.abrirFormularioNoticia(noticiasTable, appContext, null); }
        catch (IOException | RuntimeException e) { AuxiliarTela.erro("Nova notícia", e.getMessage()); }
    }

    @FXML private void onEditar() {
        Noticia n = selecionada();
        if (n == null) return;
        try { Navegacao.abrirFormularioNoticia(noticiasTable, appContext, n.getId()); }
        catch (IOException | RuntimeException e) { AuxiliarTela.erro("Editar notícia", e.getMessage()); }
    }

    @FXML private void onPublicar() {
        Noticia n = selecionada();
        if (n == null) return;
        executar("Publicar notícia", () -> appContext.getNoticiaService().publicar(n.getId()));
    }

    @FXML private void onArquivar() {
        Noticia n = selecionada();
        if (n == null) return;
        if (AuxiliarTela.confirmar("Arquivar notícia", "Deseja arquivar a notícia selecionada?")) {
            executar("Arquivar notícia", () -> appContext.getNoticiaService().arquivar(n.getId()));
        }
    }

    @FXML private void onDestaque() {
        Noticia n = selecionada();
        if (n == null) return;
        executar("Destaque", () -> appContext.getNoticiaService().alterarDestaque(n.getId(), !n.isDestaque()));
    }

    @FXML private void onExcluir() {
        Noticia n = selecionada();
        if (n == null) return;
        if (AuxiliarTela.confirmar("Excluir notícia", "A exclusão é permanente. Deseja continuar?")) {
            executar("Excluir notícia", () -> appContext.getNoticiaService().excluir(n.getId()));
        }
    }

    @FXML private void onVisualizar() {
        Noticia n = selecionada();
        if (n == null) return;
        try { Navegacao.abrirDetalheNoticia(noticiasTable, appContext, n.getId()); }
        catch (IOException | RuntimeException e) { AuxiliarTela.erro("Visualizar notícia", e.getMessage()); }
    }

    @FXML private void onAtualizar() { carregar(); }
    @FXML private void onVoltar() {
        try { Navegacao.abrir(noticiasTable, appContext, "principal-view.fxml", "Início"); }
        catch (IOException | RuntimeException e) { AuxiliarTela.erro("Navegação", e.getMessage()); }
    }

    private void executar(String titulo, Runnable operacao) {
        try {
            operacao.run();
            carregar();
            mensagemLabel.setText(titulo + ": operação concluída.");
        } catch (RuntimeException e) {
            AuxiliarTela.erro(titulo, e.getMessage());
        }
    }
}
