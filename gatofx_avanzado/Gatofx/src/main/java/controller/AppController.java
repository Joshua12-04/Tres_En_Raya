package controller;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.net.URL;
import java.sql.Connection;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.List;

import DataBases.DBManager;
import model.Partida;
import application.App;
import enums.TipoJugador;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.geometry.Insets;
import javafx.scene.layout.VBox;
import javafx.collections.FXCollections;

public class AppController {
    // Constantes para estilos
    private static final String  ESTILO_AZUL = "-fx-Text-Fill: #008dff;";
    private static final String  ESTILO_ROSA = "-fx-Text-Fill: #ff00e8;";
    private static final String  FONDO_AZUL  = "-fx-background-color: #ADD8E6;";
    private static final String  FONDO_ROSA  = "-fx-background-color: #FFC0CB;";

    // Recursos de imagen
    private Image                imagenX;
    private Image                imagenO;
    private Image                imagenJugadorCirculo;
    private Image                imagenJugadorEquis;

    // Variable para rastrear la selección del símbolo
    private boolean              jugadorEligioX = true;

    @FXML private ResourceBundle resources;
    @FXML private URL            location;
    @FXML private Label          indicadorUno;
    @FXML private Label          indicadorDos;
    @FXML private Label          indicadorTres;
    @FXML private Button         botonJugadorVsJugador;
    @FXML private Button         botonJugadorVsComputadora;
    @FXML private ImageView      vistaImagenJugador;
    @FXML private Label          titulo;
    @FXML private ImageView      vistaSeleccionSimbolo;
    @FXML private Label          etiquetaCerrar;
    @FXML private Pane           panelFondo;
    @FXML private TextField      campoNombreJugador;
    @FXML private Button         btnCargarParida;

    @FXML
    void cargarPartidaDB(ActionEvent event) {
        if (!validarNombreJugador()) {
            mostrarAlerta("Debes ingresar tu nombre para cargar partidas");
            return;

        }

        String nombreJugador = campoNombreJugador.getText().trim();
        List<Partida> partidas = DBManager.obtenerPartidasPorJugador(nombreJugador);

        if (partidas.isEmpty()) {
            mostrarAlerta("No se encontraron partidas para el jugador: " + nombreJugador);
            return;
        }

        mostrarDialogoSeleccionPartida(partidas, event);
    }

