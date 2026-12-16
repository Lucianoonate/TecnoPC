package org.example.tecnopc.model;

public class Cliente {
    private int idCliente;
    private String nombre;
    private String correo;
    private String telefono;

    public Cliente(int idCliente, String nombre, String correo, String telefono) {
        this.idCliente = idCliente;
        setNombre(nombre);
        setCorreo(correo);
        setTelefono(telefono);
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del cliente no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || !correo.trim().matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            throw new IllegalArgumentException("El correo del cliente debe tener un formato válido (ej. nombre@correo.cl).");
        }
        this.correo = correo.trim().toLowerCase();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("^\\d{9}$")) {
            throw new IllegalArgumentException("El teléfono del cliente debe tener exactamente 9 dígitos (ej. 912345678).");
        }
        this.telefono = telefono.trim();
    }

    @Override
    public String toString() {
        return nombre + " (" + correo + ")";
    }
}
