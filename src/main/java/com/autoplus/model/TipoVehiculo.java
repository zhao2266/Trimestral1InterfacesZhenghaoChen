package com.autoplus.model;

public enum TipoVehiculo {
    TURISMO("Turismo", "Turismos"),
    FURGONETA("Furgoneta", "Furgonetas"),
    MOTO("Moto", "Motos");

    private final String etiqueta;
    private final String plural;

    TipoVehiculo(String etiqueta, String plural) {
        this.etiqueta = etiqueta;
        this.plural = plural;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public String getPlural() {
        return plural;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