    private void mostrarDialogoSeleccionPartida(List<Partida> partidas, ActionEvent event) {
        // Crear el diálogo
        Dialog<Partida> dialog = new Dialog<>();
        dialog.setTitle("Seleccionar Partida");
        dialog.setHeaderText("Selecciona una partida para continuar:");
        dialog.initModality(javafx.stage.Modality.APPLICATION_MODAL);

        // Configurar los botones del diálogo
        ButtonType cargarButtonType = new ButtonType("Cargar", ButtonBar.ButtonData.OK_DONE);
        ButtonType eliminarButtonType = new ButtonType("Eliminar", ButtonBar.ButtonData.OTHER);
        dialog.getDialogPane().getButtonTypes().addAll(cargarButtonType, eliminarButtonType, ButtonType.CANCEL);

        // Crear la lista de partidas
        ListView<Partida> listView = new ListView<>();
        listView.setItems(FXCollections.observableArrayList(partidas));
        listView.setPrefHeight(300);
        listView.setPrefWidth(500);

        // Configurar cómo se muestran las partidas en la lista
        listView.setCellFactory(lv -> new ListCell<Partida>() {
            @Override
            protected void updateItem(Partida partida, boolean empty) {
                super.updateItem(partida, empty);
                if (empty || partida == null) {
                    setText(null);
                } else {
                    setText(String.format("ID: %d | %s %s | %s vs %s | Ganador: %s | Tipo: %s",
                            partida.getId(),
                            partida.getFecha(),
                            partida.getHora(),
                            partida.getJugador1(),
                            partida.getJugador2(),
                            partida.isEmpate() ? "EMPATE" : partida.getGanador(),
                            partida.getTipoJuego()
                    ));
                }
            }
        });

        // Configurar el contenido del diálogo
        VBox vbox = new VBox();
        vbox.setSpacing(10);
        vbox.setPadding(new Insets(20, 150, 10, 10));
        vbox.getChildren().addAll(new Label("Partidas disponibles:"), listView);
        dialog.getDialogPane().setContent(vbox);

        // Configurar el resultado del diálogo
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == cargarButtonType) {
                return listView.getSelectionModel().getSelectedItem();
            }
            return null;
        });

        // Manejar los botones
        Button cargarButton = (Button) dialog.getDialogPane().lookupButton(cargarButtonType);
        Button eliminarButton = (Button) dialog.getDialogPane().lookupButton(eliminarButtonType);

        // Deshabilitar botones si no hay selección
        cargarButton.setDisable(true);
        eliminarButton.setDisable(true);

        listView.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            boolean hasSelection = newSelection != null;
            cargarButton.setDisable(!hasSelection);
            eliminarButton.setDisable(!hasSelection);
        });

        // Manejar el botón eliminar
        eliminarButton.setOnAction(e -> {
            Partida partidaSeleccionada = listView.getSelectionModel().getSelectedItem();
            if (partidaSeleccionada != null) {
                if (confirmarEliminacion(partidaSeleccionada)) {
                    if (DBManager.eliminarPartida(partidaSeleccionada.getId())) {
                        partidas.remove(partidaSeleccionada);
                        listView.setItems(FXCollections.observableArrayList(partidas));
                        mostrarAlerta("Partida eliminada exitosamente");

                        if (partidas.isEmpty()) {
                            mostrarAlerta("No hay más partidas disponibles");
                            dialog.close();
                        }
                    } else {
                        mostrarAlerta("Error al eliminar la partida");
                    }
                }
            }
        });

        // Mostrar el diálogo y procesar el resultado
        dialog.showAndWait().ifPresent(partidaSeleccionada -> {
            cargarPartidaSeleccionada(partidaSeleccionada, event);
        });
    }

    private boolean confirmarEliminacion(Partida partida) {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Eliminación");
        confirmacion.setHeaderText("¿Estás seguro de que deseas eliminar esta partida?");
        confirmacion.setContentText(String.format("Partida ID: %d\n%s vs %s\nFecha: %s",
                partida.getId(),
                partida.getJugador1(),
                partida.getJugador2(),
                partida.getFecha()));

        return confirmacion.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    private void cargarPartidaSeleccionada(Partida partida, ActionEvent event) {
        try {
            cerrarVentanaActual(event);

            // Determinar el tipo de juego y abrir la ventana correspondiente
            if (partida.getTipoJuego().equals("JUGADOR_VS_COMPUTADORA")) {
                abrirVentanaJuegoConPartidaCargada(partida);
            } else if (partida.getTipoJuego().equals("JUGADOR_VS_JUGADOR")) {
                abrirVentanaJugadorVsJugadorConPartidaCargada(partida);
            }

        } catch (Exception e) {
            System.err.println("Error al cargar la partida: " + e.getMessage());
            mostrarAlerta("Error al cargar la partida seleccionada");
        }
    }

    private void abrirVentanaJuegoConPartidaCargada(Partida partida) {
        try {
            FXMLLoader cargador = new FXMLLoader(App.class.getResource("auxiliar.fxml"));
            Scene escena = new Scene(cargador.load(), 420, 350);
            Stage ventana = new Stage();
            configurarVentana(ventana, escena);

            AuxiliarController controlador = cargador.getController();

            controlador.cargarPartidaExistente(partida, jugadorEligioX);

            ventana.show();
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error al abrir la ventana del juego");
        }
    }

    private void abrirVentanaJugadorVsJugadorConPartidaCargada(Partida partida) {
        try {
            FXMLLoader cargador = new FXMLLoader(App.class.getResource("Jugador2.fxml"));
            Scene escena = new Scene(cargador.load(), 420, 350);
            Stage ventana = new Stage();
            configurarVentana(ventana, escena);

            Jugador2Controller controlador = cargador.getController();

            controlador.cargarPartidaExistente(partida, jugadorEligioX, TipoJugador.JUGADOR_VS_JUGADOR);

            ventana.show();
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error al abrir la ventana del juego");
        }
    }

    // Método para mostrar todas las partidas
    @FXML
    void mostrarTodasLasPartidas(ActionEvent event) {
        List<Partida> todasLasPartidas = DBManager.obtenerTodasLasPartidas();

        if (todasLasPartidas.isEmpty()) {
            mostrarAlerta("No hay partidas guardadas en la base de datos");
            return;
        }

        mostrarDialogoSeleccionPartida(todasLasPartidas, event);
    }

    // Método para mostrar estadísticas del jugador
    @FXML
    void mostrarEstadisticasJugador(ActionEvent event) {
        if (!validarNombreJugador()) {
            mostrarAlerta("Debes ingresar tu nombre para ver las estadísticas");
            return;
        }

        String nombreJugador = campoNombreJugador.getText().trim();
        String[] estadisticas = DBManager.obtenerEstadisticasJugador(nombreJugador);

        String mensaje = String.format(
                "Estadísticas de %s:\n\n" +
                        "Partidas jugadas: %s\n" +
                        "Partidas ganadas: %s\n" +
                        "Partidas perdidas: %s\n" +
                        "Empates: %s",
                nombreJugador,
                estadisticas[0],
                estadisticas[1],
                estadisticas[2],
                estadisticas[3]
        );

        Alert estadisticasDialog = new Alert(Alert.AlertType.INFORMATION);
        estadisticasDialog.setTitle("Estadísticas del Jugador");
        estadisticasDialog.setHeaderText("Estadísticas de " + nombreJugador);
        estadisticasDialog.setContentText(mensaje);
        estadisticasDialog.showAndWait();
    }

    @FXML
    void cerrarAplicacion(MouseEvent event) {
        Platform.exit();
        System.exit(0);
    }

    @FXML
    void cambiarSimbolo(MouseEvent event) {
        ocultarIndicadores();

        if (vistaSeleccionSimbolo.getImage() == imagenO) {
            configurarSeleccionX();
        } else {
            configurarSeleccionO();
        }
    }

    private void configurarSeleccionX() {
        vistaSeleccionSimbolo.setImage(imagenX);
        vistaImagenJugador.setImage(imagenJugadorEquis);
        aplicarEstiloAzul();
        jugadorEligioX = true;
    }

    private void configurarSeleccionO() {
        vistaSeleccionSimbolo.setImage(imagenO);
        vistaImagenJugador.setImage(imagenJugadorCirculo);
        aplicarEstiloRosa();
        jugadorEligioX = false;
    }

    private void aplicarEstiloAzul() {
        titulo.setStyle(ESTILO_AZUL);
        botonJugadorVsComputadora.setStyle(FONDO_AZUL);
        botonJugadorVsJugador.setStyle(FONDO_AZUL);
        btnCargarParida.setStyle(FONDO_AZUL);
    }

    private void aplicarEstiloRosa() {
        titulo.setStyle(ESTILO_ROSA);
        botonJugadorVsComputadora.setStyle(FONDO_ROSA);
        botonJugadorVsJugador.setStyle(FONDO_ROSA);
        btnCargarParida.setStyle(FONDO_ROSA);
    }

    private void ocultarIndicadores() {
        indicadorUno.setVisible(false);
        indicadorDos.setVisible(false);
        indicadorTres.setVisible(false);
    }

    @FXML
    void entradaMouseCerrar(MouseEvent event) {
        etiquetaCerrar.setStyle("-fx-text-fill:red");
    }

    @FXML
    void salidaMouseCerrar(MouseEvent event) {
        etiquetaCerrar.setStyle("-fx-text-fill:black");
    }

    @FXML
    void iniciarJuegoJugadorVsJugador(ActionEvent event) {
        if (validarNombreJugador()) {
            String nombreJugador = campoNombreJugador.getText().trim();
            cerrarVentanaActual(event);
            abrirVentanaJugador2(nombreJugador);
        } else {
            mostrarAlertaYReiniciar("No ingresaste tu nombre, intenta de nuevo", event);
        }
    }

    @FXML
    void iniciarJuegoJugadorVsComputadora(ActionEvent event) {
        if (validarNombreJugador()) {
            String nombreJugador = campoNombreJugador.getText().trim();
            cerrarVentanaActual(event);
            abrirVentanaJuegoVsComputadora(nombreJugador);
        } else {
            mostrarAlertaYReiniciar("No ingresaste tu nombre, intenta de nuevo", event);
        }
    }

    private boolean validarNombreJugador() {
        return !campoNombreJugador.getText().trim().isEmpty();
    }

    private void cerrarVentanaActual(ActionEvent event) {
        final Node nodo = (Node) event.getSource();
        final Stage ventana = (Stage) nodo.getScene().getWindow();
        ventana.close();
    }

    private void mostrarAlertaYReiniciar(String mensaje, ActionEvent event) {
        mostrarAlerta(mensaje);
        cerrarVentanaActual(event);
        reiniciarVentanaPrincipal();
    }

    private void reiniciarVentanaPrincipal() {
        try {
            FXMLLoader cargador = new FXMLLoader(App.class.getResource("app.fxml"));
            Scene escena = new Scene(cargador.load(), 420, 350);
            Stage ventana = new Stage();
            configurarVentana(ventana, escena);
            ventana.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void mostrarAlerta(String mensaje) {
        Platform.runLater(() -> {
            try {
                Alert alerta = new Alert(Alert.AlertType.WARNING);
                alerta.setTitle("TicTacToe");
                alerta.setHeaderText(null);
                alerta.setContentText(mensaje);
                alerta.initModality(javafx.stage.Modality.APPLICATION_MODAL);
                alerta.showAndWait();
            } catch (Exception e) {
                System.err.println("Error al mostrar alerta: " + e.getMessage());
            }
        });
    }

    private void abrirVentanaJugador2(String nombreJugador) {
        try {
            FXMLLoader cargador = new FXMLLoader(App.class.getResource("Jugador2.fxml"));
            Scene escena = new Scene(cargador.load(), 420, 350);
            Stage ventana = new Stage();
            configurarVentana(ventana, escena);

            Jugador2Controller controlador = cargador.getController();
            controlador.inicializar(nombreJugador, jugadorEligioX, TipoJugador.JUGADOR_VS_JUGADOR);

            ventana.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void abrirVentanaJuegoVsComputadora(String nombreJugador) {
        try {
            FXMLLoader cargador = new FXMLLoader(App.class.getResource("auxiliar.fxml"));
            Scene escena = new Scene(cargador.load(), 420, 350);
            Stage ventana = new Stage();
            configurarVentana(ventana, escena);

            AuxiliarController controlador = cargador.getController();
            controlador.inicializar(nombreJugador, jugadorEligioX);

            ventana.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void configurarVentana(Stage ventana, Scene escena) {
        ventana.setScene(escena);
        ventana.centerOnScreen();
        ventana.initStyle(StageStyle.UNDECORATED);
        ventana.setResizable(false);
    }

    @FXML
    void initialize() {
        configurarCampoTexto();
        cargarImagenes();
        configurarEstadoInicial();

        // Inicializar la base de datos
        DBManager.inicializarDB();
        

    }




    private void configurarCampoTexto() {
        campoNombreJugador.focusedProperty().addListener((observable, valorAnterior, valorNuevo) -> {
            if (valorNuevo && !campoNombreJugador.getText().isBlank()) {
                campoNombreJugador.setText("");
            }
        });
    }

    private void cargarImagenes() {
        try {
            imagenO = new Image(Objects.requireNonNull(
                    getClass().getResourceAsStream("/Images/Circulo.png")));
            imagenX = new Image(Objects.requireNonNull(
                    getClass().getResourceAsStream("/Images/Equis.png")));
            imagenJugadorCirculo = new Image(Objects.requireNonNull(
                    getClass().getResourceAsStream("/Images/JugadorCirculo.png")));
            imagenJugadorEquis = new Image(Objects.requireNonNull(
                    getClass().getResourceAsStream("/Images/JugadorEquis.png")));
        } catch (Exception e) {
            System.err.println("No se pudieron cargar las imágenes por defecto: " + e.getMessage());
        }
    }

    private void configurarEstadoInicial() {
        jugadorEligioX = true;
        configurarSeleccionX();
    }
}