package controller;

import java.net.URL;
import java.util.Objects;
import java.util.ResourceBundle;

import application.App;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import model.Partida;

public class AuxiliarController extends AppController {

    // Constantes para estilos CSS
    private static final String  ESTILO_TEXTO_AZUL = "-fx-text-fill: #008dff;";
    private static final String  ESTILO_TEXTO_ROSA = "-fx-text-fill: #ff00e8;";
    private static final String  ESTILO_FONDO_AZUL = "-fx-background-color: #ADD8E6;";
    private static final String  ESTILO_FONDO_ROSA = "-fx-background-color: #FFC0CB;";
    private static final String  ESTILO_TEXTO_ROJO = "-fx-text-fill: red;";
    private static final String  ESTILO_TEXTO_NEGRO = "-fx-text-fill: black;";

    // Constantes para archivos FXML
    private static final String  FXML_TABLERO = "tableroPantalla.fxml";

    // Constantes para ventana
    private static final int     ANCHO_VENTANA_TABLERO = 400;
    private static final int     ALTO_VENTANA_TABLERO = 500;
    private static final int     ANCHO_VENTANA_AUXILIAR = 420;
    private static final int     ALTO_VENTANA_AUXILIAR = 350;

    // Rutas de recursos de imagen
    private static final String  RUTA_IMAGEN_CIRCULO = "/Images/Circulo.png";
    private static final String  RUTA_IMAGEN_EQUIS = "/Images/Equis.png";
    private static final String  RUTA_IMAGEN_JUGADOR_CIRCULO = "/Images/JugadorCirculo.png";
    private static final String  RUTA_IMAGEN_JUGADOR_EQUIS = "/Images/JugadorEquis.png";
    private static final String  RUTA_IMAGEN_JUGADOR_AUXILIAR = "/Images/JugadorAuxillar.png";

    // Mensajes de la interfaz
    private static final String  TITULO_APLICACION = "TicTacToe";

    // Recursos de imagen
    private Image                imagenX;
    private Image                imagenO;
    private Image                imagenJugadorCirculo;
    private Image                imagenJugadorEquis;
    private Image                imagenJugadorAuxiliar;

    // Estado del juego
    private String               nombreJugador;
    private boolean              jugadorEligioX;

    // Componentes FXML - Actualizados según el FXML proporcionado
    @FXML private ResourceBundle resources;
    @FXML private URL            location;
    @FXML private Button         botonComenzarJuego;
    @FXML private ImageView      vistaSeleccionSimbolo;
    @FXML private ImageView      vistaSimboloComputadora;
    @FXML private ImageView      vistaImagenJugador;
    @FXML private ImageView      vistaImagenComputadora;
    @FXML private Label          etiquetaNombreJugador;
    @FXML private Label          etiquetaComputadora;
    @FXML private Label          etiquetaVs;
    @FXML private Label          etiquetaCerrar;
    @FXML private Label          titulo;
    @FXML private Pane           panelFondo;

    public void inicializar(String nombreJugador, boolean jugadorEligioX) {
        this.nombreJugador = nombreJugador;
        this.jugadorEligioX = jugadorEligioX;

        configurarInterfaz();
        mostrarSeleccionJugador();
        mostrarSeleccionComputadora();
    }

    private void configurarInterfaz() {
        etiquetaNombreJugador.setText(nombreJugador);
        etiquetaComputadora.setText("Computadora");

        // Configurar el estilo según la selección del jugador
        if (jugadorEligioX) {
            aplicarEstilosAzul();
        } else {
            aplicarEstilosRosa();
        }
    }

    private void mostrarSeleccionJugador() {
        if (jugadorEligioX) {
            vistaSeleccionSimbolo.setImage(imagenX);
            vistaImagenJugador.setImage(imagenJugadorEquis);
        } else {
            vistaSeleccionSimbolo.setImage(imagenO);
            vistaImagenJugador.setImage(imagenJugadorCirculo);
        }
    }

    private void mostrarSeleccionComputadora() {
        // La computadora siempre usa la imagen auxiliar
        vistaImagenComputadora.setImage(imagenJugadorAuxiliar);

        if (jugadorEligioX) {
            // Jugador eligió X, computadora será O
            vistaSimboloComputadora.setImage(imagenO);
        } else {
            // Jugador eligió O, computadora será X
            vistaSimboloComputadora.setImage(imagenX);
        }
    }

    @FXML
    void cambiarSimbolo(MouseEvent event) {
        jugadorEligioX = !jugadorEligioX;
        mostrarSeleccionJugador();
        mostrarSeleccionComputadora();

        // Cambiar estilos según la nueva selección
        if (jugadorEligioX) {
            aplicarEstilosAzul();
        } else {
            aplicarEstilosRosa();
        }
    }

    private void aplicarEstilosAzul() {
        titulo.setStyle(ESTILO_TEXTO_AZUL);
        botonComenzarJuego.setStyle(ESTILO_FONDO_AZUL);
    }

    private void aplicarEstilosRosa() {
        titulo.setStyle(ESTILO_TEXTO_ROSA);
        botonComenzarJuego.setStyle(ESTILO_FONDO_ROSA);
    }

    @FXML
    void iniciarJuegoVsComputadora(ActionEvent event) {
        cerrarVentanaActual(event);
        abrirTableroJuegoVsComputadora();
    }

    @FXML
    void cerrarAplicacion(MouseEvent event) {
        Platform.exit();
        System.exit(0);
    }

    @FXML
    void entradaMouseCerrar(MouseEvent event) {
        etiquetaCerrar.setStyle(ESTILO_TEXTO_ROJO);
    }

