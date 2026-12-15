package com.autoplus.controller;

import com.autoplus.model.Reparacion;
import com.autoplus.model.Vehiculo;
import com.autoplus.service.TallerService;
import com.autoplus.util.Formato;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.time.LocalDate;

import static com.autoplus.util.Validacion.marcar;

/** H6 Ficha de vehículo y H7 Registrar reparación (H8: totales del vehículo). */
public class FichaController {

    @FXML private Label lblMatricula;
    @FXML private Label lblTipo;
    @FXML private Label lblFechaMatriculacion;
    @FXML private Label lblPropietario;
    @FXML private Label lblTelefono;

    @FXML private TableView<Reparacion> tablaReparaciones;
    @FXML private TableColumn<Reparacion, String> colFecha;
    @FXML private TableColumn<Reparacion, String> colMotivo;
    @FXML private TableColumn<Reparacion, String> colImporte;

    @FXML private DatePicker dpFecha;
    @FXML private TextField txtMotivo;
    @FXML private TextField txtImporte;
    @FXML private Label lblErrFecha;
    @FXML private Label lblErrMotivo;
    @FXML private Label lblErrImporte;

    @FXML private Label lblNumero;
    @FXML private Label lblCoste;

    private final TallerService servicio = TallerService.getInstance();
    private Vehiculo vehiculo;

    @FXML
    private void initialize() {
        // ---- H6 columnas del historial
        colFecha.setCellValueFactory(c -> Bindings.createStringBinding(
                () -> Formato.fecha(c.getValue().getFecha()), c.getValue().fechaProperty()));
        colMotivo.setCellValueFactory(c -> c.getValue().motivoProperty());
        colImporte.setCellValueFactory(c -> Bindings.createStringBinding(
                () -> Formato.euros(c.getValue().getImporte()), c.getValue().importeProperty()));
        colImporte.setStyle("-fx-alignment: CENTER-RIGHT;");
        // El historial se muestra en el orden en que se registra, sin ordenar por columnas.
        colFecha.setSortable(false);
        colMotivo.setSortable(false);
        colImporte.setSortable(false);

        // ---- H7 formulario de nueva reparación
        dpFecha.setConverter(Formato.conversorFecha());
        dpFecha.setValue(LocalDate.now());
        dpFecha.setDayCellFactory(selector -> new DateCell() {
            @Override
            public void updateItem(LocalDate dia, boolean vacia) {
                super.updateItem(dia, vacia);
                setDisable(vacia || dia.isAfter(LocalDate.now()));
            }
        });
    }

    /** Lo llama la ventana principal tras cargar la vista, para pasarle el vehículo elegido. */
    public void setVehiculo(Vehiculo vehiculo) {
        this.vehiculo = vehiculo;

        // ---- H6 datos del vehículo
        lblMatricula.setText(vehiculo.getMatricula());
        lblTipo.setText(vehiculo.getTipo().getEtiqueta());
        lblFechaMatriculacion.setText(textoOGuion(Formato.fecha(vehiculo.getFechaMatriculacion())));
        lblPropietario.setText(vehiculo.getPropietario());
        lblTelefono.setText(textoOGuion(vehiculo.getTelefono()));

        // La tabla usa la lista observable del vehículo: una reparación nueva aparece al momento.
        tablaReparaciones.setItems(vehiculo.getReparaciones());
        actualizarTotales();
    }

    // ------------------------------------------------------------------ H7

    @FXML
    private void onRegistrar() {
        boolean valido =
                marcar(dpFecha, lblErrFecha, servicio.validarFechaReparacion(dpFecha.getValue()))
                & marcar(txtMotivo, lblErrMotivo, servicio.validarMotivo(txtMotivo.getText()))
                & marcar(txtImporte, lblErrImporte, servicio.validarImporte(txtImporte.getText()));
        if (!valido) {
            return;
        }

        servicio.registrarReparacion(vehiculo, new Reparacion(
                dpFecha.getValue(),
                txtMotivo.getText().trim(),
                Formato.parsearImporte(txtImporte.getText())));

        txtMotivo.clear();
        txtImporte.clear();
        actualizarTotales();
        txtMotivo.requestFocus();
    }

    // ------------------------------------------------------------------ H8

    private void actualizarTotales() {
        lblNumero.setText("Reparaciones: " + vehiculo.getNumeroReparaciones());
        lblCoste.setText("Coste total: " + Formato.euros(vehiculo.getCosteTotal()));
    }

    @FXML
    private void onCerrar() {
        ((Stage) lblMatricula.getScene().getWindow()).close();
    }

    private static String textoOGuion(String texto) {
        return texto == null || texto.isBlank() ? "—" : texto;
    }
}
