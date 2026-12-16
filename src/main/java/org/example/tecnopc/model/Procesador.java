package org.example.tecnopc.model;

public class Procesador extends ComponentePC implements Garantizable {
    public static final String TIPO = "PROCESADOR";

    private int nucleos;
    private double frecuenciaGhz;

    public Procesador(String id, String marca, String modelo, double precioBase, Cliente cliente,
                      int nucleos, double frecuenciaGhz) {
        super(id, marca, modelo, precioBase, cliente);
        setNucleos(nucleos);
        setFrecuenciaGhz(frecuenciaGhz);
    }

    public Procesador(String id, String marca, String modelo, double precioBase, EstadoComponente estado,
                      Cliente cliente, int nucleos, double frecuenciaGhz) {
        super(id, marca, modelo, precioBase, estado, cliente);
        setNucleos(nucleos);
        setFrecuenciaGhz(frecuenciaGhz);
    }

    @Override
    protected void validarFormatoId(String id) {
        if (id == null || !id.trim().toUpperCase().matches("^CPU-\\d{3}$")) {
            throw new IllegalArgumentException("Para un Procesador, el ID debe tener el formato CPU-001.");
        }
    }

    @Override
    public double calcularPrecioFinal() {
        double porcentajeRecargo = (nucleos >= 8) ? 0.10 : 0.05;
        return getPrecioBase() + (getPrecioBase() * porcentajeRecargo);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int obtenerMesesGarantia() {
        return 24;
    }

    @Override
    public String obtenerDetalleGarantia() {
        return "Garantía: " + obtenerMesesGarantia() + " meses (" + nucleos + " núcleos / " + frecuenciaGhz + " GHz)";
    }

    public int getNucleos() {
        return nucleos;
    }

    public void setNucleos(int nucleos) {
        if (nucleos <= 0 || nucleos > 128) {
            throw new IllegalArgumentException("Los núcleos deben estar entre 1 y 128.");
        }
        this.nucleos = nucleos;
    }

    public double getFrecuenciaGhz() {
        return frecuenciaGhz;
    }

    public void setFrecuenciaGhz(double frecuenciaGhz) {
        if (frecuenciaGhz <= 0 || frecuenciaGhz > 10.0) {
            throw new IllegalArgumentException("La frecuencia en GHz debe ser mayor a 0 y hasta 10.0 GHz.");
        }
        this.frecuenciaGhz = frecuenciaGhz;
    }
}
