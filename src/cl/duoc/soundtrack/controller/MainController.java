package cl.duoc.soundtrack.controller;

import cl.duoc.soundtrack.dao.InstrumentoDAO;
import cl.duoc.soundtrack.dao.InstrumentoDAOMySQL;
import cl.duoc.soundtrack.dao.PersistenciaException;
import cl.duoc.soundtrack.modelo.Cliente;
import cl.duoc.soundtrack.modelo.Instrumento;
import cl.duoc.soundtrack.modelo.InstrumentoCuerda;
import cl.duoc.soundtrack.modelo.InstrumentoPercusion;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

public class MainController {

    private final InstrumentoDAO dao = new InstrumentoDAOMySQL();
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private DatePicker dpFechaFabricacion;
    @FXML private ComboBox<String> cbEstado;
    @FXML private ComboBox<Cliente> cbCliente;

    // Cuerda
    @FXML private TextField txtCantidadCuerdas;
    @FXML private ComboBox<String> cbTipoCuerda;
    @FXML private CheckBox chkCuerdasExtra;

    // Percusión
    @FXML private ComboBox<String> cbMaterialCasco;
    @FXML private TextField txtCantidadPiezas;
    @FXML private CheckBox chkEsElectronico;

    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TableView<Instrumento> tabla;
    @FXML private TableColumn<Instrumento, Integer> colId;
    @FXML private TableColumn<Instrumento, String> colTipo;
    @FXML private TableColumn<Instrumento, String> colCodigo;
    @FXML private TableColumn<Instrumento, String> colMarca;
    @FXML private TableColumn<Instrumento, String> colModelo;
    @FXML private TableColumn<Instrumento, String> colEstado;
    @FXML private TableColumn<Instrumento, String> colCliente;
    @FXML private TableColumn<Instrumento, String> colCosto;

    @FXML private Label lblMensaje;

