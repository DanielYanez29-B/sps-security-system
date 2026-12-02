package com.sps.security.controller;

import com.sps.security.model.users.Cliente;
import com.sps.security.service.ClienteService;
import com.sps.security.service.access_service.AuthService;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.StackPane;

import java.util.List;

public class GestionClientesController {

    private final ClienteService clienteService = new ClienteService();

    private Cliente clienteSeleccionado;
    private String filtroActual = "TODOS";

    // Tabla
    @FXML private TableView<Cliente> tblClientes;
    @FXML private TableColumn<Cliente, Integer> colId;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colRfc;
    @FXML private TableColumn<Cliente, String> colTelefono;
    @FXML private TableColumn<Cliente, String> colEmail;
    @FXML private TableColumn<Cliente, String> colCiudad;
    @FXML private TableColumn<Cliente, String> colEstado;
    @FXML private TableColumn<Cliente, Void> colAcciones;

    // Filtros
    @FXML private ToggleButton btnFiltroTodos;
    @FXML private ToggleButton btnFiltroActivos;
    @FXML private ToggleButton btnFiltroInactivos;

    @FXML
    private TableColumn<Cliente, Void> colAcciones;

    // Campos del formulario
    @FXML private TextField txtNombre;
    @FXML private TextField txtRfc;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtEmail;
    @FXML private TextField txtCalle;
    @FXML private TextField txtNumExt;
    @FXML private TextField txtColonia;
    @FXML private TextField txtCiudad;
    @FXML private TextField txtEstado;
    @FXML private TextField txtCp;
    @FXML private CheckBox chkEstadoActivo;

    // Modal
    @FXML private StackPane modalFormulario;
    @FXML private Label lblModalTitulo;

    // Botones
    @FXML private Button btnGuardar;
    @FXML private Button btnActualizar;
    @FXML private Button btnEliminar;
    @FXML private Button btnNuevo;

