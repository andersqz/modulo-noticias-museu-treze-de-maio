package inf.carvalho.museutrezedemaio.controller;

import inf.carvalho.museutrezedemaio.config.AppContext;
import inf.carvalho.museutrezedemaio.model.Categoria;
import inf.carvalho.museutrezedemaio.model.Noticia;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class FeedController {
    private final AppContext appContext;
    private final ObservableList<Noticia> noticias = FXCollections.observableArrayList();
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML private TextField pesquisaField;
    @FXML private ComboBox<Categoria> categoriaCombo;
    @FXML private TableView<Noticia> noticiasTable;
    @FXML private TableColumn<Noticia, String> tituloColumn;
    @FXML private TableColumn<Noticia, String> categoriaColumn;
    @FXML private TableColumn<Noticia, String> dataColumn;
    @FXML private TableColumn<Noticia, String> destaqueColumn;
    @FXML private Label resultadoLabel;

    public FeedController(AppContext appContext) { this.appContext = appContext; }

    @FXML
    private void initialize() {
        tituloColumn.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getTitulo()));
        categoriaColumn.setCellValueFactory(d -> new ReadOnlyStringWrapper(
                d.getValue().getCategoria() == null ? "—" : d.getValue().getCategoria().getNome()));
        dataColumn.setCellValueFactory(d -> new ReadOnlyStringWrapper(
                d.getValue().getDataPublicacao() == null ? "—" : d.getValue().getDataPublicacao().format(DATA)));
        destaqueColumn.setCellValueFactory(d -> new ReadOnlyStringWrapper(
                d.getValue().isDestaque() ? "Sim" : "Não"));
        noticiasTable.setItems(noticias);

        categoriaCombo.setConverter(new StringConverter<Categoria>() {
            @Override public String toString(Categoria c) { return c == null ? "Todas as categorias" : c.getNome(); }
            @Override public Categoria fromString(String s) { return null; }
        });

        try {
            categoriaCombo.getItems().setAll(appContext.getCategoriaService().listarTodas());
            carregarFeed();
        } catch (RuntimeException e) {
            resultadoLabel.setText(e.getMessage());
        }
    }

    @FXML private void onPesquisar() {
        try {
            String palavra = pesquisaField.getText();
            Categoria categoria = categoriaCombo.getValue();
            List<Noticia> resultado;
            if (palavra != null && !palavra.isBlank()) {
                resultado = appContext.getNoticiaService().buscarPorPalavra(palavra);
                if (categoria != null) {
                    resultado = resultado.stream()
                            .filter(n -> n.getCategoria() != null && n.getCategoria().getId() == categoria.getId())
                            .collect(Collectors.toList());
                }
            } else if (categoria != null) {
                resultado = appContext.getNoticiaService().buscarPorCategoria(categoria.getId());
            } else {
                resultado = appContext.getNoticiaService().listarPublicadas();
            }
            noticias.setAll(resultado);
            resultadoLabel.setText(resultado.size() + " notícia(s) encontrada(s).");
        } catch (RuntimeException e) {
            AuxiliarTela.erro("Pesquisa", e.getMessage());
        }
    }

    @FXML private void onLimpar() {
        pesquisaField.clear();
        categoriaCombo.setValue(null);
        carregarFeed();
    }

    @FXML private void onAbrirNoticia() {
        Noticia selecionada = noticiasTable.getSelectionModel().getSelectedItem();
        if (selecionada == null) {
            AuxiliarTela.aviso("Selecione uma notícia", "Escolha uma notícia para visualizar.");
            return;
        }
        try {
            Navegacao.abrirDetalheNoticia(noticiasTable, appContext, selecionada.getId());
        } catch (IOException | RuntimeException e) {
            AuxiliarTela.erro("Abrir notícia", e.getMessage());
        }
    }

    @FXML private void onVoltar() { voltar(); }

    private void carregarFeed() {
        try {
            List<Noticia> lista = appContext.getNoticiaService().listarPublicadas();
            noticias.setAll(lista);
            resultadoLabel.setText(lista.size() + " notícia(s) publicadas.");
        } catch (RuntimeException e) {
            AuxiliarTela.erro("Feed", e.getMessage());
        }
    }

    private void voltar() {
        try { Navegacao.abrir(noticiasTable, appContext, "principal-view.fxml", "Início"); }
        catch (IOException | RuntimeException e) { AuxiliarTela.erro("Navegação", e.getMessage()); }
    }
}
