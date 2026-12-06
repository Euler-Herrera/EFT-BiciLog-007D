package controller;

import dao.PersistenciaException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.OrdenEnvio;
import model.Resumible;
import model.ValidacionException;
import repository.OrdenEnvioRepository;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

public class MainController {

    private static final String RUTA_CSS = "/css/estilos.css";
    private static final String RUTA_FORMULARIO_FXML = "/view/FormularioOrdenView.fxml";

    @FXML
    private TextField txtBuscar;

    @FXML
    private TableView<OrdenEnvio> tablaOrdenes;

    @FXML
    private TableColumn<OrdenEnvio, String> colCodigo;

    @FXML
    private TableColumn<OrdenEnvio, String> colTipo;

    @FXML
    private TableColumn<OrdenEnvio, String> colRemitente;

    @FXML
    private TableColumn<OrdenEnvio, Integer> colCantidad;

    @FXML
    private TableColumn<OrdenEnvio, String> colEstado;

    @FXML
    private TableColumn<OrdenEnvio, Integer> colValor;

    @FXML
    private Label lblConteoRegistros;

    @FXML
    private Label lblTotalValor;

    private OrdenEnvioRepository repository;
    private final ObservableList<OrdenEnvio> listaMaestra = FXCollections.observableArrayList();
    private FilteredList<OrdenEnvio> listaFiltrada;
    private final NumberFormat formatoCLP = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarEstilosPorEstado();
        configurarBusquedaEnTiempoReal();
    }

    public void setRepository(OrdenEnvioRepository repository) {
        this.repository = repository;
        cargarDatosDesdeBaseDeDatos();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colRemitente.setCellValueFactory(new PropertyValueFactory<>("nombreRemitente"));
        colCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidadEnvios"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colValor.setCellValueFactory(new PropertyValueFactory<>("valorCalculado"));

        colValor.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Integer valor, boolean empty) {
                super.updateItem(valor, empty);
                if (empty || valor == null) {
                    setText(null);
                } else {
                    setText(formatoCLP.format(valor));
                }
            }
        });
    }

    // Variante I2: Estilo visual distinto para cada estado en las filas de la tabla
    private void configurarEstilosPorEstado() {
        tablaOrdenes.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(OrdenEnvio item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("fila-pendiente", "fila-proceso", "fila-finalizada");
                if (!empty && item != null && item.getEstado() != null) {
                    switch (item.getEstado()) {
                        case OrdenEnvio.ESTADO_PENDIENTE -> getStyleClass().add("fila-pendiente");
                        case OrdenEnvio.ESTADO_EN_PROCESO -> getStyleClass().add("fila-proceso");
                        case OrdenEnvio.ESTADO_FINALIZADA -> getStyleClass().add("fila-finalizada");
                    }
                }
            }
        });
    }

    // RF3: Búsqueda dinámica en tiempo real sin botón de confirmación
    private void configurarBusquedaEnTiempoReal() {
        listaFiltrada = new FilteredList<>(listaMaestra, p -> true);

        txtBuscar.textProperty().addListener((obs, valorAnterior, valorNuevo) -> {
            String criterio = (valorNuevo == null) ? "" : valorNuevo.trim().toLowerCase();
            listaFiltrada.setPredicate(orden -> {
                if (criterio.isEmpty()) {
                    return true;
                }
                boolean coincideCodigo = orden.getCodigo().toLowerCase().contains(criterio);
                boolean coincideRemitente = orden.getRemitente().getNombre().toLowerCase().contains(criterio);
                return coincideCodigo || coincideRemitente;
            });
            actualizarResumenInferior();
        });

        SortedList<OrdenEnvio> listaOrdenada = new SortedList<>(listaFiltrada);
        listaOrdenada.comparatorProperty().bind(tablaOrdenes.comparatorProperty());
        tablaOrdenes.setItems(listaOrdenada);
    }

    public void cargarDatosDesdeBaseDeDatos() {
        if (repository == null) {
            return;
        }
        try {
            listaMaestra.setAll(repository.obtenerTodasLasOrdenes());
            actualizarResumenInferior();
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Conexión MySQL",
                    "No fue posible recuperar las solicitudes desde la base de datos.\nDetalle: " + e.getMessage());
        }
    }

    private void actualizarResumenInferior() {
        int cantidad = listaFiltrada != null ? listaFiltrada.size() : 0;
        int total = (repository != null && listaFiltrada != null)
                ? repository.calcularTotalPolimorfico(listaFiltrada)
                : 0;
        lblConteoRegistros.setText("Solicitudes visibles: " + cantidad);
        lblTotalValor.setText("Total acumulado (CLP): " + formatoCLP.format(total));
    }

    @FXML
    private void handleLimpiarBusqueda() {
        txtBuscar.clear();
    }

    @FXML
    private void handleVerResumen() {
        OrdenEnvio seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección",
                    "Seleccione una solicitud de la tabla para ver su resumen.");
            return;
        }
        if (seleccionada instanceof Resumible resumible) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Resumen de Solicitud " + seleccionada.getCodigo(),
                    resumible.obtenerResumen());
        }
    }

    @FXML
    private void handleNuevaSolicitud() {
        abrirFormulario(null);
    }

    @FXML
    private void handleEditarSolicitud() {
        OrdenEnvio seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección",
                    "Debe seleccionar una solicitud de la tabla antes de editar.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void handleEliminarSolicitud() {
        OrdenEnvio seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección",
                    "Debe seleccionar una solicitud de la tabla para eliminarla.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Eliminación");
        confirmacion.setHeaderText("¿Eliminar la solicitud " + seleccionada.getCodigo() + "?");
        confirmacion.setContentText("Remitente: " + seleccionada.getRemitente().getNombre()
                + "\nEsta acción eliminará el registro permanentemente de MySQL.");
        aplicarCssDialogo(confirmacion);

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repository.eliminarOrden(seleccionada.getCodigo());
                cargarDatosDesdeBaseDeDatos();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Solicitud Eliminada",
                        "La solicitud " + seleccionada.getCodigo() + " fue eliminada correctamente.");
            } catch (ValidacionException | PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al Eliminar", e.getMessage());
            }
        }
    }

    private void abrirFormulario(OrdenEnvio ordenAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(getClass().getResource(RUTA_FORMULARIO_FXML)));
            Parent root = loader.load();

            FormularioOrdenController controller = loader.getController();
            controller.inicializarDatos(repository, ordenAEditar);

            Stage modalStage = new Stage();
            modalStage.setTitle(ordenAEditar == null ? "Nueva Solicitud - BiciLog" : "Editar Solicitud - BiciLog");
            modalStage.initModality(Modality.APPLICATION_MODAL);
            modalStage.initOwner(tablaOrdenes.getScene().getWindow());
            modalStage.setResizable(false);

            Scene scene = new Scene(root);
            scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource(RUTA_CSS)).toExternalForm());
            modalStage.setScene(scene);
            modalStage.showAndWait();

            if (controller.isGuardadoExitoso()) {
                cargarDatosDesdeBaseDeDatos();
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Interfaz",
                    "No se pudo abrir el formulario secundario: " + e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(titulo);
        alert.setContentText(mensaje);
        aplicarCssDialogo(alert);
        alert.showAndWait();
    }

    private void aplicarCssDialogo(Alert alert) {
        alert.getDialogPane().getStylesheets().add(
                Objects.requireNonNull(getClass().getResource(RUTA_CSS)).toExternalForm()
        );
    }
}