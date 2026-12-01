package com.sps.security.controller;

import com.sps.security.model.users.Usuario;
import com.sps.security.service.access_service.AuthService;
import com.sps.security.util.NavigationService;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

public class SidebarController implements Initializable {
    @FXML
    private Label lblUserName;
    @FXML
    private Label lblUserRole;

    // ToggleButtons from the FXML
    @FXML
    private ToggleButton btnInicio;
    @FXML
    private ToggleButton btnUsuarios;
    @FXML
    private ToggleButton btnGuardias;
    @FXML
    private ToggleButton btnServicios;
    @FXML
    private ToggleButton btnMonitoreo;
    @FXML
    private ToggleButton btnAlertas;
    @FXML
    private ToggleButton btnReportes;
    @FXML
    private ToggleButton btnConfig;
    @FXML
    private ToggleButton btnClientes;
    @FXML
    private ToggleButton btnAsignaciones;
    @FXML
    private ToggleButton btnJornadas;
    @FXML
    private ToggleButton btnSupervision;
    @FXML
    private ToggleGroup menuGroup;


    @Override
    public void initialize(URL location, ResourceBundle resources) {
        Usuario u = AuthService.getCurrentUser();
        if (u != null) {
            lblUserName.setText(u.getUsername());
            // Assuming Rol handling is better, but keeping your switch for now
            lblUserRole.setText(switch (u.getIdRol()) {
                case 1 -> "Administrador";
                case 2 -> "Operador";
                case 3 -> "Guardia";
                default -> "Desconocido";
            });
        }
        verificarPermisosParaVistaDePestanas();
        menuGroup.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            if (newToggle == null) {
                oldToggle.setSelected(true);
            }
        });
    }

    @FXML
    public void onLogout() {
        if (confirmacionCerrarSesion()) {
            AuthService.limpiarSesion();
            NavigationService.getInstance().cargarVista("login-view.fxml");
        }
    }

    @FXML
    public void onInicio() {
        cargarVistaSiTienePermiso("DASHBOARD_VER", "dashboard-view.fxml");
    }

    @FXML
    public void onUsuarios() {
        if (AuthService.tienePermiso("USUARIO_VER")
                || AuthService.tienePermiso("USUARIO_GESTION")) {
            NavigationService.getInstance().cargarVistaEnContenido("usuarios-view.fxml");
        }
    }

    @FXML
    public void onSupervision() {
        if (tieneAlguno("ELEMENTO_VER", "ELEMENTO_GESTION")) {
            NavigationService.getInstance().cargarVistaEnContenido("elementosupervisado-view.fxml");
        }
    }

    @FXML
    public void onSupervision() {
        NavigationService.getInstance()
                .cargarVistaEnContenido("elementosupervisado-view.fxml");
    }


    @FXML
    public void onGuardias() {
        if (tieneAlguno("GUARDIA_VER", "GUARDIA_GESTION")) {
            NavigationService.getInstance().cargarVistaEnContenido("guardias-view.fxml");
        }
    }

    @FXML
    public void onClientes() {
        if (tieneAlguno("CLIENTE_VER", "CLIENTE_GESTION")) {
            NavigationService.getInstance().cargarVistaEnContenido("gestion-clientes.fxml");
        }
    }

    @FXML
    public void onServicios() {
        if (tieneAlguno("SERVICIO_VER", "SERVICIO_GESTION")) {
            NavigationService.getInstance().cargarVistaEnContenido("servicio-view.fxml");
        }
    }

    @FXML
    public void onAsignaciones (){
        if (tieneAlguno("ASIGNACION_VER", "ASIGNACION_GESTION", "ASIGNACION_PROPIA_VER")) {
            NavigationService.getInstance().cargarVistaEnContenido("asignaciones-view.fxml");
        }
    }

    @FXML
    public void onJornadas() {
        if (tieneAlguno("JORNADA_VER", "JORNADA_GESTION")) {
            NavigationService.getInstance().cargarVistaEnContenido("jornadas-view.fxml");
        }
    }

    @FXML
    public void onMonitoreo() {
        if (tieneAlguno("DISPOSITIVO_VER", "DISPOSITIVO_GESTION", "DISPOSITIVO_CONFIG")) {
            NavigationService.getInstance().cargarVistaEnContenido("dispositivos-view.fxml");
        }
    }

    @FXML
    public void onAlertas() {
        cargarVistaSiTienePermiso("ALARMA_VER", "alarmas-view.fxml");
    }

    @FXML
    public void onReportes() {
        // NavigationService.getInstance().cargarVista("reportes-view.fxml");
    }

    @FXML
    public void onConfig() {
        // NavigationService.getInstance().cargarVista("config-view.fxml");
    }

    private void verificarPermisosParaVistaDePestanas() {
        // Inicio/Dashboard
        boolean canSeeDashboard = AuthService.tienePermiso("DASHBOARD_VER");
        btnInicio.setVisible(canSeeDashboard);
        btnInicio.setManaged(canSeeDashboard);

        // Usuarios (Admin only)
        boolean canSeeUsers = AuthService.tienePermiso("USUARIO_VER") || AuthService.tienePermiso("USUARIO_GESTION");
        btnUsuarios.setVisible(canSeeUsers);
        btnUsuarios.setManaged(canSeeUsers);

        // Personal
        boolean canSeeGuardias = AuthService.tienePermiso("GUARDIA_VER") || AuthService.tienePermiso("GUARDIA_GESTION");
        btnGuardias.setVisible(canSeeGuardias);
        btnGuardias.setManaged(canSeeGuardias);

        boolean canSeeServicios = tieneAlguno("SERVICIO_VER", "SERVICIO_GESTION");
        btnServicios.setVisible(canSeeServicios);
        btnServicios.setManaged(canSeeServicios);

        boolean canSeeMonitoreo = tieneAlguno("DISPOSITIVO_VER", "DISPOSITIVO_GESTION", "DISPOSITIVO_CONFIG");
        btnMonitoreo.setVisible(canSeeMonitoreo);
        btnMonitoreo.setManaged(canSeeMonitoreo);

        boolean canSeeAlertas = AuthService.tienePermiso("ALARMA_VER");
        btnAlertas.setVisible(canSeeAlertas);
        btnAlertas.setManaged(canSeeAlertas);

        setVisibleManaged(btnClientes, tieneAlguno("CLIENTE_VER", "CLIENTE_GESTION"));
        setVisibleManaged(btnAsignaciones,
                tieneAlguno("ASIGNACION_VER", "ASIGNACION_GESTION", "ASIGNACION_PROPIA_VER"));
        setVisibleManaged(btnJornadas, tieneAlguno("JORNADA_VER", "JORNADA_GESTION"));
        setVisibleManaged(btnSupervision, tieneAlguno("ELEMENTO_VER", "ELEMENTO_GESTION"));

        // These entries have no corresponding screen or permission in the supplied matrix.
        setVisibleManaged(btnReportes, false);
        setVisibleManaged(btnConfig, false);
    }

    private boolean tieneAlguno(String... permisos) {
        for (String permiso : permisos) {
            if (AuthService.tienePermiso(permiso)) return true;
        }
        return false;
    }

    private void cargarVistaSiTienePermiso(String permiso, String vista) {
        if (AuthService.tienePermiso(permiso)) {
            NavigationService.getInstance().cargarVistaEnContenido(vista);
        }
    }

    private void setVisibleManaged(ToggleButton button, boolean visible) {
        button.setVisible(visible);
        button.setManaged(visible);
    }

    private boolean confirmacionCerrarSesion(){
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar Cierre de Sesión");
        alert.setHeaderText("¿Estás seguro de que quieres cerrar la sesión?");
        alert.setContentText("Selecciona 'Aceptar' para confirmar o 'Cancelar' para volver atrás.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            return true;
        } else {
            return false;
        }
    }
}