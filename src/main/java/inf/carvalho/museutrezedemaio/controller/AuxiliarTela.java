package inf.carvalho.museutrezedemaio.controller;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.util.Optional;

final class AuxiliarTela {
    private AuxiliarTela() { }

    static void informacao(String titulo, String mensagem) {
        mostrar(Alert.AlertType.INFORMATION, titulo, mensagem);
    }

    static void erro(String titulo, String mensagem) {
        mostrar(Alert.AlertType.ERROR, titulo, mensagem);
    }

    static void aviso(String titulo, String mensagem) {
        mostrar(Alert.AlertType.WARNING, titulo, mensagem);
    }

    static boolean confirmar(String titulo, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        Optional<ButtonType> resposta = alert.showAndWait();
        return resposta.isPresent() && resposta.get() == ButtonType.OK;
    }

    private static void mostrar(Alert.AlertType tipo, String titulo, String mensagem) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem == null ? "Ocorreu um erro inesperado." : mensagem);
        alert.showAndWait();
    }
}
