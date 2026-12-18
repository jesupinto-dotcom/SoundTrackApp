package cl.duoc.soundtrack.modelo;

import java.time.LocalDate;

public class InstrumentoCuerda extends Instrumento {
    public static final String TIPO = "Instrumento de Cuerda";

    private int cantidadCuerdas;
    private String tipoCuerda;
    private boolean incluyeCuerdasExtra;

    public InstrumentoCuerda(String codigo, String marca, String modelo,
                             LocalDate fechaFabricacion, String estado, String rutCliente,
                             int cantidadCuerdas, String tipoCuerda, boolean incluyeCuerdasExtra) {
        super(codigo, marca, modelo, fechaFabricacion, estado, rutCliente);
        if (cantidadCuerdas < 4 || cantidadCuerdas > 12) {
            throw new IllegalArgumentException("La cantidad de cuerdas debe estar entre 4 y 12.");
        }
        if (tipoCuerda == null || (!tipoCuerda.equals("Acero") && !tipoCuerda.equals("Nylon") && !tipoCuerda.equals("Entorchada"))) {
            throw new IllegalArgumentException("Tipo de cuerda inválido. Use: Acero, Nylon o Entorchada.");
        }
        this.cantidadCuerdas = cantidadCuerdas;
        this.tipoCuerda = tipoCuerda;
        this.incluyeCuerdasExtra = incluyeCuerdasExtra;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularRecargoCertificacion() {
        return 3000;
    }

    @Override
    public double calcularCostoMantencion() {
        double costo = 25000;
        if (incluyeCuerdasExtra) {
            costo += 8000;
        }
        if (cantidadCuerdas > 6) {
            costo += 5000;
        }
        return costo + calcularRecargoCertificacion();
    }

    @Override
    public String generarDetalleTecnico() {
        String extra = incluyeCuerdasExtra ? "Sí" : "No";
        return TIPO + ", " + getMarca() + " " + getModelo()
                + ", " + cantidadCuerdas + " cuerdas (" + tipoCuerda + ")"
                + ", Cuerdas extra: " + extra
                + ", Garantía de calibración: 30 días.";
    }

    public int getCantidadCuerdas() { return cantidadCuerdas; }
    public String getTipoCuerda() { return tipoCuerda; }
    public boolean isIncluyeCuerdasExtra() { return incluyeCuerdasExtra; }
}