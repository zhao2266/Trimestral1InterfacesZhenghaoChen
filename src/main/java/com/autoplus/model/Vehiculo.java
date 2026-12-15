package com.autoplus.model;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.time.LocalDate;

public class Vehiculo {

    private final StringProperty matricula = new SimpleStringProperty();
    private final ObjectProperty<TipoVehiculo> tipo = new SimpleObjectProperty<>();
    private final ObjectProperty<LocalDate> fechaMatriculacion = new SimpleObjectProperty<>();
    private final StringProperty propietario = new SimpleStringProperty();
    private final StringProperty telefono = new SimpleStringProperty();
    private final ObservableList<Reparacion> reparaciones = FXCollections.observableArrayList();

    public Vehiculo(String matricula, TipoVehiculo tipo, LocalDate fechaMatriculacion,
                    String propietario, String telefono) {
        this.matricula.set(matricula);
        this.tipo.set(tipo);
        this.fechaMatriculacion.set(fechaMatriculacion);
        this.propietario.set(propietario);
        this.telefono.set(telefono == null ? "" : telefono);
    }

    public String getMatricula() {
        return matricula.get();
    }

    public StringProperty matriculaProperty() {
        return matricula;
    }

    public TipoVehiculo getTipo() {
        return tipo.get();
    }

    public ObjectProperty<TipoVehiculo> tipoProperty() {
        return tipo;
    }

    public LocalDate getFechaMatriculacion() {
        return fechaMatriculacion.get();
    }

    public ObjectProperty<LocalDate> fechaMatriculacionProperty() {
        return fechaMatriculacion;
    }

    public String getPropietario() {
        return propietario.get();
    }

    public StringProperty propietarioProperty() {
        return propietario;
    }

    public String getTelefono() {
        return telefono.get();
    }

    public StringProperty telefonoProperty() {
        return telefono;
    }

    public ObservableList<Reparacion> getReparaciones() {
        return reparaciones;
    }

    public int getNumeroReparaciones() {
        return reparaciones.size();
    }

    public double getCosteTotal() {
        return reparaciones.stream().mapToDouble(Reparacion::getImporte).sum();
    }
}
