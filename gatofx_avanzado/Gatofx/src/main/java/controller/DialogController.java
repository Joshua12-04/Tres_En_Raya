package controller;

import javafx.application.Platform;
import javafx.scene.control.*;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.geometry.Insets;
import javafx.collections.FXCollections;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.property.SimpleStringProperty;
import java.util.List;
import java.util.Optional;
import model.Partida;
import DataBases.DBManager;

public class DialogController {

    // Mostrar diálogo personalizado de fin de juego
    public static String mostrarDialogoFinJuego(String ganador, String jugador1, String jugador2,
                                                int puntajeJ1, int puntajeJ2, boolean esEmpate) {
        Alert alert = new Alert(Alert.AlertType.NONE);
        alert.setTitle("¡Juego Terminado!");
        alert.setHeaderText(null);

        // Crear contenido personalizado
        VBox contenido = new VBox(10);
        contenido.setPadding(new Insets(10));

        Label tituloResultado = new Label();
        tituloResultado.setFont(Font.font("System", FontWeight.BOLD, 16));

        if (esEmpate) {
            tituloResultado.setText("¡EMPATE!");
            tituloResultado.setStyle("-fx-text-fill: orange;");
        } else {
            tituloResultado.setText("¡GANÓ: " + ganador + "!");
            tituloResultado.setStyle("-fx-text-fill: green;");
        }

        Label puntajes = new Label(String.format("Puntajes:\n%s: %d\n%s: %d",
                jugador1, puntajeJ1, jugador2, puntajeJ2));
        puntajes.setFont(Font.font("System", 14));

        contenido.getChildren().addAll(tituloResultado, puntajes);
        alert.getDialogPane().setContent(contenido);

        // Botones personalizados
        ButtonType continuarBtn = new ButtonType("Continuar Jugando", ButtonData.YES);
        ButtonType menuBtn = new ButtonType("Ir al Menú", ButtonData.NO);
        ButtonType salirBtn = new ButtonType("Salir", ButtonData.CANCEL_CLOSE);

        alert.getButtonTypes().setAll(continuarBtn, menuBtn, salirBtn);

        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent()) {
            if (result.get() == continuarBtn) {
                return "CONTINUAR";
            } else if (result.get() == menuBtn) {
                return "MENU";
            } else {
                return "SALIR";
            }
        }

