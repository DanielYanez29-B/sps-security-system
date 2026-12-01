package com.sps.security.controller;

import com.sps.security.model.users.Usuario;
import com.sps.security.service.access_service.AuthService;
import com.sps.security.util.TareasBackground;
import com.sps.security.service.NotificacionService;
import com.sps.security.util.NavigationService;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.Alert;
import javafx.scene.control.ToggleButton;
import javafx.util.Duration;

import java.net.URL;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;

public class HeaderController implements Initializable {
    @FXML
    private Label lblGreeting;
    @FXML
    private Label lblStatusTime;
    @FXML
    private Label lblNotificationCount;
    @FXML private javafx.scene.control.Button btnNotifications;

    private final NotificacionService notificacionService = new NotificacionService();

    @FXML
    private ToggleButton btnTema;

    @FXML
    private void onToggleTema() {
        NavigationService.getInstance().toggleTheme();
        boolean isDark = NavigationService.getInstance().isDarkTheme();
        btnTema.setText(isDark ? "☀️ Modo Claro" : "🌙 Modo Oscuro");
    }
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        boolean puedeVerNotificaciones = AuthService.tienePermiso("NOTIFICACION_VER");
        btnNotifications.setVisible(puedeVerNotificaciones);
        btnNotifications.setManaged(puedeVerNotificaciones);
        lblNotificationCount.setVisible(puedeVerNotificaciones);
        lblNotificationCount.setManaged(puedeVerNotificaciones);
        Usuario u = AuthService.getCurrentUser();
        if (u != null) {
            lblGreeting.setText("Bienvenido " + u.getUsername());
            if (puedeVerNotificaciones) {
                Integer idUsuario = u.getIdUsuario();
                TareasBackground.programar(
                        () -> actualizarContador(idUsuario), 5);
            }
        }

        boolean isDark = NavigationService.getInstance().isDarkTheme();
        btnTema.setSelected(isDark);
        btnTema.setText(isDark ? "☀️ Modo Claro" : "🌙 Modo Oscuro");

        Timeline reloj = new Timeline(new KeyFrame(Duration.seconds(1),
                e -> lblStatusTime.setText(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")))));
        reloj.setCycleCount(Timeline.INDEFINITE);
        reloj.play();
        TareasBackground.registrarCierre(reloj::stop);
    }

    @FXML
    private void onNotifications() {
        if (!AuthService.tienePermiso("NOTIFICACION_VER")) return;
        NavigationService.getInstance()
                .cargarVistaEnContenido("notificaciones-view.fxml");
    }

    private void actualizarContador(Integer idUsuario) {
        try {
            int noLeidas = notificacionService.contarNoLeidas(idUsuario);
            Platform.runLater(() ->
                    lblNotificationCount.setText(String.valueOf(noLeidas)));
        } catch (RuntimeException exception) {
            System.err.println("No se pudo cargar el contador de notificaciones: "
                    + exception.getMessage());
        }
    }



}
