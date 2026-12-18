package cl.duoc.soundtrack.modelo;

import java.time.LocalDate;

public abstract class Instrumento implements Certificable {
    private int id;
    private final String codigo; // No se puede modificar después de registrarlo
    private String marca;
    private String modelo;
    private LocalDate fechaFabricacion;
    private String estado;
    private String rutCliente;

    public Instrumento(String codigo, String marca, String modelo,
                       LocalDate fechaFabricacion, String estado, String rutCliente) {
        if (codigo == null || !codigo.matches("^[A-Z]{3}\\d{4}$")) {
            throw new IllegalArgumentException("El código debe tener 3 letras mayúsculas y 4 dígitos (ej: GTR1045).");
        }
        if (marca == null || marca.isBlank()) {
            throw new IllegalArgumentException("La marca es obligatoria.");
        }
        if (modelo == null || modelo.isBlank()) {
            throw new IllegalArgumentException("El modelo es obligatorio.");
        }
        if (fechaFabricacion == null || fechaFabricacion.getYear() < 1980 || fechaFabricacion.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de fabricación debe estar entre 1980 y la fecha actual.");
        }
        if (rutCliente == null || rutCliente.isBlank()) {
            throw new IllegalArgumentException("Debe asociar un cliente.");
        }
        this.codigo = codigo;
        this.marca = marca.trim();
        this.modelo = modelo.trim();
        this.fechaFabricacion = fechaFabricacion;
        this.estado = (estado == null || estado.isBlank()) ? "Recibido" : estado;
        this.rutCliente = rutCliente.trim();
    }

    public abstract String getTipo();
    public abstract double calcularCostoMantencion();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public String getMarca() { return marca; }
    public String getModelo() { return modelo; }
    public LocalDate getFechaFabricacion() { return fechaFabricacion; }
    public String getEstado() { return estado; }
    public String getRutCliente() { return rutCliente; }

    public void setEstado(String nuevoEstado) {
        this.estado = nuevoEstado;
    }
}