    private Instrumento enEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(InstrumentoCuerda.TIPO, InstrumentoPercusion.TIPO));
        cbTipo.valueProperty().addListener((obs, ant, act) -> actualizarCamposPorTipo());

        cbEstado.setItems(FXCollections.observableArrayList("Recibido", "En revisión", "Listo", "Entregado"));
        cbTipoCuerda.setItems(FXCollections.observableArrayList("Acero", "Nylon", "Entorchada"));
        cbMaterialCasco.setItems(FXCollections.observableArrayList("Madera", "Acrílico", "Metal"));

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colMarca.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMarca()));
        colModelo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getModelo()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRutCliente()));
        colCosto.setCellValueFactory(c -> new SimpleStringProperty(formatearCosto(c.getValue().calcularCostoMantencion())));

        tabla.setPlaceholder(new Label("No hay instrumentos para mostrar."));

        cargarClientes();
        limpiarFormulario();
        cargarTabla();
    }

    @FXML
    private void onRegistrar() {
        Instrumento instrumento;
        try {
            instrumento = crearDesdeFormulario();
            validarReglasNegocio(instrumento);
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (enEdicion == null) {
                dao.insertar(instrumento);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(instrumento) + " registrado correctamente.");
            } else {
                instrumento.setId(enEdicion.getId());
                dao.actualizar(instrumento);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(instrumento) + " actualizado correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Instrumento seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona un instrumento de la tabla para editar.");
            return;
        }
        enEdicion = seleccionada;
        cbTipo.setValue(seleccionada.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(seleccionada.getCodigo());
        txtCodigo.setDisable(true); // Regla C5: el código no se modifica
        txtMarca.setText(seleccionada.getMarca());
        txtModelo.setText(seleccionada.getModelo());
        dpFechaFabricacion.setValue(seleccionada.getFechaFabricacion());
        cbEstado.setValue(seleccionada.getEstado());

        for (Cliente c : cbCliente.getItems()) {
            if (c.getRut().equals(seleccionada.getRutCliente())) {
                cbCliente.setValue(c);
                break;
            }
        }

        if (seleccionada instanceof InstrumentoCuerda ic) {
            txtCantidadCuerdas.setText(String.valueOf(ic.getCantidadCuerdas()));
            cbTipoCuerda.setValue(ic.getTipoCuerda());
            chkCuerdasExtra.setSelected(ic.isIncluyeCuerdasExtra());
        } else if (seleccionada instanceof InstrumentoPercusion ip) {
            cbMaterialCasco.setValue(ip.getMaterialCasco());
            txtCantidadPiezas.setText(String.valueOf(ip.getCantidadPiezas()));
            chkEsElectronico.setSelected(ip.isEsElectronico());
        }

        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        mostrarInfo("Editando " + describir(seleccionada) + ". El código no se puede modificar.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        Instrumento seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona un instrumento de la tabla para eliminar.");
            return;
        }
        try {
            dao.eliminar(seleccionada.getId());
            if (enEdicion != null && enEdicion.getId() == seleccionada.getId()) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito(describir(seleccionada) + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void cargarTabla() {
        try {
            tabla.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));
        } catch (PersistenciaException e) {
            tabla.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private void cargarClientes() {
        try {
            cbCliente.setItems(FXCollections.observableArrayList(dao.obtenerClientes()));
        } catch (PersistenciaException e) {
            mostrarError("Error al cargar clientes: " + e.getMessage());
        }
    }

    private Instrumento crearDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de instrumento.");
        }
        String codigo = txtCodigo.getText().trim();
        String marca = txtMarca.getText();
        String modelo = txtModelo.getText();
        LocalDate fecha = dpFechaFabricacion.getValue();
        String estado = cbEstado.getValue() == null ? "Recibido" : cbEstado.getValue();
        Cliente cliente = cbCliente.getValue();
        if (cliente == null) {
            throw new IllegalArgumentException("Selecciona un cliente.");
        }

        if (InstrumentoCuerda.TIPO.equals(tipo)) {
            int cuerdas = leerEntero(txtCantidadCuerdas.getText(), "Cantidad de cuerdas: debe ser un número entero.");
            String tipoCuerda = cbTipoCuerda.getValue();
            boolean extra = chkCuerdasExtra.isSelected();
            return new InstrumentoCuerda(codigo, marca, modelo, fecha, estado, cliente.getRut(), cuerdas, tipoCuerda, extra);
        }
        String material = cbMaterialCasco.getValue();
        int piezas = leerEntero(txtCantidadPiezas.getText(), "Cantidad de piezas: debe ser un número entero.");
        boolean electronico = chkEsElectronico.isSelected();
        return new InstrumentoPercusion(codigo, marca, modelo, fecha, estado, cliente.getRut(), material, piezas, electronico);
    }

    private void validarReglasNegocio(Instrumento nuevo) {
        List<Instrumento> actuales = tabla.getItems();
        if (enEdicion == null) {
            // R2: máximo 3 instrumentos por cliente
            long delCliente = actuales.stream()
                    .filter(i -> i.getRutCliente().equals(nuevo.getRutCliente()))
                    .count();
            if (delCliente >= 3) {
                throw new IllegalArgumentException("El cliente ya tiene el máximo de 3 instrumentos (R2).");
            }
            // R3: capacidad máxima de no entregados (10 cuerda, 6 percusión)
            if (nuevo instanceof InstrumentoCuerda) {
                long cuerdasActivas = actuales.stream()
                        .filter(i -> i instanceof InstrumentoCuerda && !"Entregado".equals(i.getEstado()))
                        .count();
                if (cuerdasActivas >= 10) {
                    throw new IllegalArgumentException("Capacidad máxima alcanzada: 10 instrumentos de cuerda no entregados (R3).");
                }
            } else if (nuevo instanceof InstrumentoPercusion) {
                long percusionActiva = actuales.stream()
                        .filter(i -> i instanceof InstrumentoPercusion && !"Entregado".equals(i.getEstado()))
                        .count();
                if (percusionActiva >= 6) {
                    throw new IllegalArgumentException("Capacidad máxima alcanzada: 6 instrumentos de percusión no entregados (R3).");
                }
            }
        }
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esCuerda = InstrumentoCuerda.TIPO.equals(cbTipo.getValue());
        boolean esPercusion = InstrumentoPercusion.TIPO.equals(cbTipo.getValue());
        txtCantidadCuerdas.setDisable(!esCuerda);
        cbTipoCuerda.setDisable(!esCuerda);
        chkCuerdasExtra.setDisable(!esCuerda);
        cbMaterialCasco.setDisable(!esPercusion);
        txtCantidadPiezas.setDisable(!esPercusion);
        chkEsElectronico.setDisable(!esPercusion);
    }

    private void limpiarFormulario() {
        enEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtCodigo.setDisable(false);
        txtCodigo.clear();
        txtMarca.clear();
        txtModelo.clear();
        dpFechaFabricacion.setValue(null);
        cbEstado.setValue("Recibido");
        cbCliente.setValue(null);
        txtCantidadCuerdas.clear();
        cbTipoCuerda.setValue(null);
        chkCuerdasExtra.setSelected(false);
        cbMaterialCasco.setValue(null);
        txtCantidadPiezas.clear();
        chkEsElectronico.setSelected(false);
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private String describir(Instrumento r) {
        return r.getCodigo() + " (" + r.getTipo() + ")";
    }

    private String formatearCosto(double costo) {
        return String.format(LOCALE_CL, "$%,.0f", costo);
    }

    private void mostrarExito(String m) {
        mostrarMensaje(m, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String m) {
        mostrarMensaje(m, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String m) {
        mostrarMensaje(m, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}