package inf.carvalho.museutrezedemaio.controller;

import inf.carvalho.museutrezedemaio.config.AppContext;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.stage.Stage;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.net.URL;

public final class Navegacao {

    private static final String VIEW_PATH = "/inf/carvalho/museutrezedemaio/view/";

    private Navegacao() { }

    public static FXMLLoader criarLoader(String arquivo, AppContext contexto) {
        URL recurso = Navegacao.class.getResource(VIEW_PATH + arquivo);
        if (recurso == null) {
            throw new IllegalArgumentException("FXML não encontrado: " + arquivo);
        }

        FXMLLoader loader = new FXMLLoader(recurso);
        loader.setControllerFactory(tipo -> {
            try {
                Constructor<?> construtor = tipo.getConstructor(AppContext.class);
                return construtor.newInstance(contexto);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(
                        "Não foi possível criar o controller " + tipo.getName()
                                + ". Verifique se ele possui um construtor público que recebe AppContext.", e);
            }
        });
        return loader;
    }

    public static void abrir(Node origem, AppContext contexto, String arquivo, String titulo)
            throws IOException {
        Stage stage = obterStage(origem);
        FXMLLoader loader = criarLoader(arquivo, contexto);
        Parent root = loader.load();
        if ("login-view.fxml".equals(arquivo)) {
            exibir(stage, root, titulo, 480, 560);
        } else if ("cadastro-leitor-view.fxml".equals(arquivo)) {
            exibir(stage, root, titulo, 480, 620);
        } else {
            exibir(stage, root, titulo, 1180, 760);
        }
    }

    public static void abrirFormularioNoticia(Node origem, AppContext contexto, Integer noticiaId)
            throws IOException {
        Stage stage = obterStage(origem);
        FXMLLoader loader = criarLoader("form-noticia-view.fxml", contexto);
        Parent root = loader.load();
        FormularioNoticiaController controller = loader.getController();
        controller.setNoticiaId(noticiaId);
        exibir(stage, root, noticiaId == null ? "Nova notícia" : "Editar notícia", 1000, 760);
    }

    public static void abrirDetalheNoticia(Node origem, AppContext contexto, int noticiaId)
            throws IOException {
        Stage stage = obterStage(origem);
        FXMLLoader loader = criarLoader("detalhe-noticia-view.fxml", contexto);
        Parent root = loader.load();
        DetalheNoticiaController controller = loader.getController();
        controller.setNoticiaId(noticiaId);
        exibir(stage, root, "Notícia", 1000, 760);
    }

    private static Stage obterStage(Node origem) {
        if (origem == null || origem.getScene() == null || origem.getScene().getWindow() == null) {
            throw new IllegalStateException("Não foi possível localizar a janela atual.");
        }
        return (Stage) origem.getScene().getWindow();
    }

    private static void exibir(Stage stage, Parent root, String titulo, double largura, double altura) {
        Scene scene = new Scene(root, largura, altura);
        aplicarEstilo(scene);
        stage.setTitle("Museu Treze de Maio | " + titulo);
        stage.setScene(scene);
        stage.setMinWidth(largura < 900 ? 420 : 900);
        stage.setMinHeight(altura < 650 ? 500 : 650);
        stage.setWidth(largura);
        stage.setHeight(altura);
        stage.centerOnScreen();
        stage.show();
    }

    public static void aplicarEstilo(Scene scene) {
        URL css = Navegacao.class.getResource(VIEW_PATH + "estilos.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }
    }
}
