package controller;

import java.net.URL;
import java.util.Objects;
import java.util.ResourceBundle;

import application.App;
import enums.TipoJugador;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import model.Partida;

public class Jugador2Controller extends AppController{

    // Constantes para estilos
    private static final String  ESTILO_AZUL = "-fx-Text-Fill: #008dff;";
    private static final String  ESTILO_ROSA = "-fx-Text-Fill: #ff00e8;";
    private static final String  FONDO_AZUL = "-fx-background-color: #ADD8E6;";
    private static final String  FONDO_ROSA = "-fx-background-color: #FFC0CB;";

    // Recursos de imagen
    private Image                imagenX;
    private Image                imagenO;
    private Image                imagenJugadorCirculo;
    private Image                imagenJugadorEquis;

    // Estado del juego
    private String               nombreJugador1;
    private boolean              jugador1EligioX;
    private TipoJugador          tipoJuego;

    @FXML private ResourceBundle resources;
    @FXML private URL            location;
    @FXML private Button         botonIniciarJuego;
    @FXML private ImageView      vistaImagenJugador;
    @FXML private ImageView      vistaSimboloJugador;
    @FXML private Label          titulo;
    @FXML private Label          etiquetaCerrar;
    @FXML private Pane           panelFondo;
    @FXML private TextField      campoNombreJugador2;

    @FXML
    void cerrarAplicacion(MouseEvent event) {
        Platform.exit();
        System.exit(0);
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
    void iniciarJuego(ActionEvent event) {
        if (validarNombreJugador()) {
            String nombreJugador2 = campoNombreJugador2.getText().trim();
            cerrarVentanaActual(event);
            abrirTableroJuego(nombreJugador1, nombreJugador2);
        } else {
            mostrarAlertaYReiniciar("No ingresaste tu nombre, intenta de nuevo", event);
        }
    }

    private boolean validarNombreJugador() {
        return !campoNombreJugador2.getText().trim().isEmpty();
    }

    private void cerrarVentanaActual(ActionEvent event) {
        final Node nodo = (Node) event.getSource();
        final Stage ventana = (Stage) nodo.getScene().getWindow();
        ventana.close();
    }

    private void mostrarAlertaYReiniciar(String mensaje, ActionEvent event) {
        mostrarAlerta(mensaje);
        cerrarVentanaActual(event);
        reiniciarVentanaJugador2();
    }

    private void reiniciarVentanaJugador2() {
        try {
            FXMLLoader cargador = new FXMLLoader(App.class.getResource("Jugador2.fxml"));
            Scene escena = new Scene(cargador.load(), 420, 350);
            Stage ventana = new Stage();
            configurarVentana(ventana, escena);

            Jugador2Controller controlador = cargador.getController();
            controlador.inicializar(nombreJugador1, jugador1EligioX, tipoJuego);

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

    private void abrirTableroJuego(String nombreJugador1, String nombreJugador2) {
        try {
            FXMLLoader cargador = new FXMLLoader(App.class.getResource("tableroPantalla.fxml"));
            Scene escena = new Scene(cargador.load(), 400, 500);
            Stage ventana = new Stage();
            configurarVentana(ventana, escena);

            TableroController controlador = cargador.getController();
            controlador.inicializarJuegoJugadorVsJugador(nombreJugador1, nombreJugador2, jugador1EligioX);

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

    public void inicializar(String nombreJugador1, boolean jugador1EligioX, TipoJugador tipoJuego) {
        this.nombreJugador1 = nombreJugador1;
        this.jugador1EligioX = jugador1EligioX;
        this.tipoJuego = tipoJuego;
        configurarInterfazSegunSeleccion();
    }

    private void configurarInterfazSegunSeleccion() {
        // El segundo jugador tendrá el símbolo opuesto al primer jugador
        if (jugador1EligioX) {
            configurarJugadorO();
        } else {
            configurarJugadorX();
        }
    }

    private void configurarJugadorO() {
        titulo.setStyle(ESTILO_ROSA);
        vistaSimboloJugador.setImage(imagenO);
        vistaImagenJugador.setImage(imagenJugadorCirculo);
        botonIniciarJuego.setStyle(FONDO_ROSA);
    }

    private void configurarJugadorX() {
        titulo.setStyle(ESTILO_AZUL);
        vistaSimboloJugador.setImage(imagenX);
        vistaImagenJugador.setImage(imagenJugadorEquis);
        botonIniciarJuego.setStyle(FONDO_AZUL);
    }

    @FXML
    void initialize() {
        configurarCampoTexto();
        cargarImagenes();
    }

    private void configurarCampoTexto() {
        campoNombreJugador2.focusedProperty().addListener((observable, valorAnterior, valorNuevo) -> {
            if (valorNuevo && !campoNombreJugador2.getText().isBlank()) {
                campoNombreJugador2.setText("");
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

    public void cargarPartidaExistente(Partida partida, boolean jugadorEligioX, TipoJugador tipoJugador) {

    }
}
