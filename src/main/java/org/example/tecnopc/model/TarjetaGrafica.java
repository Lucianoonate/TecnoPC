package org.example.tecnopc.model;

import java.util.List;

public class TarjetaGrafica extends ComponentePC implements Garantizable {
    public static final String TIPO = "TARJETA_GRAFICA";
    public static final List<String> TIPOS_MEMORIA = List.of("GDDR5", "GDDR6", "GDDR6X", "GDDR7");

    private int memoriaVram;
    private String tipoMemoria;

    public TarjetaGrafica(String id, String marca, String modelo, double precioBase, Cliente cliente,
                          int memoriaVram, String tipoMemoria) {
        super(id, marca, modelo, precioBase, cliente);
        setMemoriaVram(memoriaVram);
        setTipoMemoria(tipoMemoria);
    }

    public TarjetaGrafica(String id, String marca, String modelo, double precioBase, EstadoComponente estado,
                          Cliente cliente, int memoriaVram, String tipoMemoria) {
        super(id, marca, modelo, precioBase, estado, cliente);
        setMemoriaVram(memoriaVram);
        setTipoMemoria(tipoMemoria);
    }

    @Override
    protected void validarFormatoId(String id) {
        if (id == null || !id.trim().toUpperCase().matches("^GPU-\\d{3}$")) {
            throw new IllegalArgumentException("Para una Tarjeta Gráfica, el ID debe tener el formato GPU-001.");
        }
    }

    @Override
    public double calcularPrecioFinal() {
        double porcentajeRecargo = (memoriaVram >= 12) ? 0.15 : 0.08;
        return getPrecioBase() + (getPrecioBase() * porcentajeRecargo);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int obtenerMesesGarantia() {
        return (memoriaVram >= 12) ? 36 : 24;
    }

    @Override
    public String obtenerDetalleGarantia() {
        return "Garantía: " + obtenerMesesGarantia() + " meses (" + memoriaVram + " GB " + tipoMemoria + ")";
    }

    public int getMemoriaVram() {
        return memoriaVram;
    }

    public void setMemoriaVram(int memoriaVram) {
        if (memoriaVram <= 0 || memoriaVram > 128) {
            throw new IllegalArgumentException("La memoria VRAM debe estar entre 1 y 128 GB.");
        }
        this.memoriaVram = memoriaVram;
    }

    public String getTipoMemoria() {
        return tipoMemoria;
    }

    public void setTipoMemoria(String tipoMemoria) {
        if (tipoMemoria == null || !TIPOS_MEMORIA.contains(tipoMemoria.trim().toUpperCase())) {
            throw new IllegalArgumentException("Seleccione un tipo de memoria: " + String.join(", ", TIPOS_MEMORIA) + ".");
        }
        this.tipoMemoria = tipoMemoria.trim().toUpperCase();
    }
}
