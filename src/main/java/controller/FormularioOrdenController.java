package controller;

import dao.PersistenciaException;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.*;
import repository.OrdenEnvioRepository;

import java.util.Objects;

public class FormularioOrdenController {

    private static final String RUTA_CSS = "/css/estilos.css";
    private static final String TIPO_DOCUMENTOS = "EnvioDocumentos";
    private static final String TIPO_PAQUETE = "EnvioPaquete";

    @FXML
    private Label lblTituloFormulario;
    @FXML
    private ToggleGroup grupoRemitente;
    @FXML
    private RadioButton rbRemitenteExistente;
    @FXML
    private RadioButton rbRemitenteNuevo;
    @FXML
    private ComboBox<Remitente> cmbRemitente;
    @FXML
    private GridPane panelNuevoRemitente;
    @FXML
    private TextField txtRemCodigo;
    @FXML
    private TextField txtRemNombre;
    @FXML
    private TextField txtRemCorreo;
    @FXML
    private TextField txtCodigo;
    @FXML
    private TextField txtDescripcion;
    @FXML
    private TextField txtCantidad;
    @FXML
    private ComboBox<String> cmbEstado;
    @FXML
    private ComboBox<String> cmbTipo;
    @FXML
    private VBox boxDocumentos;
    @FXML
    private TextField txtKilometros;
    @FXML
    private ComboBox<String> cmbPrioridad;
    @FXML
    private VBox boxPaquete;
    @FXML
    private ComboBox<String> cmbTamano;
    @FXML
    private ComboBox<String> cmbProteccion;

    private OrdenEnvioRepository repository;
    private boolean modoEdicion = false;
    private String codigoRemitenteOriginal;
    private boolean guardadoExitoso = false;

    @FXML
    public void initialize() {
        cmbEstado.setItems(FXCollections.observableArrayList(
                OrdenEnvio.ESTADO_PENDIENTE,
                OrdenEnvio.ESTADO_EN_PROCESO,
                OrdenEnvio.ESTADO_FINALIZADA
        ));
        cmbEstado.setValue(OrdenEnvio.ESTADO_PENDIENTE);
        cmbEstado.setDisable(true);

        cmbTipo.setItems(FXCollections.observableArrayList(TIPO_DOCUMENTOS, TIPO_PAQUETE));
        cmbPrioridad.setItems(FXCollections.observableArrayList(
                EnvioDocumentos.PRIORIDAD_NORMAL,
                EnvioDocumentos.PRIORIDAD_URGENTE
        ));
        cmbPrioridad.setValue(EnvioDocumentos.PRIORIDAD_NORMAL);

        cmbTamano.setItems(FXCollections.observableArrayList(
                EnvioPaquete.TAMANO_PEQUENO,
                EnvioPaquete.TAMANO_MEDIANO
        ));
        cmbTamano.setValue(EnvioPaquete.TAMANO_PEQUENO);

        cmbProteccion.setItems(FXCollections.observableArrayList(
                EnvioPaquete.PROTECCION_SIMPLE,
                EnvioPaquete.PROTECCION_REFORZADA
        ));
        cmbProteccion.setValue(EnvioPaquete.PROTECCION_SIMPLE);

        // RF6: Habilitar únicamente los campos propios del tipo seleccionado
        cmbTipo.valueProperty().addListener((obs, oldVal, newVal) -> actualizarCamposPorTipo(newVal));
        cmbTipo.setValue(TIPO_DOCUMENTOS);

        // Alternar entre remitente existente y nuevo remitente
        grupoRemitente.selectedToggleProperty().addListener((obs, oldT, newT) -> actualizarModoRemitente());
        actualizarModoRemitente();
    }

