package com.autoplus.util;

import javafx.scene.Node;
import javafx.scene.control.Label;

/** Muestra u oculta el mensaje de error de un campo de formulario. */
public final class Validacion {

    private static final String CLASE_INVALIDO = "invalido";

    private Validacion() {
    }

    /**
     * @param mensaje texto del error, o null si el campo es válido
     * @return true si el campo es válido
     */
    public static boolean marcar(Node campo, Label etiquetaError, String mensaje) {
        boolean valido = mensaje == null;
        etiquetaError.setText(valido ? "" : " " + mensaje);
        etiquetaError.setVisible(!valido);
        etiquetaError.setManaged(!valido);
        if (valido) {
            campo.getStyleClass().remove(CLASE_INVALIDO);
        } else if (!campo.getStyleClass().contains(CLASE_INVALIDO)) {
            campo.getStyleClass().add(CLASE_INVALIDO);
        }
        return valido;
    }
}