        return "MENU";
    }

    // Diálogo para ingresar nombres de jugadores
    public static String[] mostrarDialogoNombresJugadores() {
        Dialog<String[]> dialog = new Dialog<>();
        dialog.setTitle("Configurar Jugadores");
        dialog.setHeaderText("Ingresa los nombres de los jugadores");

        // Crear grid para los campos
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField jugador1Field = new TextField();
        jugador1Field.setPromptText("Nombre del Jugador 1");
        TextField jugador2Field = new TextField();
        jugador2Field.setPromptText("Nombre del Jugador 2");

        grid.add(new Label("Jugador 1:"), 0, 0);
        grid.add(jugador1Field, 1, 0);
        grid.add(new Label("Jugador 2:"), 0, 1);
        grid.add(jugador2Field, 1, 1);

        dialog.getDialogPane().setContent(grid);

        ButtonType aceptarButtonType = new ButtonType("Aceptar", ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(aceptarButtonType, ButtonType.CANCEL);

        // Convertir resultado cuando se presiona OK
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == aceptarButtonType) {
                String nombre1 = jugador1Field.getText().trim();
                String nombre2 = jugador2Field.getText().trim();

                if (nombre1.isEmpty()) nombre1 = "Jugador 1";
                if (nombre2.isEmpty()) nombre2 = "Jugador 2";

                return new String[]{nombre1, nombre2};
            }
            return null;
        });

        Optional<String[]> result = dialog.showAndWait();
        return result.orElse(new String[]{"Jugador 1", "Jugador 2"});
    }

    // Diálogo para seleccionar símbolo (X u O)
    public static boolean mostrarDialogoSeleccionSimbolo(String nombreJugador1) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Selección de Símbolo");
        alert.setHeaderText(nombreJugador1 + ", elige tu símbolo:");
        alert.setContentText("¿Quieres jugar con X u O?\n(El jugador X comienza primero)");

        ButtonType botonX = new ButtonType("X");
        ButtonType botonO = new ButtonType("O");

        alert.getButtonTypes().setAll(botonX, botonO);

        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == botonX;
    }

    // Diálogo para mostrar estadísticas de un jugador
    public static void mostrarEstadisticasJugador(String nombreJugador) {
        String[] stats = DBManager.obtenerEstadisticasJugador(nombreJugador);

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Estadísticas del Jugador");
        alert.setHeaderText("Estadísticas de " + nombreJugador);

        VBox contenido = new VBox(10);
        contenido.setPadding(new Insets(10));

        Label partidasJugadas = new Label("Partidas Jugadas: " + stats[0]);
        Label partidasGanadas = new Label("Partidas Ganadas: " + stats[1]);
        Label partidasPerdidas = new Label("Partidas Perdidas: " + stats[2]);
        Label empates = new Label("Empates: " + stats[3]);

        // Calcular porcentaje de victorias
        int jugadas = Integer.parseInt(stats[0]);
        int ganadas = Integer.parseInt(stats[1]);
        String porcentaje = "0%";
        if (jugadas > 0) {
            double pct = (ganadas * 100.0) / jugadas;
            porcentaje = String.format("%.1f%%", pct);
        }
        Label porcentajeVictorias = new Label("Porcentaje de Victorias: " + porcentaje);

        partidasJugadas.setFont(Font.font("System", 14));
        partidasGanadas.setFont(Font.font("System", 14));
        partidasPerdidas.setFont(Font.font("System", 14));
        empates.setFont(Font.font("System", 14));
        porcentajeVictorias.setFont(Font.font("System", FontWeight.BOLD, 14));

        contenido.getChildren().addAll(partidasJugadas, partidasGanadas,
                partidasPerdidas, empates, porcentajeVictorias);

        alert.getDialogPane().setContent(contenido);
        alert.showAndWait();
    }

    // Diálogo para mostrar historial de partidas
    public static void mostrarHistorialPartidas(String nombreJugador) {
        List<Partida> partidas;

        if (nombreJugador == null || nombreJugador.isEmpty()) {
            partidas = DBManager.obtenerTodasLasPartidas();
        } else {
            partidas = DBManager.obtenerPartidasPorJugador(nombreJugador);
        }

        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Historial de Partidas");
        dialog.setHeaderText(nombreJugador != null ?
                "Historial de " + nombreJugador :
                "Historial de Todas las Partidas");

        // Crear tabla
        TableView<Partida> tabla = new TableView<>();
        tabla.setPrefWidth(600);
        tabla.setPrefHeight(400);

        // Columnas de la tabla
        TableColumn<Partida, String> fechaCol = new TableColumn<>("Fecha");
        fechaCol.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        fechaCol.setPrefWidth(100);

        TableColumn<Partida, String> horaCol = new TableColumn<>("Hora");
        horaCol.setCellValueFactory(new PropertyValueFactory<>("hora"));
        horaCol.setPrefWidth(80);

        TableColumn<Partida, String> jugador1Col = new TableColumn<>("Jugador 1");
        jugador1Col.setCellValueFactory(new PropertyValueFactory<>("jugador1"));
        jugador1Col.setPrefWidth(120);

        TableColumn<Partida, String> jugador2Col = new TableColumn<>("Jugador 2");
        jugador2Col.setCellValueFactory(new PropertyValueFactory<>("jugador2"));
        jugador2Col.setPrefWidth(120);

        TableColumn<Partida, String> ganadorCol = new TableColumn<>("Resultado");
        ganadorCol.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getResultado()));
        ganadorCol.setPrefWidth(120);

        TableColumn<Partida, String> tipoCol = new TableColumn<>("Tipo");
        tipoCol.setCellValueFactory(new PropertyValueFactory<>("tipoJuego"));
        tipoCol.setPrefWidth(100);

        tabla.getColumns().addAll(fechaCol, horaCol, jugador1Col, jugador2Col, ganadorCol, tipoCol);
        tabla.setItems(FXCollections.observableArrayList(partidas));

        VBox contenido = new VBox(10);
        contenido.setPadding(new Insets(10));

        Label info = new Label("Total de partidas: " + partidas.size());
        info.setFont(Font.font("System", FontWeight.BOLD, 14));

        contenido.getChildren().addAll(info, tabla);
        dialog.getDialogPane().setContent(contenido);

        ButtonType cerrarBtn = new ButtonType("Cerrar", ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().add(cerrarBtn);

        dialog.showAndWait();
    }

    // Diálogo de confirmación genérico
    public static boolean mostrarConfirmacion(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);

        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    // Diálogo de información genérico
    public static void mostrarInformacion(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    // Diálogo de error genérico
    public static void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    // Diálogo para elegir tipo de juego
    public static String mostrarDialogoTipoJuego() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Tipo de Juego");
        alert.setHeaderText("Selecciona el tipo de juego:");
        alert.setContentText("¿Quieres jugar contra otro jugador o contra la computadora?");

        ButtonType jugadorBtn = new ButtonType("Vs Jugador");
        ButtonType computadoraBtn = new ButtonType("Vs Computadora");
        ButtonType cancelBtn = new ButtonType("Cancelar", ButtonData.CANCEL_CLOSE);

        alert.getButtonTypes().setAll(jugadorBtn, computadoraBtn, cancelBtn);

        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent()) {
            if (result.get() == jugadorBtn) {
                return "JUGADOR";
            } else if (result.get() == computadoraBtn) {
                return "COMPUTADORA";
            }
        }

        return "CANCELAR";
    }

    // Diálogo para ingresar nombre de un solo jugador (modo vs computadora)
    public static String mostrarDialogoNombreJugador() {
        TextInputDialog dialog = new TextInputDialog("Jugador");
        dialog.setTitle("Nombre del Jugador");
        dialog.setHeaderText("Ingresa tu nombre:");
        dialog.setContentText("Nombre:");

        Optional<String> result = dialog.showAndWait();
        return result.orElse("Jugador");
    }
}