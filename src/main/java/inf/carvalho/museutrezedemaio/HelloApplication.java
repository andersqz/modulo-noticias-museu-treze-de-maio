package inf.carvalho.museutrezedemaio;

import inf.carvalho.museutrezedemaio.config.AppContext;
import inf.carvalho.museutrezedemaio.controller.Navegacao;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class HelloApplication extends Application {

    private AppContext appContext;

    @Override
    public void start(Stage stage) throws Exception {
        try {
            appContext = new AppContext();
            FXMLLoader loader = Navegacao.criarLoader("login-view.fxml", appContext);
            Parent root = loader.load();

            Scene scene = new Scene(root, 480, 560);
            Navegacao.aplicarEstilo(scene);

            stage.setTitle("Museu Treze de Maio | Notícias");
            stage.setMinWidth(420);
            stage.setMinHeight(500);
            stage.setScene(scene);
            stage.show();
        } catch (RuntimeException e) {
            throw new IllegalStateException("Não foi possível iniciar a aplicação. Verifique a conexão com o banco e as configurações.", e);
        }
    }

    @Override
    public void stop() {
        if (appContext != null && appContext.getSessaoUsuario() != null) {
            appContext.getSessaoUsuario().encerrar();
        }
    }
}
