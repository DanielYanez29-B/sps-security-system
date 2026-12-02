
package com.sps.security.controller;

import com.sps.security.model.operative.Guardia;
import com.sps.security.service.GuardiaService;
import com.sps.security.service.access_service.AuthService;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.layout.StackPane;

import java.time.LocalDate;
import java.util.List;

public class GestionGuardiasController {

    @FXML
    private TableView<Guardia> tablaGuardias;

    @FXML
    private TableColumn<Guardia, String> columnaId;

    @FXML
    private TableColumn<Guardia, String> columnaNombre;

    @FXML
    private TableColumn<Guardia, String> columnaRfc;

    @FXML
    private TableColumn<Guardia, String> columnaFecha;

    @FXML
    private TableColumn<Guardia, String> columnaEstado;

    @FXML
    private TableColumn<Guardia, Void> columnaAcciones;

    @FXML
    private TextField campoIdUsuario;

    @FXML
    private TextField campoNombres;

    @FXML
    private TextField campoApellidoPaterno;

    @FXML
    private TextField campoApellidoMaterno;

    @FXML
    private TextField campoRfc;

    @FXML
    private DatePicker campoFechaIngreso;

    @FXML
    private Button botonGuardar;
    @FXML
    private StackPane modalFormulario;
    @FXML
    private Label lblModalTitulo;
    @FXML private Button btnNuevoGuardia;
    @FXML private Button btnActivarGuardia;
    @FXML private Button btnDesactivarGuardia;

    private final GuardiaService guardiaService =
            new GuardiaService();

    private Guardia guardiaSeleccionado;