    @FXML
    void salidaMouseCerrar(MouseEvent event) {
        etiquetaCerrar.setStyle(ESTILO_TEXTO_NEGRO);
    }

    private void cerrarVentanaActual(ActionEvent event) {
        final Node nodo = (Node) event.getSource();
        final Stage ventana = (Stage) nodo.getScene().getWindow();
        ventana.close();
    }

    private void abrirTableroJuegoVsComputadora() {
        try {
            FXMLLoader cargador = new FXMLLoader(App.class.getResource(FXML_TABLERO));
            Scene escena = new Scene(cargador.load(), ANCHO_VENTANA_TABLERO, ALTO_VENTANA_TABLERO);
            Stage ventana = new Stage();
            configurarVentana(ventana, escena);

            // Obtener el controlador del tablero e inicializar el juego vs computadora
            TableroController controladorTablero = cargador.getController();
            controladorTablero.inicializarJuegoVsComputadora(nombreJugador, jugadorEligioX);

            ventana.show();
        } catch (Exception e) {
            System.err.println("Error al abrir el tablero de juego: " + e.getMessage());
            e.printStackTrace();
            mostrarAlertaError("Error al iniciar el juego");
        }
    }

    private void abrirVentanaPrincipal() {
        try {
            FXMLLoader cargador = new FXMLLoader(App.class.getResource("app.fxml"));
            Scene escena = new Scene(cargador.load(), ANCHO_VENTANA_AUXILIAR, ALTO_VENTANA_AUXILIAR);
            Stage ventana = new Stage();
            configurarVentana(ventana, escena);
            ventana.show();
        } catch (Exception e) {
            System.err.println("Error al abrir la ventana principal: " + e.getMessage());
            e.printStackTrace();
            mostrarAlertaError("Error al regresar al menú principal");
        }
    }

    private void configurarVentana(Stage ventana, Scene escena) {
        ventana.setScene(escena);
        ventana.centerOnScreen();
        ventana.initStyle(StageStyle.UNDECORATED);
        ventana.setResizable(false);
    }

    private void mostrarAlertaError(String mensaje) {
        Platform.runLater(() -> {
            try {
                Alert alerta = new Alert(Alert.AlertType.ERROR);
                alerta.setTitle(TITULO_APLICACION);
                alerta.setHeaderText(null);
                alerta.setContentText(mensaje);
                alerta.initModality(javafx.stage.Modality.APPLICATION_MODAL);
                alerta.showAndWait();
            } catch (Exception e) {
                System.err.println("Error al mostrar alerta: " + e.getMessage());
            }
        });
    }

    @FXML
    void initialize() {
        try {
            cargarImagenes();
            configurarEstadoInicial();
            System.out.println("AuxiliarController inicializado correctamente");
        } catch (Exception e) {
            System.err.println("Error en initialize de AuxiliarController: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void cargarImagenes() {
        try {
            imagenO               = new Image(Objects.requireNonNull(
                    getClass().getResourceAsStream(RUTA_IMAGEN_CIRCULO)));
            imagenX               = new Image(Objects.requireNonNull(
                    getClass().getResourceAsStream(RUTA_IMAGEN_EQUIS)));
            imagenJugadorCirculo  = new Image(Objects.requireNonNull(
                    getClass().getResourceAsStream(RUTA_IMAGEN_JUGADOR_CIRCULO)));
            imagenJugadorEquis    = new Image(Objects.requireNonNull(
                    getClass().getResourceAsStream(RUTA_IMAGEN_JUGADOR_EQUIS)));
            imagenJugadorAuxiliar = new Image(Objects.requireNonNull(
                    getClass().getResourceAsStream(RUTA_IMAGEN_JUGADOR_AUXILIAR)));
        } catch (Exception e) {
            System.err.println("Error al cargar las imágenes: " + e.getMessage());
            e.printStackTrace();
            mostrarAlertaError("Error al cargar los recursos visuales");
        }
    }

    private void configurarEstadoInicial() {
        // Configurar textos por defecto
        if (etiquetaNombreJugador != null) {
            etiquetaNombreJugador.setText("Esperando configuración...");
        }

        if (etiquetaComputadora != null) {
            etiquetaComputadora.setText("Computadora");
        }
    }

    // Getters para acceso a propiedades (útil para testing y debugging)
    public String getNombreJugador() {
        return nombreJugador;
    }

    public boolean isJugadorEligioX() {
        return jugadorEligioX;
    }

    public String getSimboloJugador() {
        return jugadorEligioX ? "X" : "O";
    }

    public String getSimboloComputadora() {
        return jugadorEligioX ? "O" : "X";
    }

    public void cargarPartidaExistente(Partida partida, boolean jugadorEligioX) {
        try {
            if (partida == null) {
                mostrarAlertaError("Error: No se pudo cargar la partida");
                return;
            }

            // Configurar datos de la partida
            this.nombreJugador = partida.getJugador1(); // O el jugador correspondiente
            this.jugadorEligioX = jugadorEligioX;

            // Actualizar interfaz
            configurarInterfaz();
            mostrarSeleccionJugador();
            mostrarSeleccionComputadora();

            System.out.println("Partida cargada: " + partida.getId() +
                    " - Jugador: " + nombreJugador +
                    " - Símbolo X: " + jugadorEligioX);

        } catch (Exception e) {
            System.err.println("Error al cargar partida existente: " + e.getMessage());
            e.printStackTrace();
            mostrarAlertaError("Error al cargar la partida seleccionada");
        }
    }

}