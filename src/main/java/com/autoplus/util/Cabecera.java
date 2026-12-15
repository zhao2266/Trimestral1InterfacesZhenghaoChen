package com.autoplus.util;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

public class Cabecera extends HBox {

    /** Nombre y apellidos del alumno (visible en todas las ventanas). */
    public static final String ALUMNO = "Zhenghao Chen";

    private final StringProperty titulo = new SimpleStringProperty("");

    public Cabecera() {
        getStyleClass().add("cabecera");

        ImageView logo = new ImageView(Ventanas.logo());
        logo.setPreserveRatio(true);
        logo.setFitHeight(48);

        Label lblTitulo = new Label();
        lblTitulo.getStyleClass().add("titulo");
        lblTitulo.textProperty().bind(titulo);

        Region espacio = new Region();
        HBox.setHgrow(espacio, Priority.ALWAYS);

        Label lblAlumno = new Label(ALUMNO);
        lblAlumno.getStyleClass().add("alumno");

        getChildren().addAll(logo, lblTitulo, espacio, lblAlumno);
    }

    public String getTitulo() {
        return titulo.get();
    }

    public void setTitulo(String valor) {
        titulo.set(valor);
    }

    public StringProperty tituloProperty() {
        return titulo;
    }
}
