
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

public class GestionClientesController {

    private final ClienteService clienteService = new ClienteService();

    private Cliente clienteSeleccionado;

    // Tabla
    @FXML
    private TableView<Cliente> tblClientes;

    @FXML
    private TableColumn<Cliente, Integer> colId;

    @FXML
    private TableColumn<Cliente, String> colNombre;

    @FXML
    private TableColumn<Cliente, String> colRfc;

    @FXML
    private TableColumn<Cliente, String> colTelefono;

    @FXML
    private TableColumn<Cliente, String> colEmail;

    @FXML
    private TableColumn<Cliente, String> colCiudad;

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
    @FXML private StackPane modalFormulario;
    @FXML private Label lblModalTitulo;
    @FXML private Button btnGuardar;
    @FXML private Button btnActualizar;
    @FXML private Button btnEliminar;
    @FXML private Button btnNuevo;

    @FXML
    public void initialize() {
        boolean puedeGestionar = AuthService.tienePermiso("CLIENTE_GESTION");
        btnNuevo.setVisible(puedeGestionar);
        btnNuevo.setManaged(puedeGestionar);
        configurarVisible(btnGuardar, puedeGestionar);
        configurarVisible(btnActualizar, puedeGestionar);
        configurarVisible(btnEliminar, puedeGestionar);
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
            if (puedeGestionar && event.getClickCount() == 2
                    && tblClientes.getSelectionModel().getSelectedItem() != null) {
                abrirFormularioEdicion();
            }
        });
    }

    @FXML
    public void abrirFormularioNuevo() {
        if (!AuthService.tienePermiso("CLIENTE_GESTION")) return;
        handleLimpiar();
        lblModalTitulo.setText("Nuevo Cliente");
        configurarBotonesFormulario(true);
        mostrarFormulario();
    }

    private void abrirFormularioEdicion() {
        if (!AuthService.tienePermiso("CLIENTE_GESTION")) return;
        lblModalTitulo.setText("Editar Cliente");
        configurarBotonesFormulario(false);
        mostrarFormulario();
    }

    private void configurarBotonesFormulario(boolean nuevo) {
        configurarVisible(btnGuardar, nuevo);
        configurarVisible(btnActualizar, !nuevo);
        configurarVisible(btnEliminar, !nuevo);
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
    }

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
    }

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

            cargarClientes();
            handleLimpiar();
            ocultarFormulario();

        } catch (Exception e) {
            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error al guardar",
                    e.getMessage()
            );
        }
    }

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

            cargarClientes();
            handleLimpiar();
            ocultarFormulario();

        } catch (Exception e) {
            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error al actualizar",
                    e.getMessage()
            );
        }
    }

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

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);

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

                cargarClientes();
                handleLimpiar();
                ocultarFormulario();

            } catch (Exception e) {
                mostrarAlerta(
                        Alert.AlertType.ERROR,
                        "Error al eliminar",
                        e.getMessage()
                );
            }
        }
    }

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

        clienteSeleccionado = null;

        tblClientes.getSelectionModel().clearSelection();
    }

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
                obtenerTexto(txtCp)
        );
    }

    private String obtenerTexto(TextField campo) {
        String texto = campo.getText().trim();
        return texto.isEmpty() ? null : texto;
    }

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
    }

    private void mostrarAlerta(
            Alert.AlertType tipo,
            String titulo,
            String mensaje
    ) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(
                mensaje == null ? "Ha ocurrido un error." : mensaje
        );
        alerta.showAndWait();
    }
}
