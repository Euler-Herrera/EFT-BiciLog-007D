package cl.duoc.bicilog.controller;

import cl.duoc.bicilog.model.EnvioDocumentos;
import cl.duoc.bicilog.model.EnvioPaquete;
import cl.duoc.bicilog.model.OrdenEnvio;
import cl.duoc.bicilog.model.Remitente;
import cl.duoc.bicilog.repository.OrdenEnvioRepository;
import cl.duoc.bicilog.repository.RemitenteRepository;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;

public class OrdenEnvioController {

    // Controles de búsqueda y filtrado superior (I3)
    @FXML private ComboBox<String> cmbFiltroEstado;
    @FXML private TextField txtBuscar;

    // Controles del formulario de Orden de Envío (I1)
    @FXML private TextField txtCodigoOrden;
    @FXML private ComboBox<String> cmbTipoEnvio;
    @FXML private ComboBox<Remitente> cmbRemitente;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtCantidad;
    @FXML private ComboBox<String> cmbEstado;

    // Campos dinámicos según tipo de envío
    @FXML private Label lblKilometros;
    @FXML private TextField txtKilometros;
    @FXML private Label lblPrioridad;
    @FXML private ComboBox<String> cmbPrioridad;
    @FXML private Label lblTamano;
    @FXML private ComboBox<String> cmbTamano;
    @FXML private Label lblProteccion;
    @FXML private ComboBox<String> cmbProteccion;

    // Controles del formulario de nuevo Remitente
    @FXML private TextField txtCodigoRemitente;
    @FXML private TextField txtNombreRemitente;
    @FXML private TextField txtCorreoRemitente;

    // Tabla principal y área de resumen polimórfico (I2, I3)
    @FXML private TableView<OrdenEnvio> tblOrdenes;
    @FXML private TableColumn<OrdenEnvio, String> colCodigo;
    @FXML private TableColumn<OrdenEnvio, String> colTipo;
    @FXML private TableColumn<OrdenEnvio, String> colRemitente;
    @FXML private TableColumn<OrdenEnvio, String> colDescripcion;
    @FXML private TableColumn<OrdenEnvio, Number> colCantidad;
    @FXML private TableColumn<OrdenEnvio, String> colEstado;
    @FXML private TableColumn<OrdenEnvio, Number> colValor;
    @FXML private TextArea txtResumen;

    private final OrdenEnvioRepository ordenRepo = new OrdenEnvioRepository();
    private final RemitenteRepository remitenteRepo = new RemitenteRepository();
    private final ObservableList<OrdenEnvio> listaOrdenes = FXCollections.observableArrayList();
    private FilteredList<OrdenEnvio> listaFiltrada;
    private OrdenEnvio ordenSeleccionada;

    @FXML
    public void initialize() {
        configurarCombos();
        configurarTabla();
        configurarFiltros();
        cargarRemitentes();
        cargarOrdenes();
        actualizarVisibilidadCamposTipo();
    }

    private void configurarCombos() {
        cmbTipoEnvio.setItems(FXCollections.observableArrayList("EnvioDocumentos", "EnvioPaquete"));
        cmbTipoEnvio.setValue("EnvioDocumentos");
        cmbTipoEnvio.setOnAction(e -> actualizarVisibilidadCamposTipo());

        cmbEstado.setItems(FXCollections.observableArrayList("Pendiente", "En proceso", "Finalizada"));
        cmbEstado.setValue("Pendiente");

        cmbPrioridad.setItems(FXCollections.observableArrayList("normal", "urgente"));
        cmbPrioridad.setValue("normal");

        cmbTamano.setItems(FXCollections.observableArrayList("pequeño", "mediano"));
        cmbTamano.setValue("pequeño");

        cmbProteccion.setItems(FXCollections.observableArrayList("simple", "reforzada"));
        cmbProteccion.setValue("simple");

        cmbFiltroEstado.setItems(FXCollections.observableArrayList("Todos", "Pendiente", "En proceso", "Finalizada"));
        cmbFiltroEstado.setValue("Todos");
    }