    @FXML
    public void initialize() {

        boolean puedeGestionar =
                AuthService.tienePermiso("CLIENTE_GESTION");

        configurarVisible(btnNuevo, puedeGestionar);
        configurarVisible(btnGuardar, puedeGestionar);
        configurarVisible(btnActualizar, puedeGestionar);
        configurarVisible(btnEliminar, puedeGestionar);

        configurarFiltros();
        configurarTabla();
        configurarColumnaAcciones(puedeGestionar);
        cargarClientes();

        tblClientes.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, anterior, seleccionado) -> {
                    if (seleccionado != null) {
                        cargarFormulario(seleccionado);
                    }
                });

        tblClientes.setOnMouseClicked(event -> {
            if (puedeGestionar
                    && event.getClickCount() == 2
                    && tblClientes.getSelectionModel()
                    .getSelectedItem() != null) {

                cargarFormulario(
                        tblClientes.getSelectionModel().getSelectedItem()
                );

                abrirFormularioEdicion();
            }
        });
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
        cargarClientes();
    }

    @FXML
    private void filtrarActivos() {
        filtroActual = "ACTIVOS";
        btnFiltroActivos.setSelected(true);
        cargarClientes();
    }

    @FXML
    private void filtrarInactivos() {
        filtroActual = "INACTIVOS";
        btnFiltroInactivos.setSelected(true);
        cargarClientes();
    }

    private void cargarClientes() {

        List<Cliente> clientes;

        switch (filtroActual) {
            case "ACTIVOS":
                clientes = clienteService.listarClientesActivos();
                break;

            case "INACTIVOS":
                clientes = clienteService.listarClientesInactivos();
                break;

            default:
                clientes = clienteService.listarClientes();
                break;
        }

        tblClientes.getSelectionModel().clearSelection();
        clienteSeleccionado = null;

        tblClientes.setItems(
                FXCollections.observableArrayList(clientes)
        );
    }

    // CONFIGURACIÓN DE TABLA

    private void configurarTabla() {

        colId.setCellValueFactory(
                dato -> new ReadOnlyObjectWrapper<>(
                        dato.getValue().getIdcliente()
                )
        );

        colNombre.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getNombre()
                )
        );

        colRfc.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getRfc()
                )
        );

        colTelefono.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getTelefono()
                )
        );

        colEmail.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getEmail()
                )
        );

        colCiudad.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getCiudad()
                )
        );
    }

    private void configurarColumnaAcciones(boolean puedeGestionar) {
        colAcciones.setCellFactory(column -> new javafx.scene.control.TableCell<>() {
            private final Button btnEditar = new Button("✎");

            {
                btnEditar.getStyleClass().add("table-action-btn");
                btnEditar.setTooltip(new Tooltip("Editar cliente"));
                btnEditar.setOnAction(event -> {
                    Cliente cliente = getTableRow().getItem();
                    if (cliente == null) return;
                    clienteSeleccionado = cliente;
                    tblClientes.getSelectionModel().select(cliente);
                    cargarFormulario(cliente);
                    abrirFormularioEdicion();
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

    private void cargarClientes() {
        tblClientes.setItems(
                FXCollections.observableArrayList(
                        clienteService.listarClientes()
                )
        );

        colEstado.setCellFactory(columna -> new TableCell<>() {

            @Override
            protected void updateItem(String estado, boolean empty) {

                super.updateItem(estado, empty);

                if (empty || estado == null) {
                    setText(null);
                    setGraphic(null);
                    setStyle("");
                    return;
                }

                setText("● " + estado);

                if ("Activo".equals(estado)) {
                    setStyle(
                            "-fx-text-fill: #22c55e;" +
                                    "-fx-font-weight: bold;"
                    );
                } else {
                    setStyle(
                            "-fx-text-fill: #ef4444;" +
                                    "-fx-font-weight: bold;"
                    );
                }
            }
        });
    }

    // COLUMNA ACCIONES

    private void configurarColumnaAcciones(boolean puedeGestionar) {

        colAcciones.setVisible(puedeGestionar);
        colAcciones.setSortable(false);

        colAcciones.setCellFactory(columna -> new TableCell<>() {

            private final Button btnEditar = new Button("✎");

            {
                btnEditar.getStyleClass().addAll(
                        "operativo-button",
                        "operativo-secondary"
                );

                btnEditar.setTooltip(
                        new Tooltip("Editar cliente")
                );

                btnEditar.setOnAction(event -> {

                    if (!AuthService.tienePermiso("CLIENTE_GESTION")) {
                        return;
                    }

                    Cliente cliente = getTableRow().getItem();

                    if (cliente != null) {

                        tblClientes.getSelectionModel().select(cliente);

                        cargarFormulario(cliente);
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

    // FORMULARIO MODAL

    @FXML
    public void abrirFormularioNuevo() {

        if (!AuthService.tienePermiso("CLIENTE_GESTION")) return;

        clienteSeleccionado = null;
        handleLimpiar();

        lblModalTitulo.setText("Nuevo Cliente");

        configurarBotonesFormulario(true);
        mostrarFormulario();
    }

    private void abrirFormularioEdicion() {

        if (!AuthService.tienePermiso("CLIENTE_GESTION")) return;

        if (clienteSeleccionado == null) return;

        lblModalTitulo.setText("Editar Cliente");

        configurarBotonesFormulario(false);
        mostrarFormulario();
    }

    private void configurarBotonesFormulario(boolean nuevo) {

        boolean puedeGestionar =
                AuthService.tienePermiso("CLIENTE_GESTION");

        configurarVisible(btnGuardar, nuevo && puedeGestionar);
        configurarVisible(btnActualizar, !nuevo && puedeGestionar);
        configurarVisible(btnEliminar, !nuevo && puedeGestionar);
    }

    private void configurarVisible(Button button, boolean visible) {

        button.setVisible(visible);
        button.setManaged(visible);
    }

    @FXML
    public void mostrarFormulario() {

        if (!AuthService.tienePermiso("CLIENTE_GESTION")) return;

        modalFormulario.setVisible(true);
        modalFormulario.setManaged(true);
    }

    @FXML
    public void ocultarFormulario() {

        modalFormulario.setVisible(false);
        modalFormulario.setManaged(false);

        clienteSeleccionado = null;
        tblClientes.getSelectionModel().clearSelection();
    }

    // GUARDAR CLIENTE

    @FXML
    private void handleGuardar() {

        if (!AuthService.tienePermiso("CLIENTE_GESTION")) return;

        try {

            Cliente cliente = construirCliente(null);

            clienteService.registrarCliente(cliente);

            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Éxito",
                    "Cliente registrado correctamente."
            );

            ocultarFormulario();
            cargarClientes();

        } catch (Exception e) {

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error al guardar",
                    e.getMessage()
            );
        }
    }

    // ACTUALIZAR CLIENTE

    @FXML
    private void handleActualizar() {

        if (!AuthService.tienePermiso("CLIENTE_GESTION")) return;

        if (clienteSeleccionado == null) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Aviso",
                    "Selecciona un cliente de la tabla."
            );

            return;
        }

        try {

            Cliente cliente = construirCliente(
                    clienteSeleccionado.getIdcliente()
            );

            clienteService.actualizarCliente(cliente);

            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Éxito",
                    "Cliente actualizado correctamente."
            );

            ocultarFormulario();
            cargarClientes();

        } catch (Exception e) {

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error al actualizar",
                    e.getMessage()
            );
        }
    }

    // ELIMINAR CLIENTE

    @FXML
    private void handleEliminar() {

        if (!AuthService.tienePermiso("CLIENTE_GESTION")) return;

        if (clienteSeleccionado == null) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Aviso",
                    "Selecciona un cliente de la tabla."
            );

            return;
        }

        Alert confirmacion = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);

        confirmacion.setContentText(
                "¿Estás seguro de eliminar al cliente "
                        + clienteSeleccionado.getNombre() + "?"
        );

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL)
                == ButtonType.OK) {

            try {

                clienteService.eliminarCliente(clienteSeleccionado);

                mostrarAlerta(
                        Alert.AlertType.INFORMATION,
                        "Éxito",
                        "Cliente eliminado correctamente."
                );

                ocultarFormulario();
                cargarClientes();

            } catch (Exception e) {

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
    private void handleLimpiar() {

        txtNombre.clear();
        txtRfc.clear();
        txtTelefono.clear();
        txtEmail.clear();
        txtCalle.clear();
        txtNumExt.clear();
        txtColonia.clear();
        txtCiudad.clear();
        txtEstado.clear();
        txtCp.clear();

        chkEstadoActivo.setSelected(true);
    }

    // CONSTRUIR OBJETO CLIENTE

    private Cliente construirCliente(Integer id) {

        return new Cliente(
                id,
                obtenerTexto(txtNombre),
                obtenerTexto(txtRfc),
                obtenerTexto(txtTelefono),
                obtenerTexto(txtEmail),
                obtenerTexto(txtCalle),
                obtenerTexto(txtNumExt),
                null,
                obtenerTexto(txtColonia),
                obtenerTexto(txtCiudad),
                obtenerTexto(txtEstado),
                obtenerTexto(txtCp),
                chkEstadoActivo.isSelected()
        );
    }

    private String obtenerTexto(TextField campo) {

        String texto = campo.getText();

        if (texto == null || texto.isBlank()) {
            return null;
        }

        return texto.trim();
    }

    // CARGAR DATOS DEL CLIENTE

    private void cargarFormulario(Cliente cliente) {

        clienteSeleccionado = cliente;

        txtNombre.setText(cliente.getNombre());
        txtRfc.setText(cliente.getRfc());
        txtTelefono.setText(cliente.getTelefono());
        txtEmail.setText(cliente.getEmail());
        txtCalle.setText(cliente.getCalle());
        txtNumExt.setText(cliente.getNum_ext());
        txtColonia.setText(cliente.getColonia());
        txtCiudad.setText(cliente.getCiudad());
        txtEstado.setText(cliente.getEstado());
        txtCp.setText(cliente.getCp());

        chkEstadoActivo.setSelected(
                Boolean.TRUE.equals(cliente.getEstadoActivo())
        );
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