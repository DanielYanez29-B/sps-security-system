
package com.sps.security.controller;

import com.sps.security.dao.impl.GuardiaDAOImpl;
import com.sps.security.dao.impl.JornadaDAOImpl;
import com.sps.security.dao.impl.ServicioDAOImpl;
import com.sps.security.model.operative.Asignacion;
import com.sps.security.model.operative.Guardia;
import com.sps.security.model.operative.Jornada;
import com.sps.security.model.operative.Servicio;
import com.sps.security.model.users.Usuario;
import com.sps.security.service.AsignacionService;
import com.sps.security.service.access_service.AuthService;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TableCell;
import javafx.scene.control.Tooltip;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import java.io.IOException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class GestionAsignacionesController {

    @FXML
    private ComboBox<Opcion> campoIdGuardia;

    @FXML
    private ComboBox<Opcion> campoIdServicio;

    @FXML
    private ComboBox<Opcion> campoIdJornada;

    @FXML
    private DatePicker campoFechaAsignacion;

    @FXML
    private DatePicker filtroFecha;

    @FXML
    private TableView<Asignacion> tablaAsignaciones;

    @FXML
    private TableColumn<Asignacion, String> columnaId;

    @FXML
    private TableColumn<Asignacion, String> columnaGuardia;

    @FXML
    private TableColumn<Asignacion, String> columnaServicio;

    @FXML
    private TableColumn<Asignacion, String> columnaJornada;

    @FXML
    private TableColumn<Asignacion, String> columnaFecha;

    @FXML
    private TableColumn<Asignacion, Void> columnaAcciones;

    @FXML
    private Button botonGuardar;
    @FXML private StackPane modalFormulario;
    @FXML private Label lblModalTitulo;
    @FXML private Button btnNuevaAsignacion;
    @FXML private Button btnEliminarAsignacion;
    @FXML private VBox contenedorTabla;

    private final AsignacionService asignacionService =
            new AsignacionService();

    private final GuardiaDAOImpl guardiaDAO = new GuardiaDAOImpl();
    private final ServicioDAOImpl servicioDAO = new ServicioDAOImpl();
    private final JornadaDAOImpl jornadaDAO = new JornadaDAOImpl();
    private final Map<Integer, String> nombresGuardias = new HashMap<>();
    private final Map<Integer, String> nombresServicios = new HashMap<>();
    private final Map<Integer, String> nombresJornadas = new HashMap<>();

    private final List<Asignacion> todasLasAsignaciones =
            new ArrayList<>();

    private Asignacion asignacionSeleccionada;
    private boolean puedeVerTodas;
    private boolean puedeVerPropias;
    private boolean puedeGestionar;
    private Integer idGuardiaPropio;

    private record Opcion(
            Integer id,
            String descripcion) {

        @Override
        public String toString() {
            return descripcion;
        }
    }

    @FXML
    public void initialize() {
        puedeVerTodas = AuthService.tienePermiso("ASIGNACION_VER");
        puedeVerPropias = AuthService.tienePermiso("ASIGNACION_PROPIA_VER");
        puedeGestionar = AuthService.tienePermiso("ASIGNACION_GESTION");
        configurarVisible(btnNuevaAsignacion, puedeGestionar);
        configurarVisible(botonGuardar, puedeGestionar);
        configurarVisible(btnEliminarAsignacion, puedeGestionar);
        configurarVisible(contenedorTabla, puedeVerTodas || puedeVerPropias);
        if (!puedeVerTodas && puedeVerPropias) {
            Usuario usuario = AuthService.getCurrentUser();
            if (usuario != null) {
                idGuardiaPropio = new GuardiaDAOImpl()
                        .obtenerPorIdUsuario(usuario.getIdUsuario())
                        .map(Guardia::getIdGuardia)
                        .orElse(null);
            }
        }

        columnaId.setCellValueFactory(data ->
                new SimpleStringProperty(
                        String.valueOf(
                                data.getValue()
                                        .getIdAsignacion()
                        )
                )
        );

        columnaGuardia.setCellValueFactory(data ->
                new SimpleStringProperty(
                        nombresGuardias.getOrDefault(
                                data.getValue().getIdGuardia(),
                                "Guardia no disponible"
                        )
                )
        );

        columnaServicio.setCellValueFactory(data ->
                new SimpleStringProperty(
                        nombresServicios.getOrDefault(
                                data.getValue().getIdServicio(),
                                "Servicio no disponible"
                        )
                )
        );

        columnaJornada.setCellValueFactory(data ->
                new SimpleStringProperty(
                        nombresJornadas.getOrDefault(
                                data.getValue().getIdJornada(),
                                "Jornada no disponible"
                        )
                )
        );

        columnaFecha.setCellValueFactory(data -> {

            LocalDate fecha =
                    data.getValue()
                            .getFechaAsignacion();

            return new SimpleStringProperty(
                    fecha == null
                            ? ""
                            : fecha.toString()
            );
        });

        columnaAcciones.setCellFactory(column -> new TableCell<>() {
            private final Button btnEditar = new Button("✎");

            {
                btnEditar.getStyleClass().add("table-action-btn");
                btnEditar.setTooltip(new Tooltip("Editar asignación"));
                btnEditar.setOnAction(event -> {
                    Asignacion asignacion = getTableRow().getItem();
                    if (asignacion == null) return;
                    tablaAsignaciones.getSelectionModel().select(asignacion);
                    seleccionarAsignacion(asignacion);
                    lblModalTitulo.setText("Editar Asignación");
                    botonGuardar.setText("Actualizar asignación");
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

        tablaAsignaciones.getSelectionModel()
                .selectedItemProperty()
                .addListener(
                        (observable, anterior, actual) -> {

                            if (actual != null) {
                                seleccionarAsignacion(actual);
                            }
                        }
                );

        filtroFecha.valueProperty()
                .addListener(
                        (observable, anterior, actual) ->
                                aplicarFiltro()
                );

        campoFechaAsignacion.setValue(
                LocalDate.now()
        );

        cargarDatos();

        tablaAsignaciones.setOnMouseClicked(event -> {
            if (puedeGestionar && event.getClickCount() == 2 && tablaAsignaciones.getSelectionModel().getSelectedItem() != null) {
                lblModalTitulo.setText("Editar Asignación");
                botonGuardar.setText("Actualizar asignación");
                mostrarFormulario();
            }
        });
    }

    @FXML
    public void abrirFormularioNuevo() {
        if (!puedeGestionar) return;
        limpiarFormulario();
        lblModalTitulo.setText("Nueva Asignación");
        botonGuardar.setText("Guardar");
        mostrarFormulario();
    }

    @FXML
    public void mostrarFormulario() {
        if (!puedeGestionar) return;
        modalFormulario.setVisible(true);
        modalFormulario.setManaged(true);
    }

    @FXML
    public void ocultarFormulario() {
        modalFormulario.setVisible(false);
        modalFormulario.setManaged(false);
    }

    @FXML
    private void abrirGestionJornadas() {
        // Ajusta la ruta al archivo FXML real de tus jornadas
        abrirVentanaModal(
                "/com/sps/security/jornadas-view.fxml",
                "Administrar Jornadas"
        );
    }

    @FXML
    private void abrirGestionUsuarios() {
        // Ajusta la ruta al archivo FXML real de tus usuarios/guardias
        abrirVentanaModal(
                "/com/sps/security/usuarios-view.fxml",
                "Administrar Usuarios"
        );
    }

    private void abrirVentanaModal(String rutaFxml, String titulo) {
        try {
            // Guardamos las selecciones actuales para no perderlas al recargar
            Opcion guardiaPrevio = campoIdGuardia.getValue();
            Opcion servicioPrevio = campoIdServicio.getValue();
            Opcion jornadaPrevia = campoIdJornada.getValue();

            FXMLLoader loader = new FXMLLoader(getClass().getResource(rutaFxml));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle(titulo);
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tablaAsignaciones.getScene().getWindow());

            // Espera hasta que el usuario cierre la ventana secundaria
            stage.showAndWait();

            // Recarga los ComboBox con los nuevos registros creados
            cargarOpciones();

            // Restaura las selecciones que el usuario ya tenía elegidas
            if (guardiaPrevio != null) seleccionarOpcion(campoIdGuardia, guardiaPrevio.id());
            if (servicioPrevio != null) seleccionarOpcion(campoIdServicio, servicioPrevio.id());
            if (jornadaPrevia != null) seleccionarOpcion(campoIdJornada, jornadaPrevia.id());

        } catch (IOException e) {
            mostrarMensaje(
                    Alert.AlertType.ERROR,
                    "Error de navegación",
                    "No se pudo abrir la ventana: " + titulo + "\n" + e.getMessage()
            );
        }
    }

    private void cargarDatos() {

        try {
            cargarNombresCatalogos();
            cargarOpciones();
            cargarAsignaciones();

        } catch (RuntimeException e) {

            mostrarMensaje(
                    Alert.AlertType.ERROR,
                    "Error al cargar datos",
                    e.getMessage()
            );
        }
    }

    private void cargarNombresCatalogos() {
        nombresGuardias.clear();
        guardiaDAO.obtenerTodos().forEach(guardia ->
                nombresGuardias.put(guardia.getIdGuardia(), guardia.toString()));

        nombresServicios.clear();
        servicioDAO.obtenerTodos().forEach(servicio ->
                nombresServicios.put(
                        servicio.getIdServicio(),
                        servicio.getNombreServicio()));

        nombresJornadas.clear();
        jornadaDAO.obtenerTodos().forEach(jornada ->
                nombresJornadas.put(jornada.getIdJornada(), jornada.getNombre()));
    }

    private void cargarOpciones() {

        List<Opcion> guardias =
                asignacionService.listarGuardiasActivos()
                        .stream()
                        .map(this::crearOpcionGuardia)
                        .toList();

        List<Opcion> servicios =
                asignacionService.listarServiciosActivos()
                        .stream()
                        .map(this::crearOpcionServicio)
                        .toList();

        List<Opcion> jornadas =
                asignacionService.listarJornadasActivas()
                        .stream()
                        .map(this::crearOpcionJornada)
                        .toList();

        campoIdGuardia.getItems().setAll(guardias);
        campoIdServicio.getItems().setAll(servicios);
        campoIdJornada.getItems().setAll(jornadas);
    }

    private Opcion crearOpcionGuardia(
            Guardia guardia) {

        return new Opcion(
                guardia.getIdGuardia(),
                guardia.toString()
                        + " (#"
                        + guardia.getIdGuardia()
                        + ")"
        );
    }

    private Opcion crearOpcionServicio(
            Servicio servicio) {

        return new Opcion(
                servicio.getIdServicio(),
                servicio.getNombreServicio()
                        + " (#"
                        + servicio.getIdServicio()
                        + ")"
        );
    }

    private Opcion crearOpcionJornada(
            Jornada jornada) {

        return new Opcion(
                jornada.getIdJornada(),
                jornada.getNombre()
                        + " (#"
                        + jornada.getIdJornada()
                        + ")"
        );
    }

    @FXML
    private void guardarAsignacion() {
        if (!puedeGestionar) return;

        try {

            Integer idGuardia =
                    obtenerIdSeleccionado(
                            campoIdGuardia,
                            "guardia"
                    );

            Integer idServicio =
                    obtenerIdSeleccionado(
                            campoIdServicio,
                            "servicio"
                    );

            Integer idJornada =
                    obtenerIdSeleccionado(
                            campoIdJornada,
                            "jornada"
                    );

            LocalDate fecha =
                    campoFechaAsignacion.getValue();

            if (fecha == null) {
                throw new IllegalArgumentException(
                        "Debes seleccionar una fecha."
                );
            }

            if (asignacionSeleccionada == null) {

                asignacionService.registrarAsignacion(
                        idGuardia,
                        idServicio,
                        idJornada,
                        fecha
                );

                mostrarMensaje(
                        Alert.AlertType.INFORMATION,
                        "Registro exitoso",
                        "La asignación se registró correctamente."
                );

            } else {

                asignacionService.actualizarAsignacion(
                        asignacionSeleccionada.getIdAsignacion(),
                        idGuardia,
                        idServicio,
                        idJornada,
                        fecha
                );

                mostrarMensaje(
                        Alert.AlertType.INFORMATION,
                        "Actualización exitosa",
                        "La asignación se actualizó correctamente."
                );
            }

            limpiarFormulario();
            cargarAsignaciones();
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

    private Integer obtenerIdSeleccionado(
            ComboBox<Opcion> combo,
            String nombreCampo) {

        Opcion opcion =
                combo.getValue();

        if (opcion == null) {
            throw new IllegalArgumentException(
                    "Debes seleccionar un "
                            + nombreCampo + "."
            );
        }

        return opcion.id();
    }

    @FXML
    private void eliminarAsignacion() {
        if (!puedeGestionar) return;

        if (asignacionSeleccionada == null) {

            mostrarMensaje(
                    Alert.AlertType.WARNING,
                    "Selección requerida",
                    "Selecciona una asignación de la tabla."
            );

            return;
        }

        Alert confirmacion =
                new Alert(
                        Alert.AlertType.CONFIRMATION
                );

        confirmacion.setTitle(
                "Confirmar eliminación"
        );

        confirmacion.setHeaderText(
                "¿Deseas eliminar esta asignación?"
        );

        confirmacion.setContentText(
                "Esta acción eliminará el registro "
                        + "de la base de datos."
        );

        Optional<ButtonType> respuesta =
                confirmacion.showAndWait();

        if (respuesta.isEmpty()
                || respuesta.get() != ButtonType.OK) {

            return;
        }

        try {

            asignacionService.eliminarAsignacion(
                    asignacionSeleccionada.getIdAsignacion()
            );

            limpiarFormulario();
            cargarAsignaciones();
            ocultarFormulario();

            mostrarMensaje(
                    Alert.AlertType.INFORMATION,
                    "Asignación eliminada",
                    "La asignación se eliminó correctamente."
            );

        } catch (IllegalArgumentException |
                 IllegalStateException e) {

            mostrarMensaje(
                    Alert.AlertType.ERROR,
                    "Error al eliminar",
                    e.getMessage()
            );
        }
    }

    @FXML
    private void nuevaAsignacion() {
        limpiarFormulario();
    }

    @FXML
    private void actualizarTabla() {
        limpiarFormulario();
        cargarDatos();
    }

    @FXML
    private void limpiarFiltro() {
        filtroFecha.setValue(null);
    }

    private void seleccionarAsignacion(
            Asignacion asignacion) {

        asignacionSeleccionada = asignacion;

        seleccionarOpcion(
                campoIdGuardia,
                asignacion.getIdGuardia()
        );

        seleccionarOpcion(
                campoIdServicio,
                asignacion.getIdServicio()
        );

        seleccionarOpcion(
                campoIdJornada,
                asignacion.getIdJornada()
        );

        campoFechaAsignacion.setValue(
                asignacion.getFechaAsignacion()
        );

        botonGuardar.setText(
                "Actualizar asignación"
        );
    }

    private void seleccionarOpcion(
            ComboBox<Opcion> combo,
            Integer id) {

        combo.getItems()
                .stream()
                .filter(opcion ->
                        opcion.id().equals(id)
                )
                .findFirst()
                .ifPresentOrElse(
                        combo::setValue,
                        () -> combo.setValue(null)
                );
    }

    private void cargarAsignaciones() {

        try {

            List<Asignacion> asignaciones = asignacionService.listarAsignaciones()
                    .stream()
                    .filter(asignacion -> puedeVerTodas
                            || (puedeVerPropias && idGuardiaPropio != null
                            && idGuardiaPropio.equals(asignacion.getIdGuardia())))
                    .toList();

            todasLasAsignaciones.clear();
            todasLasAsignaciones.addAll(
                    asignaciones
            );

            aplicarFiltro();

        } catch (RuntimeException e) {

            mostrarMensaje(
                    Alert.AlertType.ERROR,
                    "Error al consultar asignaciones",
                    e.getMessage()
            );
        }
    }

    private void aplicarFiltro() {

        LocalDate fecha =
                filtroFecha.getValue();

        List<Asignacion> resultado =
                todasLasAsignaciones
                        .stream()
                        .filter(asignacion ->
                                fecha == null
                                        || fecha.equals(
                                        asignacion.getFechaAsignacion()
                                )
                        )
                        .toList();

        tablaAsignaciones.getItems()
                .setAll(resultado);

        if (asignacionSeleccionada != null
                && !resultado.contains(
                asignacionSeleccionada
        )) {

            limpiarFormulario();
        }
    }

    private void limpiarFormulario() {

        tablaAsignaciones.getSelectionModel()
                .clearSelection();

        asignacionSeleccionada = null;

        campoIdGuardia.setValue(null);
        campoIdServicio.setValue(null);
        campoIdJornada.setValue(null);

        campoFechaAsignacion.setValue(
                LocalDate.now()
        );

        botonGuardar.setText(
                "Registrar asignación"
        );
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

    private void configurarVisible(javafx.scene.Node node, boolean visible) {
        node.setVisible(visible);
        node.setManaged(visible);
    }
}
