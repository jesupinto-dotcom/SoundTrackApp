package cl.duoc.soundtrack.modelo;

import java.time.LocalDate;

public class InstrumentoPercusion extends Instrumento {
    public static final String TIPO = "Instrumento de Percusión";

    private String materialCasco;
    private int cantidadPiezas;
    private boolean esElectronico;

    public InstrumentoPercusion(String codigo, String marca, String modelo,
                                LocalDate fechaFabricacion, String estado, String rutCliente,
                                String materialCasco, int cantidadPiezas, boolean esElectronico) {
        super(codigo, marca, modelo, fechaFabricacion, estado, rutCliente);
        if (materialCasco == null || (!materialCasco.equals("Madera") && !materialCasco.equals("Acrílico") && !materialCasco.equals("Metal"))) {
            throw new IllegalArgumentException("Material de casco inválido. Use: Madera, Acrílico o Metal.");
        }
        if (cantidadPiezas < 1 || cantidadPiezas > 12) {
            throw new IllegalArgumentException("La cantidad de piezas debe estar entre 1 y 12.");
        }
        this.materialCasco = materialCasco;
        this.cantidadPiezas = cantidadPiezas;
        this.esElectronico = esElectronico;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularRecargoCertificacion() {
        return 5000;
    }

    @Override
    public double calcularCostoMantencion() {
        double costo = 35000;
        if (esElectronico) {
            costo += 15000;
        }
        if (cantidadPiezas > 5) {
            costo += (cantidadPiezas - 5) * 3000;
        }
        return costo + calcularRecargoCertificacion();
    }

    @Override
    public String generarDetalleTecnico() {
        String electronico = esElectronico ? "Sí" : "No";
        return TIPO + ", " + getMarca() + " " + getModelo()
                + ", Casco: " + materialCasco
                + ", Piezas: " + cantidadPiezas
                + ", Electrónico: " + electronico
                + ", Garantía de afinación: 30 días.";
    }

    public String getMaterialCasco() { return materialCasco; }
    public int getCantidadPiezas() { return cantidadPiezas; }
    public boolean isEsElectronico() { return esElectronico; }
}