    // Muestra u oculta los campos específicos según la subclase elegida
    private void actualizarVisibilidadCamposTipo() {
        boolean esDocumento = "EnvioDocumentos".equals(cmbTipoEnvio.getValue());

        lblKilometros.setVisible(esDocumento);
        lblKilometros.setManaged(esDocumento);
        txtKilometros.setVisible(esDocumento);
        txtKilometros.setManaged(esDocumento);
        txtKilometros.setDisable(!esDocumento);

        lblPrioridad.setVisible(esDocumento);
        lblPrioridad.setManaged(esDocumento);
        cmbPrioridad.setVisible(esDocumento);
        cmbPrioridad.setManaged(esDocumento);
        cmbPrioridad.setDisable(!esDocumento);

        lblTamano.setVisible(!esDocumento);
        lblTamano.setManaged(!esDocumento);
        cmbTamano.setVisible(!esDocumento);
        cmbTamano.setManaged(!esDocumento);
        cmbTamano.setDisable(esDocumento);

        lblProteccion.setVisible(!esDocumento);
        lblProteccion.setManaged(!esDocumento);
        cmbProteccion.setVisible(!esDocumento);
        cmbProteccion.setManaged(!esDocumento);
        cmbProteccion.setDisable(esDocumento);
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCodigo()));
        colTipo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTipoEnvio()));
        colRemitente.setCellValueFactory(data -> {
            Remitente r = data.getValue().getRemitente();
            return new SimpleStringProperty(r != null ? r.getNombre() : "ID " + data.getValue().getRemitenteId());
        });
        colDescripcion.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDescripcion()));
        colCantidad.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getCantidadEnvios()));
        colEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEstado()));
        colValor.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().calcularValor()));

        // Regla I2: Aplicar clases CSS según el estado de cada fila
        tblOrdenes.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(OrdenEnvio item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("estado-pendiente", "estado-en-proceso", "estado-finalizada");
                if (!empty && item != null && item.getEstado() != null) {
                    switch (item.getEstado()) {
                        case "Pendiente" -> getStyleClass().add("estado-pendiente");
                        case "En proceso" -> getStyleClass().add("estado-en-proceso");
                        case "Finalizada" -> getStyleClass().add("estado-finalizada");
                    }
                }
            }
        });

        // Al seleccionar una fila, carga el formulario y ejecuta obtenerResumen() (Resumible)
        tblOrdenes.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            ordenSeleccionada = newSel;
            if (newSel != null) {
                cargarOrdenEnFormulario(newSel);
                txtResumen.setText(newSel.obtenerResumen());
            } else {
                txtResumen.clear();
            }
        });
    }

    private void configurarFiltros() {
        listaFiltrada = new FilteredList<>(listaOrdenes, p -> true);
        tblOrdenes.setItems(listaFiltrada);

        cmbFiltroEstado.setOnAction(e -> aplicarFiltros());
        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
    }

    private void aplicarFiltros() {
        String estadoFiltro = cmbFiltroEstado.getValue();
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();

        listaFiltrada.setPredicate(orden -> {
            boolean coincideEstado = "Todos".equals(estadoFiltro) || estadoFiltro == null
                    || estadoFiltro.equals(orden.getEstado());
            String nombreRemitente = orden.getRemitente() != null && orden.getRemitente().getNombre() != null
                    ? orden.getRemitente().getNombre().toLowerCase() : "";
            boolean coincideTexto = texto.isEmpty()
                    || orden.getCodigo().toLowerCase().contains(texto)
                    || nombreRemitente.contains(texto);
            return coincideEstado && coincideTexto;
        });
    }

    private void cargarRemitentes() {
        try {
            cmbRemitente.setItems(FXCollections.observableArrayList(remitenteRepo.obtenerTodos()));
            if (!cmbRemitente.getItems().isEmpty()) {
                cmbRemitente.getSelectionModel().selectFirst();
            }
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos",
                    "No se pudieron cargar los remitentes. Verifique que MySQL en XAMPP esté encendido.\n" + e.getMessage());
        }
    }

    private void cargarOrdenes() {
        try {
            listaOrdenes.setAll(ordenRepo.obtenerTodas());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos",
                    "No se pudieron cargar las órdenes de envío.\n" + e.getMessage());
        }
    }

    //CARGAR ORDEN DE FORMULARIO (editada)
    private void cargarOrdenEnFormulario(OrdenEnvio orden) {
        txtCodigoOrden.setText(orden.getCodigo());
        txtCodigoOrden.setDisable(true); // RF4: código inmutable al editar
        txtDescripcion.setText(orden.getDescripcion());
        txtCantidad.setText(String.valueOf(orden.getCantidadEnvios()));
        cmbEstado.setValue(orden.getEstado());

        for (Remitente r : cmbRemitente.getItems()) {
            if (r.getId() == orden.getRemitenteId()) {
                cmbRemitente.setValue(r);
                break;
            }
        }

        if (orden instanceof EnvioDocumentos doc) {
            cmbTipoEnvio.setValue("EnvioDocumentos");
            actualizarVisibilidadCamposTipo();
            txtKilometros.setText(String.valueOf(doc.getKilometros()));
            cmbPrioridad.setValue(doc.getPrioridad());
        } else if (orden instanceof EnvioPaquete paq) {
            cmbTipoEnvio.setValue("EnvioPaquete");
            actualizarVisibilidadCamposTipo();
            cmbTamano.setValue(paq.getTamano());
            cmbProteccion.setValue(paq.getProteccion());
        }
    }


    private OrdenEnvio construirOrdenDesdeFormulario(int idExistente) {
        String codigo = txtCodigoOrden.getText();
        String descripcion = txtDescripcion.getText();
        String estado = cmbEstado.getValue();
        Remitente remitente = cmbRemitente.getValue();

        int cantidad;
        try {
            cantidad = Integer.parseInt(txtCantidad.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("La cantidad debe ser un número entero válido.");
        }

        int remitenteId = remitente != null ? remitente.getId() : 0;

        if ("EnvioDocumentos".equals(cmbTipoEnvio.getValue())) {
            int km;
            try {
                km = Integer.parseInt(txtKilometros.getText().trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Los kilómetros deben ser un número entero válido.");
            }
            return new EnvioDocumentos(idExistente, codigo, descripcion, cantidad, estado,
                    remitenteId, remitente, km, cmbPrioridad.getValue());
        } else {
            return new EnvioPaquete(idExistente, codigo, descripcion, cantidad, estado,
                    remitenteId, remitente, cmbTamano.getValue(), cmbProteccion.getValue());
        }
    }

    @FXML
    private void onGuardarOrden() {
        try {
            OrdenEnvio nueva = construirOrdenDesdeFormulario(0);
            if (ordenRepo.registrarOrden(nueva)) {
                mostrarAlerta(Alert.AlertType.INFORMATION, "Registro Exitoso", "Orden de envío registrada correctamente.");
                cargarOrdenes();
                onLimpiarFormulario();
            }
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación de Negocio", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error SQL", "No se pudo guardar la orden:\n" + e.getMessage());
        }
    }

    @FXML
    private void onActualizarOrden() {
        if (ordenSeleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección Requerida", "Seleccione una orden de la tabla para actualizar.");
            return;
        }
        try {
            OrdenEnvio editada = construirOrdenDesdeFormulario(ordenSeleccionada.getId());
            if (ordenRepo.actualizarOrden(editada)) {
                mostrarAlerta(Alert.AlertType.INFORMATION, "Actualización Exitosa", "Orden de envío actualizada correctamente.");
                cargarOrdenes();
                onLimpiarFormulario();
            }
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación de Negocio", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error SQL", "No se pudo actualizar la orden:\n" + e.getMessage());
        }
    }

    @FXML
    private void onEliminarOrden() {
        if (ordenSeleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección Requerida", "Seleccione una orden de la tabla para eliminar.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Está seguro de eliminar la orden " + ordenSeleccionada.getCodigo() + "?",
                ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Confirmar Eliminación");
        confirm.showAndWait().ifPresent(resp -> {
            if (resp == ButtonType.YES) {
                try {
                    if (ordenRepo.eliminarOrden(ordenSeleccionada.getId())) {
                        mostrarAlerta(Alert.AlertType.INFORMATION, "Eliminación Exitosa", "Orden eliminada correctamente.");
                        cargarOrdenes();
                        onLimpiarFormulario();
                    }
                } catch (Exception e) {
                    mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
                }
            }
        });
    }

    @FXML
    private void onRegistrarRemitente() {
        try {
            Remitente nuevo = new Remitente(0,
                    txtCodigoRemitente.getText(),
                    txtNombreRemitente.getText(),
                    txtCorreoRemitente.getText());
            if (remitenteRepo.registrarRemitente(nuevo)) {
                mostrarAlerta(Alert.AlertType.INFORMATION, "Remitente Registrado", "El remitente fue agregado correctamente.");
                txtCodigoRemitente.clear();
                txtNombreRemitente.clear();
                txtCorreoRemitente.clear();
                cargarRemitentes();
            }
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error SQL", "No se pudo registrar el remitente:\n" + e.getMessage());
        }
    }

    @FXML
    private void onLimpiarFormulario() {
        ordenSeleccionada = null;
        tblOrdenes.getSelectionModel().clearSelection();
        txtCodigoOrden.clear();
        txtDescripcion.clear();
        txtCantidad.clear();
        txtKilometros.clear();
        cmbTipoEnvio.setValue("EnvioDocumentos");
        cmbEstado.setValue("Pendiente");
        cmbPrioridad.setValue("normal");
        cmbTamano.setValue("pequeño");
        cmbProteccion.setValue("simple");
        txtResumen.clear();
        actualizarVisibilidadCamposTipo();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}