package org.example.tecnopc.model;

public abstract class ComponentePC {
    private final String id;
    private String marca;
    private String modelo;
    private double precioBase;
    private EstadoComponente estado;
    private Cliente cliente;
    private byte[] imagen;

    public ComponentePC(String id, String marca, String modelo, double precioBase, Cliente cliente) {
        this(id, marca, modelo, precioBase, EstadoComponente.estadoInicial(), cliente);
    }

    public ComponentePC(String id, String marca, String modelo, double precioBase, EstadoComponente estado, Cliente cliente) {
        validarFormatoId(id);
        setMarca(marca);
        setModelo(modelo);
        setPrecioBase(precioBase);
        setEstado(estado != null ? estado : EstadoComponente.estadoInicial());
        setCliente(cliente);

        this.id = id.trim().toUpperCase();
    }

    protected void validarFormatoId(String id) {
        if (id == null || !id.trim().toUpperCase().matches("^(CPU|GPU)-\\d{3}$")) {
            throw new IllegalArgumentException("El ID debe tener el formato estricto CPU-001 o GPU-001.");
        }
    }

    public abstract double calcularPrecioFinal();

    public double calcularPrecioFinal(double porcentajeDescuento) {
        if (porcentajeDescuento < 0 || porcentajeDescuento > 100) {
            throw new IllegalArgumentException("El descuento debe estar entre 0% y 100%.");
        }
        double precio = calcularPrecioFinal();
        return precio - (precio * (porcentajeDescuento / 100.0));
    }

    public abstract String getTipo();

    public String getId() {
        return id;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.isBlank()) {
            throw new IllegalArgumentException("La marca no puede estar vacía.");
        }
        this.marca = marca.trim();
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.isBlank()) {
            throw new IllegalArgumentException("El modelo no puede estar vacío.");
        }
        this.modelo = modelo.trim();
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) {
        if (precioBase <= 0 || precioBase > 20000000) {
            throw new IllegalArgumentException("El precio base debe ser mayor a $0 y menor o igual a $20.000.000.");
        }
        this.precioBase = precioBase;
    }

    public EstadoComponente getEstado() {
        return estado;
    }

    public void setEstado(EstadoComponente estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado no puede ser nulo.");
        }
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Debe seleccionar un cliente asociado.");
        }
        this.cliente = cliente;
    }

    public byte[] getImagen() {
        return imagen;
    }

    public void setImagen(byte[] imagen) {
        this.imagen = imagen;
    }
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof ComponentePC otro)) return false;
        return id.equals(otro.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
