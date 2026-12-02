package com.sps.security.controller;

import com.sps.security.model.enums.TipoElemento;
import com.sps.security.model.operative.Servicio;
import com.sps.security.model.supervised.ElementoSupervisado;
import com.sps.security.service.ElementoSupervisadoService;
import com.sps.security.service.ServicioService;
import com.sps.security.service.access_service.AuthService;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.util.StringConverter;

import java.util.List;

public class GestionElementosSupervisadosController {

    @FXML
    private ComboBox<Servicio> campoIdServicio;

    private final ObservableList<ElementoSupervisado> listaElementos =
            FXCollections.observableArrayList();

    private ElementoSupervisado elementoSeleccionado;
    private String filtroActual = "TODOS";
    private Integer filtroIdServicio;

    // Campos del formulario
    @FXML private TextField campoIdServicio;
    @FXML private ComboBox<TipoElemento> comboTipoElemento;
    @FXML private TextField campoIdentificador;
    @FXML private TextField campoDescripcion;
    @FXML private CheckBox chkEstadoActivo;

    // Filtros
    @FXML private TextField campoFiltroServicio;
    @FXML private ToggleButton btnFiltroTodos;
    @FXML private ToggleButton btnFiltroActivos;
    @FXML private ToggleButton btnFiltroInactivos;

    // Tabla
    @FXML private TableView<ElementoSupervisado> tablaElementos;

    @FXML private TableColumn<ElementoSupervisado, Integer> columnaId;
    @FXML private TableColumn<ElementoSupervisado, Integer> columnaIdServicio;
    @FXML private TableColumn<ElementoSupervisado, TipoElemento> columnaTipo;
    @FXML private TableColumn<ElementoSupervisado, String> columnaIdentificador;
    @FXML private TableColumn<ElementoSupervisado, String> columnaDescripcion;
    @FXML private TableColumn<ElementoSupervisado, String> columnaEstado;
    @FXML private TableColumn<ElementoSupervisado, Void> columnaAcciones;

    // Formulario modal
    @FXML private StackPane modalFormulario;
    @FXML private Label lblModalTitulo;

    // Botones
    @FXML private Button botonGuardar;
    @FXML private Button btnNuevoElemento;
    @FXML private Button btnActualizarElemento;
    @FXML private Button btnEliminarElemento;

