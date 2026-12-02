package com.sps.security.controller;

import com.sps.security.model.operative.Servicio;
import com.sps.security.service.ServicioService;
import com.sps.security.service.access_service.AuthService;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.StackPane;

import java.time.LocalDate;
import java.util.List;

public class GestionServiciosController {

    private final ServicioService servicioService =
            new ServicioService();

    private final ObservableList<Servicio> listaServicios =
            FXCollections.observableArrayList();

    private Servicio servicioSeleccionado;
    private String filtroActual = "TODOS";

    // Campos del formulario
    @FXML private TextField campoIdCliente;
    @FXML private TextField campoNombreServicio;
    @FXML private TextField campoDireccion;
    @FXML private DatePicker campoFechaInicio;
    @FXML private CheckBox chkEstadoActivo;

    // Filtros
    @FXML private ToggleButton btnFiltroTodos;
    @FXML private ToggleButton btnFiltroActivos;
    @FXML private ToggleButton btnFiltroInactivos;

    // Tabla
    @FXML private TableView<Servicio> tablaServicios;

    @FXML private TableColumn<Servicio, Integer> columnaId;
    @FXML private TableColumn<Servicio, Integer> columnaIdCliente;
    @FXML private TableColumn<Servicio, String> columnaNombre;
    @FXML private TableColumn<Servicio, String> columnaDireccion;
    @FXML private TableColumn<Servicio, LocalDate> columnaFechaInicio;
    @FXML private TableColumn<Servicio, String> columnaEstado;
    @FXML private TableColumn<Servicio, Void> columnaAcciones;

    // Modal
    @FXML private StackPane modalFormulario;
    @FXML private Label lblModalTitulo;

    // Botones
    @FXML private Button botonGuardar;
    @FXML private Button btnNuevoServicio;
    @FXML private Button btnEliminarServicio;
    @FXML private Button btnActualizarServicio;

