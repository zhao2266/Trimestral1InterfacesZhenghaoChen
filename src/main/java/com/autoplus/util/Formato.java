package com.autoplus.util;

import javafx.util.StringConverter;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/** Funciones de formato y conversión compartidas por toda la aplicación. */
public final class Formato {

    private static final Locale ES = Locale.forLanguageTag("es-ES");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Formato() {
    }

    public static String fecha(LocalDate fecha) {
        return fecha == null ? "" : FECHA.format(fecha);
    }

    public static String euros(double importe) {
        return NumberFormat.getCurrencyInstance(ES).format(importe);
    }

    /** Quita espacios y guiones y pasa a mayúsculas: «1234 abc» → «1234ABC». */
    public static String normalizarMatricula(String texto) {
        return texto == null ? "" : texto.replaceAll("[\\s-]", "").toUpperCase(ES);
    }

    /**
     * Convierte «85,50» o «85.5» en número. Devuelve null si no es un número
     * válido (solo cifras y como máximo dos decimales; no admite signo).
     */
    public static Double parsearImporte(String texto) {
        if (texto == null) {
            return null;
        }
        String limpio = texto.trim().replace(',', '.');
        if (!limpio.matches("\\d+(\\.\\d{1,2})?")) {
            return null;
        }
        return Double.parseDouble(limpio);
    }

    public static StringConverter<LocalDate> conversorFecha() {
        return new StringConverter<>() {
            @Override
            public String toString(LocalDate fecha) {
                return fecha(fecha);
            }

            @Override
            public LocalDate fromString(String texto) {
                if (texto == null || texto.isBlank()) {
                    return null;
                }
                try {
                    return LocalDate.parse(texto.trim(), FECHA);
                } catch (DateTimeParseException e) {
                    return null;
                }
            }
        };
    }
}
