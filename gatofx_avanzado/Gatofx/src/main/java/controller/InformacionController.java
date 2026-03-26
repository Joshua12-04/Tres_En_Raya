package controller;

import java.net.URL;
import java.util.Objects;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

public class InformacionController {
    // Constantes
    private static final int     PUNTOS_PARA_GANAR              = 3;
    private static final String  FIN_PARTIDA                    = "FP";
    private static final String  FIN_JUEGO                      = "FJ";
    private static final String  EMPATE                         = "E";

    // Rutas de recursos de imagen
    private static final String  RUTA_IMAGEN_CIRCULO            = "/Images/Circulo.png";
    private static final String  RUTA_IMAGEN_EQUIS              = "/Images/Equis.png";
    private static final String  RUTA_IMAGEN_JUGADOR_AUXILIAR   = "/Images/JugadorAuxillar.png";

    // Recursos Imagenes
    private Image                imagenX;
    private Image                imagenO;
    private Image                imagenAuxiliar;

    // Estado del juego
    private String               nombreGanador;
    private String               simboloGanador;
    private String               queMostrar;

    // Controladores adicionales
    private TableroController    tableroController;

    // Componentes FXML
    @FXML private ResourceBundle resources;
    @FXML private URL            location;
    @FXML private Button         botonContinuar;
    @FXML private ImageView      imagenMensaje;
    @FXML private Label          labelMensaje;

    @FXML
    void seguirJugando(ActionEvent event) {
        System.out.println("Seguir jugando presionado");
        cerrarVentanaActual(event);
    }

    private void cerrarVentanaActual(ActionEvent event) {
        final Node nodo = (Node) event.getSource();
        final Stage ventana = (Stage) nodo.getScene().getWindow();
        ventana.close();
    }

    @FXML
    void initialize() {
        try {
            imagenO = new Image(Objects.requireNonNull(
                    getClass().getResourceAsStream(RUTA_IMAGEN_CIRCULO)));
            imagenX = new Image(Objects.requireNonNull(
                    getClass().getResourceAsStream(RUTA_IMAGEN_EQUIS)));
            imagenAuxiliar = new Image(Objects.requireNonNull(
                    getClass().getResourceAsStream(RUTA_IMAGEN_JUGADOR_AUXILIAR)));
        } catch (Exception e) {
            System.err.println("Error al cargar las imágenes: " + e.getMessage());
            e.printStackTrace();
        }

    }

    // Métdo para configurar la pantalla después de cargar el FXML
    public void configurarPantalla() {
            if (this.queMostrar.equals(FIN_PARTIDA)) {
                resultadoPartida();
            } else if (this.queMostrar.equals(FIN_JUEGO)) {
                resultadoJuego();
            } else {
                empate();
            }
    }

    private void empate() {
        labelMensaje.setText("¡Fue Un Empate!");
        imagenMensaje.setImage(imagenAuxiliar);
    }

    private void resultadoJuego() {
        labelMensaje.setText("¡Ganó el Juego " + this.nombreGanador + "! \n" +
                "¡Bien ha ganado con " + PUNTOS_PARA_GANAR +"!");
        if (this.simboloGanador.equals("X")) {
            imagenMensaje.setImage(imagenX);
        } else {
            imagenMensaje.setImage(imagenO);
        }
    }

    private void resultadoPartida() {
        labelMensaje.setText("¡Ganó " + this.nombreGanador + "! ¡Bien ahí " + this.simboloGanador + "!");
        if (this.simboloGanador.equals("X")) {
            imagenMensaje.setImage(imagenX);
        } else {
            imagenMensaje.setImage(imagenO);
        }
    }

    //Getters y Setters
    public String getNombreGanador() {
        return nombreGanador;
    }

    public void setNombreGanador(String nombreGanador) {
        this.nombreGanador = nombreGanador;
    }

    public void setTableroController(TableroController tableroController) {
        this.tableroController = tableroController;
    }

    public String getSimboloGanador() {
        return simboloGanador;
    }

    public void setSimboloGanador(String simboloGanador) {
        this.simboloGanador = simboloGanador;
    }

    public String getQueMostrar() {
        return queMostrar;
    }

    public void setQueMostrar(String queMostrar) {
        this.queMostrar = queMostrar;
    }
}