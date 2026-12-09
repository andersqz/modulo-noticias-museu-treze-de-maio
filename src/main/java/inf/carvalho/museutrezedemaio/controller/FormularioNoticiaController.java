package inf.carvalho.museutrezedemaio.controller;

import inf.carvalho.museutrezedemaio.config.AppContext;
import inf.carvalho.museutrezedemaio.model.Categoria;
import inf.carvalho.museutrezedemaio.model.Noticia;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

import java.io.IOException;

public class FormularioNoticiaController {
    private final AppContext appContext;
    private Integer noticiaId;

    @FXML private TextField tituloField;
    @FXML private TextField imagemField;
    @FXML private TextArea resumoArea;
    @FXML private TextArea textoArea;
    @FXML private ComboBox<Categoria> categoriaCombo;
    @FXML private Label tituloTelaLabel;
    @FXML private Label mensagemLabel;

    public FormularioNoticiaController(AppContext appContext) { this.appContext = appContext; }

    @FXML
    private void initialize() {
        categoriaCombo.setConverter(new StringConverter<Categoria>() {
            @Override public String toString(Categoria c) { return c == null ? "Selecione uma categoria" : c.getNome(); }
            @Override public Categoria fromString(String s) { return null; }
        });
        try {
            categoriaCombo.getItems().setAll(appContext.getCategoriaService().listarTodas());
        } catch (RuntimeException e) {
            mensagemLabel.setText(e.getMessage());
        }
    }

    public void setNoticiaId(Integer noticiaId) {
        this.noticiaId = noticiaId;
        if (noticiaId == null) {
            tituloTelaLabel.setText("Cadastrar notícia");
        } else {
            carregarNoticia();
        }
    }

    private void carregarNoticia() {
        try {
            Noticia n = appContext.getNoticiaService().buscarPorId(noticiaId);
            tituloTelaLabel.setText("Editar notícia");
            tituloField.setText(n.getTitulo());
            resumoArea.setText(n.getResumo());
            textoArea.setText(n.getTexto());
            imagemField.setText(n.getImagemCapa() == null ? "" : n.getImagemCapa());
            categoriaCombo.getItems().stream()
                    .filter(c -> c.getId() == n.getCategoria().getId())
                    .findFirst().ifPresent(categoriaCombo::setValue);
        } catch (RuntimeException e) {
            mensagemLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void onSalvar() {
        try {
            if (noticiaId == null) {
                Noticia nova = montarNoticia();
                appContext.getNoticiaService().cadastrar(nova);
                AuxiliarTela.informacao("Notícia cadastrada", "A notícia foi salva como rascunho.");
            } else {
                Noticia noticia = appContext.getNoticiaService().buscarPorId(noticiaId);
                preencher(noticia);
                appContext.getNoticiaService().editar(noticia);
                AuxiliarTela.informacao("Notícia atualizada", "As alterações foram salvas.");
            }
            Navegacao.abrir(tituloField, appContext, "gerenciar-noticias-view.fxml", "Gerenciar notícias");
        } catch (IllegalArgumentException | SecurityException e) {
            mensagemLabel.setText(e.getMessage());
        } catch (IOException | RuntimeException e) {
            AuxiliarTela.erro("Salvar notícia", e.getMessage());
        }
    }

    private Noticia montarNoticia() {
        Noticia n = new Noticia();
        preencher(n);
        return n;
    }

    private void preencher(Noticia n) {
        n.setTitulo(tituloField.getText());
        n.setResumo(resumoArea.getText());
        n.setTexto(textoArea.getText());
        n.setImagemCapa(imagemField.getText());
        n.setCategoria(categoriaCombo.getValue());
    }

    @FXML private void onCancelar() {
        try { Navegacao.abrir(tituloField, appContext, "gerenciar-noticias-view.fxml", "Gerenciar notícias"); }
        catch (IOException | RuntimeException e) { AuxiliarTela.erro("Navegação", e.getMessage()); }
    }
}
