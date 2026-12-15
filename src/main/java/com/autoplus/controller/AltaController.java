package com.autoplus.controller;

import com.autoplus.model.TipoVehiculo;
import com.autoplus.model.Vehiculo;
import com.autoplus.service.TallerService;
import com.autoplus.util.Formato;
import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.stage.Stage;

import java.time.LocalDate;

import static com.autoplus.util.Validacion.marcar;

/** H5 Alta de vehículo. */
public class AltaController {

    @FXML private TextField txtMatricula;
    @FXML private ChoiceBox<TipoVehiculo> chbTipo;
    @FXML private DatePicker dpFecha;
    @FXML private TextField txtPropietario;
    @FXML private TextField txtTelefono;

    @FXML private Label lblErrMatricula;
    @FXML private Label lblErrTipo;
    @FXML private Label lblErrFecha;
    @FXML private Label lblErrPropietario;
    @FXML private Label lblErrTelefono;

    private final TallerService servicio = TallerService.getInstance();

    @FXML
    private void initialize() {
        chbTipo.getItems().setAll(TipoVehiculo.values());

        dpFecha.setConverter(Formato.conversorFecha());
        dpFecha.setPromptText("dd/mm/aaaa");
        // No se pueden elegir fechas futuras en el calendario.
        dpFecha.setDayCellFactory(selector -> new DateCell() {
            @Override
            public void updateItem(LocalDate dia, boolean vacia) {
                super.updateItem(dia, vacia);
                setDisable(vacia || dia.isAfter(LocalDate.now()));
            }
        });

        // El teléfono solo admite cifras: se bloquea cualquier otro carácter al teclear o pegar.
        txtTelefono.setTextFormatter(new TextFormatter<String>(
                cambio -> cambio.getControlNewText().matches("\\d{0,15}") ? cambio : null));
    }

    @FXML
    private void onGuardar() {
        // Se usa & (y no &&) para que se muestren todos los errores a la vez.
        boolean valido =
                marcar(txtMatricula, lblErrMatricula, servicio.validarMatricula(txtMatricula.getText()))
                & marcar(chbTipo, lblErrTipo, servicio.validarTipo(chbTipo.getValue()))
                & marcar(dpFecha, lblErrFecha, servicio.validarFechaMatriculacion(dpFecha.getValue()))
                & marcar(txtPropietario, lblErrPropietario, servicio.validarPropietario(txtPropietario.getText()))
                & marcar(txtTelefono, lblErrTelefono, servicio.validarTelefono(txtTelefono.getText()));
        if (!valido) {
            return;
        }

        Vehiculo vehiculo = new Vehiculo(
                Formato.normalizarMatricula(txtMatricula.getText()),
                chbTipo.getValue(),
                dpFecha.getValue(),
                txtPropietario.getText().trim(),
                txtTelefono.getText());
        servicio.agregarVehiculo(vehiculo);
        cerrar();
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    private void cerrar() {
        ((Stage) txtMatricula.getScene().getWindow()).close();
    }
}