    @FXML
    public void initialize() {

        boolean puedeGestionar =
                AuthService.tienePermiso("ELEMENTO_GESTION");

        configurarVisible(btnNuevoElemento, puedeGestionar);
        configurarVisible(botonGuardar, puedeGestionar);
        configurarVisible(btnActualizarElemento, puedeGestionar);
        configurarVisible(btnEliminarElemento, puedeGestionar);

        comboTipoElemento.setItems(
                FXCollections.observableArrayList(TipoElemento.values())
        );

        chkEstadoActivo.setSelected(true);

        configurarFiltros();
        configurarColumnas();
        configurarColumnaEstado();
        configurarColumnaAcciones(puedeGestionar);

        tablaElementos.setItems(listaElementos);

        tablaElementos.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, anterior, actual) -> {

                    elementoSeleccionado = actual;

                    if (actual != null) {
                        cargarElementoEnFormulario(actual);
                    }
                });

        tablaElementos.setRowFactory(tabla -> {

            TableRow<ElementoSupervisado> fila = new TableRow<>();

            fila.setOnMouseClicked(event -> {

                if (puedeGestionar
                        && event.getClickCount() == 2
                        && !fila.isEmpty()) {

                    cargarElementoEnFormulario(fila.getItem());
                    abrirFormularioEdicion();
                }
            });

            return fila;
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
    private void filtrarInactivos() {

        filtroActual = "INACTIVOS";
        btnFiltroInactivos.setSelected(true);

        actualizarTabla();
    }

    // FILTRAR POR ID DE SERVICIO

    @FXML
    private void filtrarPorServicio() {

        try {

            String filtro = campoFiltroServicio.getText();

            if (filtro == null || filtro.isBlank()) {

                filtroIdServicio = null;

            } else {

                filtroIdServicio = parsearEntero(
                        filtro,
                        "El ID de servicio debe ser un entero positivo."
                );
            }

            actualizarTabla();

        } catch (IllegalArgumentException e) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Filtro inválido",
                    e.getMessage()
            );
        }
    }

    @FXML
    private TableColumn<ElementoSupervisado, String> columnaEstado;
    @FXML
    private TableColumn<ElementoSupervisado, Void> columnaAcciones;

    private final ElementoSupervisadoService elementoService;
    private final ServicioService servicioService;
    private final ObservableList<ElementoSupervisado> listaElementos;
    private final ObservableList<Servicio> serviciosDisponibles;
    private ElementoSupervisado elementoSeleccionado;
    @FXML private StackPane modalFormulario;
    @FXML private Label lblModalTitulo;
    @FXML private Button btnNuevoElemento;
    @FXML private Button btnDesactivarElemento;
    @FXML private Button btnEliminarElemento;

    public GestionElementosSupervisadosController() {
        this.elementoService = new ElementoSupervisadoService();
        this.servicioService = new ServicioService();
        this.listaElementos = FXCollections.observableArrayList();
        this.serviciosDisponibles = FXCollections.observableArrayList();
    }

    // ACTUALIZAR TABLA

    @FXML
    public void initialize() {
        boolean puedeGestionar = AuthService.tienePermiso("ELEMENTO_GESTION");
        configurarVisible(btnNuevoElemento, puedeGestionar);
        configurarVisible(botonGuardar, puedeGestionar);
        configurarVisible(btnDesactivarElemento, puedeGestionar);
        configurarVisible(btnEliminarElemento, puedeGestionar);
        comboTipoElemento.setItems(FXCollections.observableArrayList(TipoElemento.values()));
        configurarComboServicios();
        cargarServiciosDisponibles();

        try {

        configurarColumnas();
        configurarColumnaAcciones(puedeGestionar);
        tablaElementos.setItems(listaElementos);

            switch (filtroActual) {

                case "ACTIVOS":
                    elementos =
                            elementoService.listarElementosActivos();
                    break;

                case "INACTIVOS":
                    elementos =
                            elementoService.listarElementosInactivos();
                    break;

                default:
                    elementos =
                            elementoService.listarElementos();
                    break;
            }

            if (filtroIdServicio != null) {

                elementos = elementos.stream()
                        .filter(elemento ->
                                filtroIdServicio.equals(
                                        elemento.getIdServicio()
                                ))
                        .toList();
            }

            tablaElementos.getSelectionModel().clearSelection();
            elementoSeleccionado = null;

            listaElementos.setAll(elementos);

        } catch (RuntimeException e) {

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error al cargar datos",
                    "No se pudieron obtener los elementos: "
                            + e.getMessage()
            );
        }
    }

    // CONFIGURACIÓN DE COLUMNAS

    private void configurarColumnas() {

        columnaId.setCellValueFactory(dato ->
                new ReadOnlyObjectWrapper<>(
                        dato.getValue().getIdElemento()
                ));

        columnaIdServicio.setCellValueFactory(dato ->
                new ReadOnlyObjectWrapper<>(
                        dato.getValue().getIdServicio()
                ));

        columnaTipo.setCellValueFactory(dato ->
                new ReadOnlyObjectWrapper<>(
                        dato.getValue().getTipoElemento()
                ));

        columnaIdentificador.setCellValueFactory(dato ->
                new ReadOnlyStringWrapper(
                        dato.getValue().getIdentificador()
                ));

        columnaDescripcion.setCellValueFactory(dato ->
                new ReadOnlyStringWrapper(
                        dato.getValue().getDescripcion()
                ));

        columnaEstado.setCellValueFactory(dato -> {

            Boolean activo = dato.getValue().getEstadoActivo();

            String estado = activo == null
                    ? "SIN ESTADO"
                    : activo ? "ACTIVO" : "INACTIVO";

            return new ReadOnlyStringWrapper(estado);
        });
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

                if ("ACTIVO".equals(estado)) {

                    setText("● Activo");

                    setStyle(
                            "-fx-text-fill: #22c55e;" +
                                    "-fx-font-weight: bold;"
                    );

                } else if ("INACTIVO".equals(estado)) {

                    setText("● Inactivo");

                    setStyle(
                            "-fx-text-fill: #ef4444;" +
                                    "-fx-font-weight: bold;"
                    );

                } else {

                    setText("Sin estado");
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
                        new Tooltip("Editar elemento")
                );

                btnEditar.setOnAction(event -> {

                    if (!AuthService.tienePermiso("ELEMENTO_GESTION")) {
                        return;
                    }

                    ElementoSupervisado elemento =
                            getTableRow().getItem();

                    if (elemento != null) {

                        tablaElementos.getSelectionModel()
                                .select(elemento);

                        cargarElementoEnFormulario(elemento);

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
                    setStyle("");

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

        if (!AuthService.tienePermiso("ELEMENTO_GESTION")) return;
        cargarServiciosDisponibles();
        limpiarFormulario();

        lblModalTitulo.setText("Nuevo Elemento Supervisado");

        configurarBotonesFormulario(true);

        mostrarFormulario();
    }

    // FORMULARIO EDICIÓN

    private void abrirFormularioEdicion() {

        if (!AuthService.tienePermiso("ELEMENTO_GESTION")) return;

        if (elementoSeleccionado == null) return;

        lblModalTitulo.setText("Editar Elemento Supervisado");

        configurarBotonesFormulario(false);

        mostrarFormulario();
    }

    private void configurarBotonesFormulario(boolean nuevo) {

        boolean puedeGestionar =
                AuthService.tienePermiso("ELEMENTO_GESTION");

        configurarVisible(
                botonGuardar,
                nuevo && puedeGestionar
        );

        configurarVisible(
                btnActualizarElemento,
                !nuevo && puedeGestionar
        );

        configurarVisible(
                btnEliminarElemento,
                !nuevo && puedeGestionar
        );
    }

    private void configurarVisible(Button button, boolean visible) {

        button.setVisible(visible);
        button.setManaged(visible);
    }

    @FXML
    public void mostrarFormulario() {

        if (!AuthService.tienePermiso("ELEMENTO_GESTION")) return;

        modalFormulario.setVisible(true);
        modalFormulario.setManaged(true);
    }

    @FXML
    public void ocultarFormulario() {

        modalFormulario.setVisible(false);
        modalFormulario.setManaged(false);

        elementoSeleccionado = null;

        tablaElementos.getSelectionModel().clearSelection();
    }

    private void configurarColumnaAcciones(boolean puedeGestionar) {
        columnaAcciones.setCellFactory(column -> new TableCell<>() {
            private final Button btnEditar = new Button("✎");

            {
                btnEditar.getStyleClass().add("table-action-btn");
                btnEditar.setTooltip(new Tooltip("Editar elemento"));
                btnEditar.setOnAction(event -> {
                    ElementoSupervisado elemento = getTableRow().getItem();
                    if (elemento == null) return;
                    elementoSeleccionado = elemento;
                    tablaElementos.getSelectionModel().select(elemento);
                    lblModalTitulo.setText("Editar Elemento Supervisado");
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
    private void guardarElemento() {

        if (!AuthService.tienePermiso("ELEMENTO_GESTION")) return;

        try {
            Servicio servicio = campoIdServicio.getValue();
            if (servicio == null) {
                throw new IllegalArgumentException("Debe seleccionar un ID de servicio válido.");
            }
            Integer idServicio = servicio.getIdServicio();
            TipoElemento tipo = comboTipoElemento.getValue();
            String identificador = campoIdentificador.getText();
            String descripcion = campoDescripcion.getText() != null && !campoDescripcion.getText().isBlank()
                    ? campoDescripcion.getText().trim()
                    : null;
            Boolean estadoActivo = "ACTIVO".equals(comboEstado.getValue());

            if (elementoSeleccionado == null) {
                ElementoSupervisado nuevoElemento = new ElementoSupervisado();
                nuevoElemento.setIdServicio(idServicio);
                nuevoElemento.setTipoElemento(tipo);
                nuevoElemento.setIdentificador(identificador);
                nuevoElemento.setDescripcion(descripcion);
                nuevoElemento.setEstadoActivo(estadoActivo);

                elementoService.registrarElemento(nuevoElemento);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Registro exitoso", "El elemento supervisado se registró correctamente.");
            } else {
                elementoSeleccionado.setIdServicio(idServicio);
                elementoSeleccionado.setTipoElemento(tipo);
                elementoSeleccionado.setIdentificador(identificador);
                elementoSeleccionado.setDescripcion(descripcion);
                elementoSeleccionado.setEstadoActivo(estadoActivo);

                elementoService.actualizarElemento(elementoSeleccionado);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Actualización exitosa", "El elemento supervisado se actualizó correctamente.");
            }

            ElementoSupervisado elemento =
                    construirElemento(null);

            elementoService.registrarElemento(elemento);

            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Registro exitoso",
                    "El elemento supervisado se registró correctamente."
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

    // ACTUALIZAR ELEMENTO

    @FXML
    private void actualizarElemento() {

        if (!AuthService.tienePermiso("ELEMENTO_GESTION")) return;

        if (elementoSeleccionado == null) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Selección requerida",
                    "Selecciona un elemento de la tabla."
            );

            return;
        }

        try {

            ElementoSupervisado elemento = construirElemento(
                    elementoSeleccionado.getIdElemento()
            );

            elementoService.actualizarElemento(elemento);

            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Actualización exitosa",
                    "El elemento supervisado se actualizó correctamente."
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

    // ELIMINAR ELEMENTO

    @FXML
    private void eliminarElemento() {

        if (!AuthService.tienePermiso("ELEMENTO_GESTION")) return;

        if (elementoSeleccionado == null) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Selección requerida",
                    "Selecciona un elemento para eliminar."
            );

            return;
        }

        Alert confirmacion = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);

        confirmacion.setContentText(
                "¿Deseas eliminar el elemento \""
                        + elementoSeleccionado.getIdentificador()
                        + "\"?"
        );

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL)
                == ButtonType.OK) {

            try {

                elementoService.eliminarElemento(
                        elementoSeleccionado
                );

                mostrarAlerta(
                        Alert.AlertType.INFORMATION,
                        "Elemento eliminado",
                        "El elemento supervisado fue eliminado correctamente."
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
    private void nuevoElemento() {

        if (!AuthService.tienePermiso("ELEMENTO_GESTION")) return;

        if (elementoSeleccionado != null) {

            cargarElementoEnFormulario(elementoSeleccionado);

        } else {

            limpiarFormulario();
        }
    }

    private void limpiarFormulario() {

        campoIdServicio.setValue(serviciosDisponibles.stream()
                .filter(servicio -> servicio.getIdServicio().equals(elemento.getIdServicio()))
                .findFirst()
                .orElse(null));
        comboTipoElemento.setValue(elemento.getTipoElemento());
        campoIdentificador.setText(elemento.getIdentificador());
        campoDescripcion.setText(elemento.getDescripcion() != null ? elemento.getDescripcion() : "");
        comboEstado.setValue(Boolean.TRUE.equals(elemento.getEstadoActivo()) ? "ACTIVO" : "INACTIVO");
        botonGuardar.setText("Actualizar elemento");
    }

        elementoSeleccionado = null;
        campoIdServicio.setValue(null);
        comboTipoElemento.setValue(null);
        campoIdentificador.clear();
        campoDescripcion.clear();

        chkEstadoActivo.setSelected(true);
    }

    // CONSTRUIR OBJETO ELEMENTO

    private ElementoSupervisado construirElemento(Integer id) {

        Integer idServicio = parsearEntero(
                campoIdServicio.getText(),
                "Debe ingresar un ID de servicio válido y mayor que cero."
        );

        return new ElementoSupervisado(
                id,
                idServicio,
                comboTipoElemento.getValue(),
                obtenerTexto(campoIdentificador),
                obtenerTexto(campoDescripcion),
                chkEstadoActivo.isSelected()
        );
    }

    private String obtenerTexto(TextField campo) {

        String texto = campo.getText();

        return texto == null || texto.isBlank()
                ? null
                : texto.trim();
    }

    // CARGAR ELEMENTO EN FORMULARIO

    private void cargarElementoEnFormulario(
            ElementoSupervisado elemento) {

        if (elemento == null) return;

        elementoSeleccionado = elemento;

        campoIdServicio.setText(
                elemento.getIdServicio() != null
                        ? String.valueOf(elemento.getIdServicio())
                        : ""
        );

        comboTipoElemento.setValue(
                elemento.getTipoElemento()
        );

        campoIdentificador.setText(
                elemento.getIdentificador()
        );

        campoDescripcion.setText(
                elemento.getDescripcion() != null
                        ? elemento.getDescripcion()
                        : ""
        );

        chkEstadoActivo.setSelected(
                Boolean.TRUE.equals(elemento.getEstadoActivo())
        );
    }

    // VALIDAR IDENTIFICADORES

    private Integer parsearEntero(
            String texto,
            String mensajeError) {

        if (texto == null || texto.isBlank()) {

            throw new IllegalArgumentException(mensajeError);
        }

        try {

            int numero = Integer.parseInt(texto.trim());

            if (numero <= 0) {

                throw new IllegalArgumentException(mensajeError);
            }

            return numero;

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void cargarServiciosDisponibles() {
        try {
            List<Servicio> servicios = servicioService.listarServicios().stream()
                    .filter(servicio -> servicio.getIdServicio() != null)
                    .sorted((a, b) -> a.getIdServicio().compareTo(b.getIdServicio()))
                    .toList();
            serviciosDisponibles.setAll(servicios);
        } catch (RuntimeException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar servicios",
                    "No se pudieron obtener los servicios disponibles: " + e.getMessage());
        }
    }

    private void configurarComboServicios() {
        campoIdServicio.setItems(serviciosDisponibles);
        campoIdServicio.setConverter(new StringConverter<>() {
            @Override
            public String toString(Servicio servicio) {
                return servicio == null || servicio.getNombreServicio() == null
                        ? ""
                        : servicio.getNombreServicio() + " (#" + servicio.getIdServicio() + ")";
            }

            @Override
            public Servicio fromString(String texto) {
                if (texto == null || texto.isBlank()) return null;
                return serviciosDisponibles.stream()
                        .filter(servicio -> toString(servicio).equals(texto))
                        .findFirst()
                        .orElse(null);
            }
        });
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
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