    public void inicializarDatos(OrdenEnvioRepository repository, OrdenEnvio ordenAEditar) {
        this.repository = repository;
        cargarRemitentes();

        if (ordenAEditar != null) {
            this.modoEdicion = true;
            this.codigoRemitenteOriginal = ordenAEditar.getRemitente().getCodigo();
            lblTituloFormulario.setText("Editar Solicitud " + ordenAEditar.getCodigo());

            // RF4: Código bloqueado al editar
            txtCodigo.setText(ordenAEditar.getCodigo());
            txtCodigo.setDisable(true);

            rbRemitenteExistente.setSelected(true);
            rbRemitenteNuevo.setDisable(true);
            cmbRemitente.setValue(ordenAEditar.getRemitente());

            txtDescripcion.setText(ordenAEditar.getDescripcion());
            txtCantidad.setText(String.valueOf(ordenAEditar.getCantidadEnvios()));
            cmbEstado.setDisable(false);
            cmbEstado.setValue(ordenAEditar.getEstado());

            if (ordenAEditar instanceof EnvioDocumentos doc) {
                cmbTipo.setValue(TIPO_DOCUMENTOS);
                txtKilometros.setText(String.valueOf(doc.getKilometros()));
                cmbPrioridad.setValue(doc.getPrioridad());
            } else if (ordenAEditar instanceof EnvioPaquete paq) {
                cmbTipo.setValue(TIPO_PAQUETE);
                cmbTamano.setValue(paq.getTamano());
                cmbProteccion.setValue(paq.getProteccion());
            }
        } else {
            this.modoEdicion = false;
            cmbEstado.setValue(OrdenEnvio.ESTADO_PENDIENTE);
            cmbEstado.setDisable(true);
        }
    }

    private void cargarRemitentes() {
        try {
            cmbRemitente.setItems(FXCollections.observableArrayList(repository.obtenerTodosLosRemitentes()));
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos",
                    "No se pudieron cargar los remitentes existentes: " + e.getMessage());
        }
    }

    private void actualizarModoRemitente() {
        boolean usarExistente = rbRemitenteExistente.isSelected();
        cmbRemitente.setDisable(!usarExistente);
        panelNuevoRemitente.setDisable(usarExistente);
    }

    private void actualizarCamposPorTipo(String tipo) {
        boolean esDocumentos = TIPO_DOCUMENTOS.equals(tipo);
        boxDocumentos.setDisable(!esDocumentos);
        boxPaquete.setDisable(esDocumentos);
    }

    @FXML
    private void handleGuardar() {
        try {
            boolean esNuevoRemitente = rbRemitenteNuevo.isSelected();
            Remitente remitenteSeleccionado;

            if (esNuevoRemitente) {
                remitenteSeleccionado = new Remitente(
                        txtRemCodigo.getText(),
                        txtRemNombre.getText(),
                        txtRemCorreo.getText()
                );
            } else {
                remitenteSeleccionado = cmbRemitente.getValue();
                if (remitenteSeleccionado == null) {
                    throw new ValidacionException("Debe seleccionar un remitente existente o registrar uno nuevo.");
                }
            }

            int cantidadEnvios = parsearEntero(txtCantidad.getText(), "La cantidad de envíos debe ser un número entero.");
            String codigoOrden = txtCodigo.getText();
            String descripcion = txtDescripcion.getText();
            String estado = modoEdicion ? cmbEstado.getValue() : OrdenEnvio.ESTADO_PENDIENTE;
            String tipo = cmbTipo.getValue();

            OrdenEnvio ordenConstruida;
            if (TIPO_DOCUMENTOS.equals(tipo)) {
                int kilometros = parsearEntero(txtKilometros.getText(), "Los kilómetros deben ser un número entero.");
                String prioridad = cmbPrioridad.getValue();
                ordenConstruida = new EnvioDocumentos(
                        codigoOrden, descripcion, cantidadEnvios, estado, remitenteSeleccionado, kilometros, prioridad
                );
            } else {
                String tamano = cmbTamano.getValue();
                String proteccion = cmbProteccion.getValue();
                ordenConstruida = new EnvioPaquete(
                        codigoOrden, descripcion, cantidadEnvios, estado, remitenteSeleccionado, tamano, proteccion
                );
            }

            if (modoEdicion) {
                repository.actualizarOrden(ordenConstruida, codigoRemitenteOriginal);
            } else if (esNuevoRemitente) {
                repository.registrarOrdenConNuevoRemitente(ordenConstruida, remitenteSeleccionado);
            } else {
                repository.registrarOrden(ordenConstruida);
            }

            this.guardadoExitoso = true;
            cerrarVentana();

        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación de Datos", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Persistencia MySQL", e.getMessage());
        }
    }

    @FXML
    private void handleCancelar() {
        this.guardadoExitoso = false;
        cerrarVentana();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    private int parsearEntero(String texto, String mensajeError) throws ValidacionException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new ValidacionException(mensajeError);
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException(mensajeError);
        }
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(titulo);
        alert.setContentText(mensaje);
        alert.getDialogPane().getStylesheets().add(
                Objects.requireNonNull(getClass().getResource(RUTA_CSS)).toExternalForm()
        );
        alert.showAndWait();
    }
}