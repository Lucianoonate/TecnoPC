package org.example.tecnopc.model;

public enum EstadoComponente {
    INGRESADO,
    EN_REVISION,
    DISPONIBLE,
    VENDIDO;

    public static EstadoComponente estadoInicial() {
        return INGRESADO;
    }

    public EstadoComponente siguiente() {
        return esFinal() ? this : values()[ordinal() + 1];
    }

    public boolean esFinal() {
        return this == VENDIDO;
    }
}
