package com.autoplus.controller;

import com.autoplus.model.TipoVehiculo;
import com.autoplus.model.Vehiculo;
import com.autoplus.service.TallerService;
import com.autoplus.util.Formato;
import com.autoplus.util.Ventanas;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.collections.ListChangeListener;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Window;

import java.util.Arrays;
import java.util.stream.Collectors;

public class PrincipalController {

    private static final String TODOS = "Todos";

    @FXML private TextField txtBusqueda;
    @FXML private ChoiceBox<String> chbTipo;
    @FXML private TableView<Vehiculo> tablaVehiculos;
    @FXML private TableColumn<Vehiculo, String> colMatricula;
    @FXML private TableColumn<Vehiculo, String> colTipo;
    @FXML private TableColumn<Vehiculo, String> colPropietario;
    @FXML private Button btnVerFicha;
    @FXML private Button btnEliminar;
    @FXML private Label lblResumen;
    @FXML private Label lblTotal;

    private final TallerService servicio = TallerService.getInstance();
    private FilteredList<Vehiculo> filtrados;

    @FXML
    private void initialize() {
        // ---- H1 Listado de vehículos
        colMatricula.setCellValueFactory(c -> c.getValue().matriculaProperty());
        colTipo.setCellValueFactory(c -> c.getValue().tipoProperty().asString());
        colPropietario.setCellValueFactory(c -> c.getValue().propietarioProperty());

        filtrados = new FilteredList<>(servicio.getVehiculos(), v -> true);
        SortedList<Vehiculo> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tablaVehiculos.comparatorProperty());
        tablaVehiculos.setItems(ordenados);

        tablaVehiculos.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2 && seleccionado() != null) {
                onVerFicha();
            }
        });

        // ---- H2 Búsqueda
        chbTipo.getItems().add(TODOS);
        for (TipoVehiculo tipo : TipoVehiculo.values()) {
            chbTipo.getItems().add(tipo.getEtiqueta());
        }
        chbTipo.setValue(TODOS);
        txtBusqueda.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro());
        chbTipo.valueProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro());

        // ---- H3 Baja de vehículo (y acceso a la ficha): solo con una fila seleccionada
        BooleanBinding sinSeleccion = tablaVehiculos.getSelectionModel().selectedItemProperty().isNull();
        btnVerFicha.disableProperty().bind(sinSeleccion);
        btnEliminar.disableProperty().bind(sinSeleccion);

        // ---- H4 Resumen
        servicio.getVehiculos().addListener((ListChangeListener<Vehiculo>) cambio -> actualizarResumen());
        lblTotal.textProperty().bind(Bindings.createStringBinding(
                () -> "Total facturado: " + Formato.euros(servicio.getTotalFacturado()),
                servicio.totalFacturadoProperty()));
        actualizarResumen();
    }

    // ------------------------------------------------------------------ H2

    private void aplicarFiltro() {
        String texto = Formato.normalizarMatricula(txtBusqueda.getText());
        String tipo = chbTipo.getValue();
        boolean todos = tipo == null || TODOS.equals(tipo);
        filtrados.setPredicate(v ->
                v.getMatricula().contains(texto) && (todos || v.getTipo().getEtiqueta().equals(tipo)));
    }

    // ------------------------------------------------------------------ H4

    private void actualizarResumen() {
        lblResumen.setText(Arrays.stream(TipoVehiculo.values())
                .map(t -> t.getPlural() + ": " + servicio.contar(t))
                .collect(Collectors.joining("   ·   ")));
    }

    // ------------------------------------------------------------ acciones

    // H5 abre la ventana de alta
    @FXML
    private void onNuevo() {
        Ventanas.<AltaController>abrirModal("alta", "Alta de vehículo", ventana(), null);
    }

    // H6 abre la ficha del vehículo seleccionado
    @FXML
    private void onVerFicha() {
        Vehiculo vehiculo = seleccionado();
        if (vehiculo == null) {
            return;
        }
        Ventanas.abrirModal("ficha", "Ficha de vehículo", ventana(),
                (FichaController c) -> c.setVehiculo(vehiculo));
    }

    // H3 Baja de vehículo, con confirmación
    @FXML
    private void onEliminar() {
        Vehiculo vehiculo = seleccionado();
        if (vehiculo == null) {
            return;
        }
        ButtonType eliminar = new ButtonType("Eliminar", ButtonData.OK_DONE);
        ButtonType cancelar = new ButtonType("Cancelar", ButtonData.CANCEL_CLOSE);

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.initOwner(ventana());
        alerta.setTitle("Taller AutoPlus - Eliminar vehículo");
        alerta.setHeaderText("¿Eliminar el vehículo " + vehiculo.getMatricula() + "?");
        alerta.setGraphic(null);
        alerta.setContentText("Se borrarán también sus reparaciones. Esta acción no se puede deshacer.");
        alerta.getButtonTypes().setAll(eliminar, cancelar);
        alerta.getDialogPane().getStylesheets().add(Ventanas.css());
        // Por seguridad, el botón por defecto (Intro) es Cancelar.
        ((Button) alerta.getDialogPane().lookupButton(eliminar)).setDefaultButton(false);
        ((Button) alerta.getDialogPane().lookupButton(cancelar)).setDefaultButton(true);

        alerta.showAndWait()
                .filter(boton -> boton == eliminar)
                .ifPresent(boton -> servicio.eliminarVehiculo(vehiculo));
    }

    // -------------------------------------------------------------- auxiliares

    private Vehiculo seleccionado() {
        return tablaVehiculos.getSelectionModel().getSelectedItem();
    }

    private Window ventana() {
        return tablaVehiculos.getScene().getWindow();
    }
}
