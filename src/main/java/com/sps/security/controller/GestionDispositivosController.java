package com.sps.security.controller;

import com.sps.security.dao.impl.ServicioDAOImpl;
import com.sps.security.model.operative.Servicio;
import com.sps.security.model.telemetry.Dispositivo;
import com.sps.security.service.DispositivoService;
import com.sps.security.service.SimuladorAlarmaService;
import com.sps.security.service.access_service.AuthService;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import java.time.LocalDate;

public class GestionDispositivosController {
    @FXML private TableView<Dispositivo> tablaDispositivos;
    @FXML private TableColumn<Dispositivo,String> columnaId, columnaSerie, columnaMac, columnaIp, columnaEstado;
    @FXML private TableColumn<Dispositivo,Void> columnaAcciones;
    @FXML private ComboBox<Servicio> campoServicio;
    @FXML private TextField campoSerie, campoMac, campoIp, campoFabricante;
    @FXML private DatePicker campoFecha;
    @FXML private Button botonGuardar;
    @FXML private StackPane modalFormulario;
    @FXML private Label lblModalTitulo;
    @FXML private Button btnNuevoDispositivo;
    @FXML private Button btnDesactivarDispositivo;
    @FXML private Button btnIniciarSimulador;
    @FXML private Button btnDetenerSimulador;
    @FXML private VBox campoServicioContenedor;
    @FXML private VBox campoSerieContenedor;
    @FXML private VBox campoMacContenedor;
    @FXML private VBox campoIpContenedor;
    @FXML private VBox campoFabricanteContenedor;
    @FXML private VBox campoFechaContenedor;
    private final DispositivoService service = new DispositivoService();
    private final SimuladorAlarmaService simulador = new SimuladorAlarmaService();
    private final ServicioDAOImpl servicioDAO = new ServicioDAOImpl();
    private Dispositivo seleccionado;