    @FXML
    public void initialize() {

        boolean puedeGestionar =
                AuthService.tienePermiso("SERVICIO_GESTION");

        configurarVisible(btnNuevoServicio, puedeGestionar);
        configurarVisible(botonGuardar, puedeGestionar);
        configurarVisible(btnActualizarServicio, puedeGestionar);
        configurarVisible(btnEliminarServicio, puedeGestionar);

        chkEstadoActivo.setSelected(true);

        configurarFiltros();
        configurarColumnas();
        configurarColumnaEstado();
        configurarColumnaAcciones(puedeGestionar);

        tablaServicios.setItems(listaServicios);

        tablaServicios.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, anterior, actual) -> {

                    if (actual != null) {
                        cargarServicioEnFormulario(actual);
                    }
                });

        tablaServicios.setOnMouseClicked(event -> {

            if (puedeGestionar
                    && event.getClickCount() == 2
                    && tablaServicios.getSelectionModel()
                    .getSelectedItem() != null) {

                cargarServicioEnFormulario(
                        tablaServicios.getSelectionModel()
                                .getSelectedItem()
                );

                abrirFormularioEdicion();
            }
        });

        actualizarTabla();
    }

    // CONFIGURACIÓN DE FILTROS

    private void configurarFiltros() {

        ToggleGroup grupoFiltros = new ToggleGroup();

        btnFiltroTodos.setToggleGroup(grupoFiltros);
        btnFiltroActivos.setToggleGroup(grupoFiltros);
        btnFiltroInactivos.setToggleGroup(grupoFiltros);

        btnFiltroTodos.setSelected(true);
    }

    @FXML
    private void filtrarTodos() {

        filtroActual = "TODOS";
        btnFiltroTodos.setSelected(true);

        actualizarTabla();
    }

    @FXML
    private void filtrarActivos() {

        filtroActual = "ACTIVOS";
        btnFiltroActivos.setSelected(true);

        actualizarTabla();
    }

    @FXML
    private TableColumn<Servicio, String> columnaEstado;
    @FXML
    private TableColumn<Servicio, Void> columnaAcciones;
    @FXML private StackPane modalFormulario;
    @FXML private Label lblModalTitulo;
    @FXML private Button btnNuevoServicio;
    @FXML private Button btnDesactivarServicio;
    @FXML private Button btnEliminarServicio;

        filtroActual = "INACTIVOS";
        btnFiltroInactivos.setSelected(true);

        actualizarTabla();
    }

    // ACTUALIZAR TABLA

    @FXML
    private void actualizarTabla() {

        configurarColumnas();
        configurarColumnaAcciones(puedeGestionar);
        tablaServicios.setItems(listaServicios);

            listaServicios.setAll(servicios);

        } catch (RuntimeException e) {

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error al cargar datos",
                    "No se pudieron obtener los servicios: "
                            + e.getMessage()
            );
        }
    }

    // CONFIGURACIÓN DE COLUMNAS

    private void configurarColumnas() {

        columnaId.setCellValueFactory(
                new PropertyValueFactory<>("idServicio")
        );

        columnaIdCliente.setCellValueFactory(
                new PropertyValueFactory<>("idCliente")
        );

        columnaNombre.setCellValueFactory(
                new PropertyValueFactory<>("nombreServicio")
        );

        columnaDireccion.setCellValueFactory(
                new PropertyValueFactory<>("direccion")
        );

        columnaFechaInicio.setCellValueFactory(
                new PropertyValueFactory<>("fechaInicio")
        );

        columnaEstado.setCellValueFactory(
                new PropertyValueFactory<>("estado")
        );
    }

    // COLUMNA ESTADO

    private void configurarColumnaEstado() {

        columnaEstado.setCellFactory(columna -> new TableCell<>() {

            @Override
            protected void updateItem(String estado, boolean empty) {

                super.updateItem(estado, empty);

                if (empty || estado == null) {

                    setText(null);
                    setGraphic(null);
                    setStyle("");

                    return;
                }

                if ("ACTIVO".equalsIgnoreCase(estado)) {

                    setText("● Activo");

                    setStyle(
                            "-fx-text-fill: #22c55e;" +
                                    "-fx-font-weight: bold;"
                    );

                } else if ("INACTIVO".equalsIgnoreCase(estado)) {

                    setText("● Inactivo");

                    setStyle(
                            "-fx-text-fill: #ef4444;" +
                                    "-fx-font-weight: bold;"
                    );

                } else {

                    setText(estado);
                    setStyle("");
                }
            }
        });
    }

    // COLUMNA ACCIONES

    private void configurarColumnaAcciones(boolean puedeGestionar) {

        columnaAcciones.setVisible(puedeGestionar);
        columnaAcciones.setSortable(false);

        columnaAcciones.setCellFactory(columna -> new TableCell<>() {

            private final Button btnEditar = new Button("✎");

            {
                btnEditar.getStyleClass().addAll(
                        "operativo-button",
                        "operativo-secondary"
                );

                btnEditar.setTooltip(
                        new Tooltip("Editar servicio")
                );

                btnEditar.setOnAction(event -> {

                    if (!AuthService.tienePermiso("SERVICIO_GESTION")) {
                        return;
                    }

                    Servicio servicio = getTableRow().getItem();

                    if (servicio != null) {

                        tablaServicios.getSelectionModel()
                                .select(servicio);

                        cargarServicioEnFormulario(servicio);
                        abrirFormularioEdicion();
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {

                super.updateItem(item, empty);

                setText(null);

                if (empty || !puedeGestionar) {

                    setGraphic(null);

                } else {

                    setGraphic(btnEditar);
                    setStyle("-fx-alignment: CENTER;");
                }
            }
        });
    }

    // FORMULARIO NUEVO

    @FXML
    public void abrirFormularioNuevo() {

        if (!AuthService.tienePermiso("SERVICIO_GESTION")) return;

        servicioSeleccionado = null;

        tablaServicios.getSelectionModel().clearSelection();

        limpiarFormulario();

        lblModalTitulo.setText("Nuevo Servicio");

        configurarBotonesFormulario(true);

        mostrarFormulario();
    }

    // FORMULARIO EDICIÓN

    private void abrirFormularioEdicion() {

        if (!AuthService.tienePermiso("SERVICIO_GESTION")) return;

        if (servicioSeleccionado == null) return;

        lblModalTitulo.setText("Editar Servicio");

        configurarBotonesFormulario(false);

        mostrarFormulario();
    }

    private void configurarBotonesFormulario(boolean nuevo) {

        boolean puedeGestionar =
                AuthService.tienePermiso("SERVICIO_GESTION");

        configurarVisible(
                botonGuardar,
                nuevo && puedeGestionar
        );

        configurarVisible(
                btnActualizarServicio,
                !nuevo && puedeGestionar
        );

        configurarVisible(
                btnEliminarServicio,
                !nuevo && puedeGestionar
        );
    }

    private void configurarVisible(Button button, boolean visible) {

        button.setVisible(visible);
        button.setManaged(visible);
    }

    @FXML
    public void mostrarFormulario() {

        if (!AuthService.tienePermiso("SERVICIO_GESTION")) return;

        modalFormulario.setVisible(true);
        modalFormulario.setManaged(true);
    }

    @FXML
    public void ocultarFormulario() {

        modalFormulario.setVisible(false);
        modalFormulario.setManaged(false);

        servicioSeleccionado = null;

        tablaServicios.getSelectionModel().clearSelection();
    }

    private void configurarColumnaAcciones(boolean puedeGestionar) {
        columnaAcciones.setCellFactory(column -> new TableCell<>() {
            private final Button btnEditar = new Button("✎");

            {
                btnEditar.getStyleClass().add("table-action-btn");
                btnEditar.setTooltip(new Tooltip("Editar servicio"));
                btnEditar.setOnAction(event -> {
                    Servicio servicio = getTableRow().getItem();
                    if (servicio == null) return;
                    servicioSeleccionado = servicio;
                    tablaServicios.getSelectionModel().select(servicio);
                    lblModalTitulo.setText("Editar Servicio");
                    mostrarFormulario();
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty || !puedeGestionar ? null : btnEditar);
                setAlignment(javafx.geometry.Pos.CENTER);
            }
        });
    }

    @FXML
    private void guardarServicio() {

        if (!AuthService.tienePermiso("SERVICIO_GESTION")) return;

        try {

            Servicio servicio = construirServicio(null);

            servicioService.registrarServicio(servicio);

            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Registro exitoso",
                    "El servicio se registró correctamente."
            );

            ocultarFormulario();
            actualizarTabla();

        } catch (IllegalArgumentException e) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Datos inválidos",
                    e.getMessage()
            );

        } catch (RuntimeException e) {

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error al guardar",
                    e.getMessage()
            );
        }
    }

    // ACTUALIZAR SERVICIO

    @FXML
    private void actualizarServicio() {

        if (!AuthService.tienePermiso("SERVICIO_GESTION")) return;

        if (servicioSeleccionado == null) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Selección requerida",
                    "Selecciona un servicio de la tabla."
            );

            return;
        }

        try {

            Servicio servicio = construirServicio(
                    servicioSeleccionado.getIdServicio()
            );

            servicioService.actualizarServicio(servicio);

            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Actualización exitosa",
                    "El servicio se actualizó correctamente."
            );

            ocultarFormulario();
            actualizarTabla();

        } catch (IllegalArgumentException e) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Datos inválidos",
                    e.getMessage()
            );

        } catch (RuntimeException e) {

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error al actualizar",
                    e.getMessage()
            );
        }
    }

    // ELIMINAR SERVICIO

    @FXML
    private void eliminarServicio() {

        if (!AuthService.tienePermiso("SERVICIO_GESTION")) return;

        if (servicioSeleccionado == null) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Selección requerida",
                    "Selecciona un servicio para eliminar."
            );

            return;
        }

        Alert confirmacion = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);

        confirmacion.setContentText(
                "¿Deseas eliminar el servicio \""
                        + servicioSeleccionado.getNombreServicio()
                        + "\"?"
        );

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL)
                == ButtonType.OK) {

            try {

                servicioService.eliminarServicio(servicioSeleccionado);

                mostrarAlerta(
                        Alert.AlertType.INFORMATION,
                        "Servicio eliminado",
                        "El servicio fue eliminado correctamente."
                );

                ocultarFormulario();
                actualizarTabla();

            } catch (RuntimeException e) {

                mostrarAlerta(
                        Alert.AlertType.ERROR,
                        "Error al eliminar",
                        e.getMessage()
                );
            }
        }
    }

    // LIMPIAR FORMULARIO

    @FXML
    private void nuevoServicio() {

        if (!AuthService.tienePermiso("SERVICIO_GESTION")) return;

        if (servicioSeleccionado != null) {

            cargarServicioEnFormulario(servicioSeleccionado);

        } else {

            limpiarFormulario();
        }
    }

    private void limpiarFormulario() {

        campoIdCliente.clear();
        campoNombreServicio.clear();
        campoDireccion.clear();
        campoFechaInicio.setValue(null);

        chkEstadoActivo.setSelected(true);
    }

    // CONSTRUIR OBJETO SERVICIO

    private Servicio construirServicio(Integer id) {

        String estado = chkEstadoActivo.isSelected()
                ? "ACTIVO"
                : "INACTIVO";

        // Conservar estados distintos si ya existen en la BD.
        if (id != null && servicioSeleccionado != null) {

            String estadoAnterior = servicioSeleccionado.getEstado();

            if (estadoAnterior != null
                    && !"ACTIVO".equalsIgnoreCase(estadoAnterior)
                    && !"INACTIVO".equalsIgnoreCase(estadoAnterior)
                    && !chkEstadoActivo.isSelected()) {

                estado = estadoAnterior;
            }
        }

        return new Servicio(
                id,
                parsearIdCliente(),
                obtenerTexto(campoNombreServicio),
                obtenerTexto(campoDireccion),
                campoFechaInicio.getValue(),
                estado
        );
    }

    private String obtenerTexto(TextField campo) {

        String texto = campo.getText();

        return texto == null ? null : texto.trim();
    }

    // CARGAR SERVICIO EN FORMULARIO

    private void cargarServicioEnFormulario(Servicio servicio) {

        if (servicio == null) return;

        servicioSeleccionado = servicio;

        campoIdCliente.setText(
                servicio.getIdCliente() != null
                        ? String.valueOf(servicio.getIdCliente())
                        : ""
        );

        campoNombreServicio.setText(
                servicio.getNombreServicio()
        );

        campoDireccion.setText(
                servicio.getDireccion()
        );

        campoFechaInicio.setValue(
                servicio.getFechaInicio()
        );

        chkEstadoActivo.setSelected(
                "ACTIVO".equalsIgnoreCase(servicio.getEstado())
        );
    }

    // VALIDAR ID DEL CLIENTE

    private Integer parsearIdCliente() {

        String textoId = campoIdCliente.getText();

        if (textoId == null || textoId.isBlank()) {

            throw new IllegalArgumentException(
                    "Debe ingresar un ID de cliente."
            );
        }

        try {

            int id = Integer.parseInt(textoId.trim());

            if (id <= 0) {

                throw new IllegalArgumentException(
                        "El ID del cliente debe ser mayor que cero."
                );
            }

            return id;

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "El ID del cliente debe ser un número entero válido."
            );
        }
    }

    // ALERTAS

    private void mostrarAlerta(
            Alert.AlertType tipo,
            String titulo,
            String mensaje
    ) {

        Alert alerta = new Alert(tipo);

        alerta.setTitle(titulo);
        alerta.setHeaderText(null);

        alerta.setContentText(
                mensaje == null
                        ? "Ha ocurrido un error."
                        : mensaje
        );

        alerta.showAndWait();
    }
}