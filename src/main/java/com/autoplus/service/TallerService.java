package com.autoplus.service;

import com.autoplus.model.Reparacion;
import com.autoplus.model.TipoVehiculo;
import com.autoplus.model.Vehiculo;
import com.autoplus.util.Formato;
import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.beans.property.ReadOnlyDoubleWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.time.LocalDate;
import java.util.regex.Pattern;

/**
 * Lógica de negocio del taller: guarda los datos en memoria (singleton),
 * valida los formularios y calcula los totales. Lo comparten las tres ventanas.
 */
public class TallerService {

    private static final Pattern PATRON_MATRICULA = Pattern.compile("[A-Z0-9]{4,10}");
    private static final int MAX_NOMBRE = 60;
    private static final int MAX_MOTIVO = 80;

    private static final TallerService INSTANCIA = new TallerService();

    private final ObservableList<Vehiculo> vehiculos = FXCollections.observableArrayList();
    private final ReadOnlyDoubleWrapper totalFacturado = new ReadOnlyDoubleWrapper(0);

    private TallerService() {
        cargarDatosEjemplo();
        recalcularTotal();
    }

    public static TallerService getInstance() {
        return INSTANCIA;
    }

    // ---------------------------------------------------------------- consulta

    public ObservableList<Vehiculo> getVehiculos() {
        return vehiculos;
    }

    public ReadOnlyDoubleProperty totalFacturadoProperty() {
        return totalFacturado.getReadOnlyProperty();
    }

    public double getTotalFacturado() {
        return totalFacturado.get();
    }

    public long contar(TipoVehiculo tipo) {
        return vehiculos.stream().filter(v -> v.getTipo() == tipo).count();
    }

    public boolean existeMatricula(String matricula) {
        String normalizada = Formato.normalizarMatricula(matricula);
        return vehiculos.stream().anyMatch(v -> v.getMatricula().equals(normalizada));
    }

    // ------------------------------------------------------------ operaciones

    // H5 Alta de vehículo
    public void agregarVehiculo(Vehiculo vehiculo) {
        if (existeMatricula(vehiculo.getMatricula())) {
            throw new IllegalArgumentException("Ya existe un vehículo con esa matrícula");
        }
        vehiculos.add(vehiculo);
        recalcularTotal();
    }

    // H3 Baja de vehículo
    public void eliminarVehiculo(Vehiculo vehiculo) {
        vehiculos.remove(vehiculo);
        recalcularTotal();
    }

    // H7 Registrar reparación
    public void registrarReparacion(Vehiculo vehiculo, Reparacion reparacion) {
        vehiculo.getReparaciones().add(reparacion);
        recalcularTotal();
    }

    // H4 Resumen: total facturado por el taller
    private void recalcularTotal() {
        totalFacturado.set(vehiculos.stream().mapToDouble(Vehiculo::getCosteTotal).sum());
    }

    // --------------------------------------------------------------- validación
    // Cada método devuelve el mensaje de error, o null si el dato es válido.

    public String validarMatricula(String texto) {
        String matricula = Formato.normalizarMatricula(texto);
        if (matricula.isEmpty()) {
            return "La matrícula es obligatoria.";
        }
        if (!PATRON_MATRICULA.matcher(matricula).matches()) {
            return "Usa entre 4 y 10 letras o números.";
        }
        if (existeMatricula(matricula)) {
            return "Ya existe un vehículo con esa matrícula.";
        }
        return null;
    }

    public String validarTipo(TipoVehiculo tipo) {
        return tipo == null ? "Elige un tipo de vehículo." : null;
    }

    public String validarFechaMatriculacion(LocalDate fecha) {
        if (fecha != null && fecha.isAfter(LocalDate.now())) {
            return "La fecha no puede ser futura.";
        }
        return null;
    }

    public String validarPropietario(String texto) {
        if (texto == null || texto.isBlank()) {
            return "El propietario es obligatorio.";
        }
        if (texto.trim().length() > MAX_NOMBRE) {
            return "Máximo " + MAX_NOMBRE + " caracteres.";
        }
        return null;
    }

    public String validarTelefono(String texto) {
        if (texto == null || texto.isEmpty()) {
            return null;
        }
        return texto.matches("\\d+") ? null : "Solo se admiten números.";
    }

    public String validarFechaReparacion(LocalDate fecha) {
        if (fecha == null) {
            return "Elige una fecha.";
        }
        if (fecha.isAfter(LocalDate.now())) {
            return "La fecha no puede ser futura.";
        }
        return null;
    }

    public String validarMotivo(String texto) {
        if (texto == null || texto.isBlank()) {
            return "El motivo es obligatorio.";
        }
        if (texto.trim().length() > MAX_MOTIVO) {
            return "Máximo " + MAX_MOTIVO + " caracteres.";
        }
        return null;
    }

    public String validarImporte(String texto) {
        Double importe = Formato.parsearImporte(texto);
        if (importe == null || importe <= 0) {
            return "Escribe un importe positivo, por ejemplo 85,50.";
        }
        return null;
    }

    // ------------------------------------------------------------ datos de ejemplo

    private void cargarDatosEjemplo() {
        Vehiculo v1 = new Vehiculo("1234ABC", TipoVehiculo.TURISMO, LocalDate.of(2018, 6, 20),
                "Javier Ortega", "600555666");
        v1.getReparaciones().add(new Reparacion(LocalDate.of(2025, 2, 14), "Cambio de frenos", 180.50));
        v1.getReparaciones().add(new Reparacion(LocalDate.of(2025, 3, 2), "Revisión pre-ITV", 65.00));

        Vehiculo v2 = new Vehiculo("5821KLM", TipoVehiculo.TURISMO, LocalDate.of(2021, 9, 3),
                "Marta Salinas", "611222333");
        v2.getReparaciones().add(new Reparacion(LocalDate.of(2025, 1, 10), "Cambio de aceite", 85.00));

        Vehiculo v3 = new Vehiculo("2255LNP", TipoVehiculo.TURISMO, LocalDate.of(2012, 2, 1),
                "Carmen Gil", "666111222");
        v3.getReparaciones().add(new Reparacion(LocalDate.of(2025, 4, 2), "Sustitución de embrague", 540.00));

        Vehiculo v4 = new Vehiculo("7743HJP", TipoVehiculo.FURGONETA, LocalDate.of(2016, 3, 15),
                "Transportes Levante S.L.", "968123456");
        v4.getReparaciones().add(new Reparacion(LocalDate.of(2025, 2, 20), "Cambio de neumáticos", 420.00));
        v4.getReparaciones().add(new Reparacion(LocalDate.of(2025, 4, 8), "Revisión de frenos", 150.00));
        v4.getReparaciones().add(new Reparacion(LocalDate.of(2025, 5, 19), "Cambio de batería", 120.00));

        Vehiculo v5 = new Vehiculo("3390BCD", TipoVehiculo.FURGONETA, LocalDate.of(2020, 11, 30),
                "Reformas Pérez", "");

        Vehiculo v6 = new Vehiculo("4412MTR", TipoVehiculo.MOTO, LocalDate.of(2022, 5, 12),
                "Lucía Navarro", "655987654");
        v6.getReparaciones().add(new Reparacion(LocalDate.of(2025, 3, 25), "Cambio de cadena", 95.50));

        Vehiculo v7 = new Vehiculo("9086FGH", TipoVehiculo.MOTO, null, "David Martínez", "");

        vehiculos.addAll(v1, v2, v3, v4, v5, v6, v7);
    }
}