    @FXML public void initialize() {
        boolean puedeGestionar = AuthService.tienePermiso("DISPOSITIVO_GESTION");
        boolean puedeConfigurar = AuthService.tienePermiso("DISPOSITIVO_CONFIG");
        configurarVisible(btnNuevoDispositivo, puedeGestionar);
        configurarVisible(btnDesactivarDispositivo, puedeGestionar);
        configurarVisible(botonGuardar, puedeGestionar || puedeConfigurar);
        configurarVisible(btnIniciarSimulador, AuthService.tienePermiso("ALARMA_SIMULAR"));
        configurarVisible(btnDetenerSimulador, AuthService.tienePermiso("ALARMA_SIMULAR"));
        configurarVisible(campoServicioContenedor, puedeGestionar);
        configurarVisible(campoSerieContenedor, puedeGestionar);
        configurarVisible(campoFabricanteContenedor, puedeGestionar);
        configurarVisible(campoFechaContenedor, puedeGestionar);
        columnaId.setCellValueFactory(c -> text(c.getValue().getIdDispositivo()));
        columnaSerie.setCellValueFactory(c -> text(c.getValue().getNumSerie()));
        columnaMac.setCellValueFactory(c -> text(c.getValue().getMacAddress()));
        columnaIp.setCellValueFactory(c -> text(c.getValue().getIpAsignada()));
        columnaEstado.setCellValueFactory(c -> text(Boolean.TRUE.equals(c.getValue().getEstadoActividad()) ? "ACTIVO" : "INACTIVO"));
        columnaAcciones.setCellFactory(column -> new TableCell<>() {
            private final Button btnEditar = new Button("✎");

            {
                btnEditar.getStyleClass().add("table-action-btn");
                btnEditar.setTooltip(new Tooltip("Editar dispositivo"));
                btnEditar.setOnAction(event -> {
                    Dispositivo dispositivo = getTableRow().getItem();
                    if (dispositivo == null) return;
                    tablaDispositivos.getSelectionModel().select(dispositivo);
                    seleccionar(dispositivo);
                    lblModalTitulo.setText("Editar Dispositivo");
                    mostrarFormulario();
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty || !(puedeGestionar || puedeConfigurar) ? null : btnEditar);
                setAlignment(javafx.geometry.Pos.CENTER);
            }
        });
        campoServicio.setCellFactory(v -> new ListCell<>() { @Override protected void updateItem(Servicio s, boolean empty) { super.updateItem(s,empty); setText(empty || s==null ? null : s.getNombreServicio()+" (#"+s.getIdServicio()+")"); }});
        tablaDispositivos.getSelectionModel().selectedItemProperty().addListener((o,old,value) -> seleccionar(value));
        tablaDispositivos.setOnMouseClicked(event -> {
            if ((puedeGestionar || puedeConfigurar) && event.getClickCount() == 2 && tablaDispositivos.getSelectionModel().getSelectedItem() != null) {
                lblModalTitulo.setText("Editar Dispositivo");
                mostrarFormulario();
            }
        });
        cargar();
    }

    @FXML
    public void abrirFormularioNuevo() {
        if (!AuthService.tienePermiso("DISPOSITIVO_GESTION")) return;
        limpiar();
        lblModalTitulo.setText("Nuevo Dispositivo");
        mostrarFormulario();
    }

    @FXML
    public void mostrarFormulario() {
        if (!AuthService.tienePermiso("DISPOSITIVO_GESTION")
                && !AuthService.tienePermiso("DISPOSITIVO_CONFIG")) return;
        modalFormulario.setVisible(true);
        modalFormulario.setManaged(true);
    }

    @FXML
    public void ocultarFormulario() {
        modalFormulario.setVisible(false);
        modalFormulario.setManaged(false);
    }
    @FXML private void guardar() {
        if (!AuthService.tienePermiso("DISPOSITIVO_GESTION")
                && !AuthService.tienePermiso("DISPOSITIVO_CONFIG")) return;
        if (seleccionado == null
                && !AuthService.tienePermiso("DISPOSITIVO_GESTION")) return;
        try {
            if (AuthService.tienePermiso("DISPOSITIVO_GESTION")
                    && campoServicio.getValue() == null) {
                throw new IllegalArgumentException("Debes seleccionar un servicio.");
            }
            Dispositivo d = seleccionado == null ? new Dispositivo(null, campoServicio.getValue().getIdServicio(), campoSerie.getText(), campoMac.getText(), campoIp.getText(), campoFabricante.getText(), campoFecha.getValue(), true) : seleccionado;
            if (seleccionado != null) {
                if (AuthService.tienePermiso("DISPOSITIVO_GESTION")) {
                    d.setIdServicio(campoServicio.getValue().getIdServicio());
                    d.setNumSerie(campoSerie.getText());
                    d.setFabricante(campoFabricante.getText());
                    d.setFechaInstalacion(campoFecha.getValue());
                }
                d.setMacAddress(campoMac.getText());
                d.setIpAsignada(campoIp.getText());
                service.actualizar(d);
            }
            else service.registrar(d);
            limpiar(); cargarTabla(); mensaje(Alert.AlertType.INFORMATION,"Dispositivo guardado correctamente.");
            ocultarFormulario();
        } catch (RuntimeException e) { mensaje(Alert.AlertType.ERROR,e.getMessage()); }
    }
    @FXML private void desactivar() { if (!AuthService.tienePermiso("DISPOSITIVO_GESTION")) return; if (seleccionado == null) { mensaje(Alert.AlertType.WARNING,"Selecciona un dispositivo."); return; } try { service.desactivar(seleccionado.getIdDispositivo()); cargarTabla(); limpiar(); ocultarFormulario(); } catch(RuntimeException e){mensaje(Alert.AlertType.ERROR,e.getMessage());} }
    @FXML private void nuevo() { limpiar(); }
    @FXML private void actualizar() { cargar(); }
    @FXML private void iniciarSimulador() {
        if (!AuthService.tienePermiso("ALARMA_SIMULAR")) return;
        try {
            simulador.iniciar(10);
            mensaje(Alert.AlertType.INFORMATION,
                    "Simulador iniciado: genera alarmas cada 10 segundos.");
        } catch (RuntimeException e) {
            mensaje(Alert.AlertType.ERROR, e.getMessage());
        }
    }
    @FXML private void detenerSimulador() {
        if (!AuthService.tienePermiso("ALARMA_SIMULAR")) return;
        simulador.detener();
        mensaje(Alert.AlertType.INFORMATION, "Simulador detenido.");
    }
    private void cargar() { campoServicio.getItems().setAll(servicioDAO.obtenerServiciosActivos()); cargarTabla(); }
    private void cargarTabla() { tablaDispositivos.getItems().setAll(new com.sps.security.dao.impl.DispositivoDAOImpl().obtenerTodos()); }
    private void seleccionar(Dispositivo d) { seleccionado=d; if(d==null)return; campoSerie.setText(d.getNumSerie());campoMac.setText(d.getMacAddress());campoIp.setText(d.getIpAsignada());campoFabricante.setText(d.getFabricante());campoFecha.setValue(d.getFechaInstalacion());campoServicio.getItems().stream().filter(s->s.getIdServicio().equals(d.getIdServicio())).findFirst().ifPresent(campoServicio::setValue);botonGuardar.setText("Actualizar dispositivo"); }
    private void limpiar(){seleccionado=null;tablaDispositivos.getSelectionModel().clearSelection();campoSerie.clear();campoMac.clear();campoIp.clear();campoFabricante.clear();campoFecha.setValue(LocalDate.now());campoServicio.setValue(null);botonGuardar.setText("Registrar dispositivo");}
    private SimpleStringProperty text(Object value){return new SimpleStringProperty(value==null?"":String.valueOf(value));}
    private void mensaje(Alert.AlertType type,String message){Alert a=new Alert(type,message,ButtonType.OK);a.setHeaderText(null);a.showAndWait();}
    private void configurarVisible(javafx.scene.Node node, boolean visible){node.setVisible(visible);node.setManaged(visible);}
}
