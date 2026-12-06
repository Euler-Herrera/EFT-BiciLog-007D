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

import java.util.List;

public class FormularioOrdenController {

    @FXML private Label lblTituloFormulario;
    @FXML private Label lblSubtituloFormulario;
    @FXML private Label lblTituloDetalle;

    @FXML private TextField txtCodigo;
    @FXML private ToggleGroup tgTipoEnvio;
    @FXML private RadioButton rbDocumentos;
    @FXML private RadioButton rbPaquete;
    @FXML private TextField txtDescripcion;
    @FXML private Spinner<Integer> spnCantidad;
    @FXML private ComboBox<String> cmbEstado;

    @FXML private ToggleGroup tgModoRemitente;
    @FXML private RadioButton rbRemitenteExistente;
    @FXML private RadioButton rbNuevoRemitente;
    @FXML private VBox boxRemitenteExistente;
    @FXML private ComboBox<Remitente> cmbRemitente;
    @FXML private GridPane gridNuevoRemitente;
    @FXML private TextField txtCodigoRemitente;
    @FXML private TextField txtNombreRemitente;
    @FXML private TextField txtCorreoRemitente;

    @FXML private GridPane gridDocumentos;
    @FXML private Spinner<Integer> spnKilometros;
    @FXML private ComboBox<String> cmbPrioridad;

    @FXML private GridPane gridPaquete;
    @FXML private ComboBox<String> cmbTamano;
    @FXML private ComboBox<String> cmbProteccion;

    @FXML private Button btnCancelar;
    @FXML private Button btnGuardar;

    private OrdenEnvioRepository repository;
    private OrdenEnvio ordenEnEdicion;
    private boolean guardadoExitoso = false;

    @FXML
    public void initialize() {
        configurarControles();
        configurarListeners();
    }

