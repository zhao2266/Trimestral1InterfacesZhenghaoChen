package com.autoplus.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.function.Consumer;

/** Utilidades para abrir ventanas con el mismo estilo, icono y título. */
public final class Ventanas {

    private static final String BASE = "/com/autoplus/";

    private Ventanas() {
    }

    public static String css() {
        return Ventanas.class.getResource(BASE + "estilo.css").toExternalForm();
    }

    public static Image logo() {
        return new Image(Ventanas.class.getResource(BASE + "logo.png").toExternalForm());
    }

    public static Image icono() {
        return new Image(Ventanas.class.getResource(BASE + "icono.png").toExternalForm());
    }

    /** Aplica a un Stage la escena, la hoja de estilos, el icono y el título comunes. */
    public static void configurar(Stage stage, String titulo, Parent raiz) {
        Scene escena = new Scene(raiz);
        escena.getStylesheets().add(Ventanas.css());
        stage.setTitle("Taller AutoPlus - " + titulo);
        stage.getIcons().add(icono());
        stage.setScene(escena);
    }

    /**
     * Abre una ventana modal y espera a que se cierre.
     *
     * @param vista         nombre del FXML sin extensión (alta, ficha...)
     * @param inicializador recibe el controlador para pasarle datos (puede ser null)
     */
    public static <T> void abrirModal(String vista, String titulo, Window propietario,
                                      Consumer<T> inicializador) {
        try {
            FXMLLoader loader = new FXMLLoader(Ventanas.class.getResource(BASE + "view/" + vista + ".fxml"));
            Parent raiz = loader.load();
            T controlador = loader.getController();
            if (inicializador != null) {
                inicializador.accept(controlador);
            }
            Stage stage = new Stage();
            configurar(stage, titulo, raiz);
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(propietario);
            stage.showAndWait();
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo cargar la vista " + vista, e);
        }
    }
}
