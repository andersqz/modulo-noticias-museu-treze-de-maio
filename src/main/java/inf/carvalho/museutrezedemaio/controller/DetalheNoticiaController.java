package inf.carvalho.museutrezedemaio.controller;

import inf.carvalho.museutrezedemaio.config.AppContext;
import inf.carvalho.museutrezedemaio.model.Noticia;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;

import java.time.format.DateTimeFormatter;

public class DetalheNoticiaController {
    private final AppContext appContext;
    private int noticiaId;

    @FXML private Label tituloLabel;
    @FXML private Label resumoLabel;
    @FXML private Label categoriaLabel;
    @FXML private Label autorLabel;
    @FXML private Label dataLabel;
    @FXML private TextArea textoArea;
    @FXML private Label mensagemLabel;

    public DetalheNoticiaController(AppContext appContext) { this.appContext = appContext; }

    public void setNoticiaId(int noticiaId) {
        this.noticiaId = noticiaId;
        carregar();
    }

    private void carregar() {
        try {
            Noticia n = appContext.getNoticiaService().buscarPorId(noticiaId);
            tituloLabel.setText(n.getTitulo());
            resumoLabel.setText(n.getResumo());
            categoriaLabel.setText(n.getCategoria() == null ? "—" : n.getCategoria().getNome());
            autorLabel.setText(n.getAutor() == null ? "—" : n.getAutor().getNome());
            dataLabel.setText(n.getDataPublicacao() == null ? "—" : n.getDataPublicacao().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
            textoArea.setText(n.getTexto());
        } catch (RuntimeException e) {
            mensagemLabel.setText(e.getMessage());
        }
    }

    @FXML private void onVoltar() {
        try { Navegacao.abrir(tituloLabel, appContext, "feed-view.fxml", "Feed de notícias"); }
        catch (Exception e) { AuxiliarTela.erro("Navegação", e.getMessage()); }
    }
}