    private void configurarControles() {
        spnCantidad.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 500, 1));
        spnKilometros.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 150, 5));

        cmbEstado.setItems(FXCollections.observableArrayList("Pendiente", "En proceso", "Finalizada"));
        cmbEstado.getSelectionModel().selectFirst();

        cmbPrioridad.setItems(FXCollections.observableArrayList("Normal", "Urgente", "Express"));
        cmbPrioridad.getSelectionModel().selectFirst();

        cmbTamano.setItems(FXCollections.observableArrayList("Pequeño", "Mediano", "Grande"));
        cmbTamano.getSelectionModel().selectFirst();

        cmbProteccion.setItems(FXCollections.observableArrayList("Estándar", "Reforzada", "Frágil"));
        cmbProteccion.getSelectionModel().selectFirst();
    }

    private void configurarListeners() {
        tgTipoEnvio.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
            boolean esDocumentos = (newVal == rbDocumentos);
            gridDocumentos.setVisible(esDocumentos);
            gridDocumentos.setManaged(esDocumentos);
            gridPaquete.setVisible(!esDocumentos);
            gridPaquete.setManaged(!esDocumentos);
            lblTituloDetalle.setText(esDocumentos
                    ? "3. Detalles de Envío de Documentos"
                    : "3. Detalles de Envío de Paquete");
        });

        tgModoRemitente.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
            boolean esExistente = (newVal == rbRemitenteExistente);
            boxRemitenteExistente.setVisible(esExistente);
            boxRemitenteExistente.setManaged(esExistente);
            gridNuevoRemitente.setVisible(!esExistente);
            gridNuevoRemitente.setManaged(!esExistente);
        });
    }

    public void inicializar(OrdenEnvioRepository repository, OrdenEnvio ordenEditar) {
        this.repository = repository;
        this.ordenEnEdicion = ordenEditar;

        try {
            List<Remitente> remitentes = repository.listarRemitentes();
            cmbRemitente.setItems(FXCollections.observableArrayList(remitentes));

            if (ordenEditar == null) {
                lblTituloFormulario.setText("Nueva Solicitud de Envío");
                lblSubtituloFormulario.setText("Complete los antecedentes operativos de la orden y su remitente");
                txtCodigo.setText(repository.generarSiguienteCodigoOrden());
                txtCodigoRemitente.setText(repository.generarSiguienteCodigoRemitente());
                if (!remitentes.isEmpty()) {
                    cmbRemitente.getSelectionModel().selectFirst();
                } else {
                    rbNuevoRemitente.setSelected(true);
                }
            } else {
                cargarDatosEdicion(ordenEditar, remitentes);
            }
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    private void cargarDatosEdicion(OrdenEnvio orden, List<Remitente> remitentes) throws PersistenciaException {
        lblTituloFormulario.setText("Editar Solicitud " + orden.getCodigo());
        lblSubtituloFormulario.setText("Modifique los datos de la solicitud seleccionada");
        btnGuardar.setText("Actualizar Solicitud");

        txtCodigo.setText(orden.getCodigo());
        txtDescripcion.setText(orden.getDescripcion());
        spnCantidad.getValueFactory().setValue(orden.getCantidadEnvios());
        cmbEstado.setValue(orden.getEstado());
        txtCodigoRemitente.setText(repository.generarSiguienteCodigoRemitente());

        rbRemitenteExistente.setSelected(true);
        for (Remitente r : remitentes) {
            if (r.getCodigo().equals(orden.getRemitente().getCodigo())) {
                cmbRemitente.setValue(r);
                break;
            }
        }

        if (orden instanceof EnvioDocumentos doc) {
            rbDocumentos.setSelected(true);
            spnKilometros.getValueFactory().setValue(doc.getKilometros());
            cmbPrioridad.setValue(doc.getPrioridad());
        } else if (orden instanceof EnvioPaquete paq) {
            rbPaquete.setSelected(true);
            cmbTamano.setValue(paq.getTamano());
            cmbProteccion.setValue(paq.getProteccion());
        }
    }

    @FXML
    private void handleGuardar() {
        try {
            String codigo = txtCodigo.getText().trim();
            String descripcion = txtDescripcion.getText().trim();
            int cantidad = spnCantidad.getValue();
            String estado = cmbEstado.getValue();

            Remitente remitente;
            boolean crearRemitente = rbNuevoRemitente.isSelected();

            if (crearRemitente) {
                remitente = new Remitente(
                        txtCodigoRemitente.getText().trim(),
                        txtNombreRemitente.getText().trim(),
                        txtCorreoRemitente.getText().trim()
                );
            } else {
                remitente = cmbRemitente.getValue();
                if (remitente == null) {
                    throw new ValidacionException("Debe seleccionar un remitente existente o registrar uno nuevo.");
                }
            }

            OrdenEnvio orden;
            if (rbDocumentos.isSelected()) {
                orden = new EnvioDocumentos(
                        codigo,
                        descripcion,
                        cantidad,
                        estado,
                        remitente,
                        spnKilometros.getValue(),
                        cmbPrioridad.getValue()
                );
            } else {
                orden = new EnvioPaquete(
                        codigo,
                        descripcion,
                        cantidad,
                        estado,
                        remitente,
                        cmbTamano.getValue(),
                        cmbProteccion.getValue()
                );
            }

            if (ordenEnEdicion == null) {
                if (crearRemitente) {
                    repository.guardarOrdenConNuevoRemitente(orden, remitente);
                } else {
                    repository.guardarOrden(orden);
                }
            } else {
                if (crearRemitente) {
                    repository.registrarNuevoRemitente(remitente);
                }
                repository.actualizarOrden(orden);
            }

            guardadoExitoso = true;
            cerrarVentana();

        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación de Datos", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Persistencia", e.getMessage());
        }
    }

    @FXML
    private void handleCancelar() {
        guardadoExitoso = false;
        cerrarVentana();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnCancelar.getScene().getWindow();
        stage.close();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}