    @FXML
    public void initialize() {
        boolean puedeGestionar = AuthService.tienePermiso("GUARDIA_GESTION");
        configurarVisible(btnNuevoGuardia, puedeGestionar);
        configurarVisible(botonGuardar, puedeGestionar);
        configurarVisible(btnActivarGuardia, puedeGestionar);
        configurarVisible(btnDesactivarGuardia, puedeGestionar);

        columnaId.setCellValueFactory(data ->
                new SimpleStringProperty(
                        String.valueOf(
                                data.getValue().getIdGuardia()
                        )
                )
        );

        columnaNombre.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().toString()
                )
        );

        columnaRfc.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getRfc() == null
                                ? "Sin RFC"
                                : data.getValue().getRfc()
                )
        );

        columnaFecha.setCellValueFactory(data -> {
            LocalDate fecha =
                    data.getValue().getFechaIngreso();

            return new SimpleStringProperty(
                    fecha == null ? "" : fecha.toString()
            );
        });

        columnaEstado.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().isEstatusActivo()
                                ? "Activo"
                                : "Inactivo"
                )
        );
        configurarColumnaAcciones(puedeGestionar);

        tablaGuardias.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, anterior, actual) -> {
                    if (actual != null) {
                        seleccionarGuardia(actual);
                    }
                });
        tablaGuardias.setOnMouseClicked(event -> {
            if (puedeGestionar && event.getClickCount() == 2 && tablaGuardias.getSelectionModel().getSelectedItem() != null) {
                lblModalTitulo.setText("Editar Guardia");
                botonGuardar.setText("Actualizar guardia");
                mostrarFormulario();
            }
        });

        cargarGuardias();
    }

    private void configurarColumnaAcciones(boolean puedeGestionar) {
        columnaAcciones.setCellFactory(column -> new javafx.scene.control.TableCell<>() {
            private final Button btnEditar = new Button("✎");

            {
                btnEditar.getStyleClass().add("table-action-btn");
                btnEditar.setTooltip(new Tooltip("Editar guardia"));
                btnEditar.setOnAction(event -> {
                    Guardia guardia = getTableRow().getItem();
                    if (guardia == null) return;
                    tablaGuardias.getSelectionModel().select(guardia);
                    seleccionarGuardia(guardia);
                    lblModalTitulo.setText("Editar Guardia");
                    botonGuardar.setText("Actualizar guardia");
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
    public void abrirFormularioNuevo() {
        if (!AuthService.tienePermiso("GUARDIA_GESTION")) return;
        limpiarFormulario();
        lblModalTitulo.setText("Nuevo Guardia");
        botonGuardar.setText("Guardar");
        mostrarFormulario();
    }

    @FXML
    public void mostrarFormulario() {
        if (!AuthService.tienePermiso("GUARDIA_GESTION")) return;
        modalFormulario.setVisible(true);
        modalFormulario.setManaged(true);
    }

    @FXML
    public void ocultarFormulario() {
        modalFormulario.setVisible(false);
        modalFormulario.setManaged(false);
    }

    @FXML
    private void guardarGuardia() {
        if (!AuthService.tienePermiso("GUARDIA_GESTION")) return;

        try {
            Integer idUsuario =
                    convertirIdUsuario(campoIdUsuario.getText());

            String nombres = campoNombres.getText();
            String apellidoPaterno =
                    campoApellidoPaterno.getText();
            String apellidoMaterno =
                    campoApellidoMaterno.getText();
            String rfc = campoRfc.getText();
            LocalDate fecha = campoFechaIngreso.getValue();

            if (guardiaSeleccionado == null) {

                guardiaService.registrarGuardia(
                        idUsuario,
                        nombres,
                        apellidoPaterno,
                        apellidoMaterno,
                        rfc,
                        fecha
                );

                mostrarMensaje(
                        Alert.AlertType.INFORMATION,
                        "Registro exitoso",
                        "El guardia se registró correctamente."
                );

            } else {

                guardiaService.actualizarGuardia(
                        guardiaSeleccionado.getIdGuardia(),
                        idUsuario,
                        nombres,
                        apellidoPaterno,
                        apellidoMaterno,
                        rfc,
                        fecha
                );

                mostrarMensaje(
                        Alert.AlertType.INFORMATION,
                        "Actualización exitosa",
                        "El guardia se actualizó correctamente."
                );
            }

            cargarGuardias();
            limpiarFormulario();
            ocultarFormulario();

        } catch (IllegalArgumentException |
                 IllegalStateException e) {

            mostrarMensaje(
                    Alert.AlertType.ERROR,
                    "No se pudo guardar",
                    e.getMessage()
            );
        }
    }

    @FXML
    private void activarGuardia() {
        if (!AuthService.tienePermiso("GUARDIA_GESTION")) return;

        if (guardiaSeleccionado == null) {
            mostrarMensaje(
                    Alert.AlertType.WARNING,
                    "Selección requerida",
                    "Selecciona un guardia de la tabla."
            );
            return;
        }

        try {

            guardiaService.activarGuardia(
                    guardiaSeleccionado.getIdGuardia()
            );

            cargarGuardias();
            limpiarFormulario();
            ocultarFormulario();

            mostrarMensaje(
                    Alert.AlertType.INFORMATION,
                    "Guardia activado",
                    "El guardia se activó correctamente."
            );

        } catch (IllegalArgumentException |
                 IllegalStateException e) {

            mostrarMensaje(
                    Alert.AlertType.ERROR,
                    "Error",
                    e.getMessage()
            );
        }
    }

    @FXML
    private void desactivarGuardia() {
        if (!AuthService.tienePermiso("GUARDIA_GESTION")) return;

        if (guardiaSeleccionado == null) {
            mostrarMensaje(
                    Alert.AlertType.WARNING,
                    "Selección requerida",
                    "Selecciona un guardia de la tabla."
            );
            return;
        }

        try {

            guardiaService.desactivarGuardia(
                    guardiaSeleccionado.getIdGuardia()
            );

            cargarGuardias();
            limpiarFormulario();
            ocultarFormulario();

            mostrarMensaje(
                    Alert.AlertType.INFORMATION,
                    "Guardia desactivado",
                    "El guardia se desactivó correctamente."
            );

        } catch (IllegalArgumentException |
                 IllegalStateException e) {

            mostrarMensaje(
                    Alert.AlertType.ERROR,
                    "Error",
                    e.getMessage()
            );
        }
    }

    @FXML
    private void nuevoGuardia() {
        limpiarFormulario();
    }

    @FXML
    private void actualizarTabla() {
        cargarGuardias();
        limpiarFormulario();
    }

    private void seleccionarGuardia(Guardia guardia) {

        guardiaSeleccionado = guardia;

        campoIdUsuario.setText(
                guardia.getIdUsuario() == null
                        ? ""
                        : String.valueOf(guardia.getIdUsuario())
        );

        campoNombres.setText(guardia.getNombres());

        campoApellidoPaterno.setText(
                guardia.getApellidoPaterno()
        );

        campoApellidoMaterno.setText(
                guardia.getApellidoMaterno() == null
                        ? ""
                        : guardia.getApellidoMaterno()
        );

        campoRfc.setText(
                guardia.getRfc() == null
                        ? ""
                        : guardia.getRfc()
        );

        campoFechaIngreso.setValue(
                guardia.getFechaIngreso()
        );

        botonGuardar.setText("Actualizar guardia");
    }

    private void cargarGuardias() {

        try {

            List<Guardia> guardias =
                    guardiaService.listarGuardias();

            tablaGuardias.getItems().setAll(guardias);

        } catch (RuntimeException e) {

            mostrarMensaje(
                    Alert.AlertType.ERROR,
                    "Error al consultar guardias",
                    e.getMessage()
            );
        }
    }

    private void limpiarFormulario() {

        tablaGuardias.getSelectionModel().clearSelection();

        guardiaSeleccionado = null;

        campoIdUsuario.clear();
        campoNombres.clear();
        campoApellidoPaterno.clear();
        campoApellidoMaterno.clear();
        campoRfc.clear();
        campoFechaIngreso.setValue(null);

        botonGuardar.setText("Registrar guardia");
    }

    private Integer convertirIdUsuario(String texto) {

        if (texto == null || texto.isBlank()) {
            return null;
        }

        try {

            int id = Integer.parseInt(texto.trim());

            if (id <= 0) {
                throw new NumberFormatException();
            }

            return id;

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "El ID de usuario debe ser un número positivo."
            );
        }
    }

    private void mostrarMensaje(
            Alert.AlertType tipo,
            String titulo,
            String mensaje) {

        Alert alerta = new Alert(tipo);

        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);

        alerta.showAndWait();
    }

    private void configurarVisible(Button button, boolean visible) {
        button.setVisible(visible);
        button.setManaged(visible);
    }
}
