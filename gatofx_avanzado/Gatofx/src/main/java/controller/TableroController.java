package controller;

import java.io.IOException;
import java.net.URL;
import java.util.Objects;
import java.util.ResourceBundle;

import DataBases.DBManager;
import application.App;
import enums.TipoJugador;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import model.ConfiguracionJuego;
import model.Jugador;

public class TableroController extends AppController {

    // Constantes
    private static final int     TAMAÑO_TABLERO                 = 3;
    private static final int     TAMAÑO_BOTON                   = 100;
    private static final int     TAMAÑO_IMAGEN                  = 80;
    private static final int     PUNTOS_PARA_GANAR              = 3;
    private static final int     MOVIMIENTOS_MINIMOS_PARA_GANAR = 3;
    private static final String  FIN_PARTIDA                    = "FP";
    private static final String  FIN_JUEGO                      = "FJ";
    private static final String  EMPATE                         = "E";



    // Modelo del juego
    private Jugador              jugador1;
    private Jugador              jugador2;
    private ConfiguracionJuego   configuracion;

    // Estado del juego
    private Button[][]           tablero;
    private String               jugadorActual;
    private String               ganador;
    private int                  movimientos;
    private boolean              juegoTerminado;

    // Recursos de imagen
    private Image                imagenX;
    private Image                imagenO;
    private Image                imagenAuxiliar;
    private Image                imagenJugadorX;
    private Image                imagenJugadorO;
    private Image                imgLadoDerecho;
    private Image                imgLadoIzquierdo;

    // Rutas de recursos de imagen
    private static final String  RUTA_IMAGEN_CIRCULO          = "/Images/Circulo.png";
    private static final String  RUTA_IMAGEN_EQUIS            = "/Images/Equis.png";
    private static final String  RUTA_IMAGEN_JUGADOR_CIRCULO  = "/Images/JugadorCirculo.png";
    private static final String  RUTA_IMAGEN_JUGADOR_EQUIS    = "/Images/JugadorEquis.png";
    private static final String  RUTA_IMAGEN_JUGADOR_AUXILIAR = "/Images/JugadorAuxillar.png";

    // Componentes FXML
    @FXML private ResourceBundle resources;
    @FXML private URL            location;
    @FXML private Button         botonJugarDeNuevo;
    @FXML private ImageView      imagenOJugador;
    @FXML private ImageView      imagenXJugador;
    @FXML private GridPane       gridTablero;
    @FXML private Label          labelCierre;
    @FXML private Label          labelNombreJugadorDos;
    @FXML private Label          labelNombreJugadorUno;
    @FXML private Label          labelPuntajeJugadorDos;
    @FXML private Label          labelPuntajeJugadorUno;
    @FXML private Label          labelTurno;
    @FXML private Button         btnMenuPrincipal;
    @FXML private Button         btnReiniciarJuego;
    @FXML private Button         btnGuardarPartida;



    public void inicializarJuegoJugadorVsJugador(String nombreJugador1, String nombreJugador2, boolean jugador1EligioX) {
        this.configuracion = new ConfiguracionJuego(nombreJugador1, nombreJugador2, jugador1EligioX, TipoJugador.JUGADOR_VS_JUGADOR);
        inicializarJugadores();
        inicializarTablero();
    }

    public void inicializarJuegoVsComputadora(String nombreJugador, boolean jugadorEligioX) {
        this.configuracion = new ConfiguracionJuego(nombreJugador, jugadorEligioX);
        inicializarJugadores();
        inicializarTablero();
    }

    private void inicializarJugadores() {
        jugador1 = new Jugador(configuracion.getNombreJugador1(), 0, 0, configuracion.isJugador1EligioX());

        if (configuracion.esJuegoContraComputadora()) {
            jugador2 = new Jugador("Computadora", !configuracion.isJugador1EligioX(), true);
        } else {
            jugador2 = new Jugador(configuracion.getNombreJugador2(), 0, 0, !configuracion.isJugador1EligioX());
        }

        actualizarInterfazJugadores();
    }

    private void actualizarInterfazJugadores() {
        labelNombreJugadorUno.setText(jugador1.getNombre());
        labelNombreJugadorDos.setText(jugador2.getNombre());
        labelPuntajeJugadorUno.setText("0");
        labelPuntajeJugadorDos.setText("0");
    }

    private void inicializarTablero() {
        tablero = new Button[TAMAÑO_TABLERO][TAMAÑO_TABLERO];
        jugadorActual = configuracion.getSimboloJugador1();
        ganador = "";
        movimientos = 0;
        juegoTerminado = false;

        actualizarTurno();
        gridTablero.setAlignment(Pos.CENTER);
        crearTablero();
    }

    private void crearTablero() {
        gridTablero.getChildren().clear();

        for (int fila = 0; fila < TAMAÑO_TABLERO; fila++) {
            for (int columna = 0; columna < TAMAÑO_TABLERO; columna++) {
                Button boton = crearBotonTablero();
                tablero[fila][columna] = boton;
                gridTablero.add(boton, columna, fila);

                configurarEventoBoton(boton);
            }
        }
    }

    private Button crearBotonTablero() {
        Button boton = new Button();
        boton.setPrefSize(TAMAÑO_BOTON, TAMAÑO_BOTON);
        return boton;
    }

    private void configurarEventoBoton(Button boton) {
        boton.setOnAction(event -> {
            if (juegoTerminado || !estaVacio(boton)) {
                return;
            }

            realizarMovimiento(boton);

            // Si es contra computadora y no ha terminado el juego, que juegue la computadora
            if (configuracion.esJuegoContraComputadora() && !juegoTerminado) {
                Platform.runLater(() -> realizarMovimientoComputadora());
            }
        });
    }

    private void realizarMovimiento(Button boton) {
        movimientos++;
        establecerImagenBoton(boton, jugadorActual);

        verificarEstadoJuego();

        if (!juegoTerminado) {
            cambiarTurno();
        }
    }

    private void realizarMovimientoComputadora() {
        Button botonLibre = encontrarBotonLibre();
        if (botonLibre != null) {
            realizarMovimiento(botonLibre);
        }
    }

    private void esperarMovimientoComputadora() {
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    private Button encontrarBotonLibre() {
        // Primero busca una jugada ganadora
        Button jugadaGanadora = encontrarJugadaGanadora(jugador2.getSimbolo());
        if (jugadaGanadora != null) {
            return jugadaGanadora;
        }

        // Luego busca bloquear una jugada ganadora del oponente
        Button jugadaBloqueo = encontrarJugadaGanadora(jugador1.getSimbolo());
        if (jugadaBloqueo != null) {
            return jugadaBloqueo;
        }

        // Si no hay jugadas críticas, elige una posición aleatoria
        for (int fila = 0; fila < TAMAÑO_TABLERO; fila++) {
            for (int columna = 0; columna < TAMAÑO_TABLERO; columna++) {
                if (estaVacio(tablero[fila][columna])) {
                    return tablero[fila][columna];
                }
            }
        }

        return null;
    }

    private Button encontrarJugadaGanadora(String simbolo) {
        // Verificar filas
        for (int fila = 0; fila < TAMAÑO_TABLERO; fila++) {
            Button botonGanador = verificarLineaGanadora(
                    tablero[fila][0], tablero[fila][1], tablero[fila][2], simbolo
            );
            if (botonGanador != null) return botonGanador;
        }

        // Verificar columnas
        for (int columna = 0; columna < TAMAÑO_TABLERO; columna++) {
            Button botonGanador = verificarLineaGanadora(
                    tablero[0][columna], tablero[1][columna], tablero[2][columna], simbolo
            );
            if (botonGanador != null) return botonGanador;
        }

        // Verificar diagonales
        Button botonGanador = verificarLineaGanadora(
                tablero[0][0], tablero[1][1], tablero[2][2], simbolo
        );
        if (botonGanador != null) return botonGanador;

        botonGanador = verificarLineaGanadora(
                tablero[0][2], tablero[1][1], tablero[2][0], simbolo
        );
        if (botonGanador != null) return botonGanador;

        return null;
    }

    private Button verificarLineaGanadora(Button b1, Button b2, Button b3, String simbolo) {
        String v1 = obtenerValorBoton(b1);
        String v2 = obtenerValorBoton(b2);
        String v3 = obtenerValorBoton(b3);

        // Dos del mismo símbolo y uno vacío
        if (v1.equals(simbolo) && v2.equals(simbolo) && v3.isEmpty()) return b3;
        if (v1.equals(simbolo) && v3.equals(simbolo) && v2.isEmpty()) return b2;
        if (v2.equals(simbolo) && v3.equals(simbolo) && v1.isEmpty()) return b1;

        return null;
    }

    private void verificarEstadoJuego() {
        if (movimientos >= MOVIMIENTOS_MINIMOS_PARA_GANAR) {
            ganador = determinarGanador();

            if (!ganador.isEmpty()) {
                finalizarJuego(ganador);
            } else if (movimientos >= TAMAÑO_TABLERO * TAMAÑO_TABLERO) {
                finalizarJuegoEmpate();
            }
        }
    }

    private void finalizarJuego(String simboloGanador) {
        juegoTerminado = true;
        deshabilitarTablero();

        Jugador jugadorGanador = simboloGanador.equals(jugador1.getSimbolo()) ? jugador1 : jugador2;
        actualizarPuntaje(jugadorGanador);

        if (jugadorGanador.getPuntaje() >= PUNTOS_PARA_GANAR) {
            finalizarPartida(jugadorGanador);
        } else {
            pantallaResultadoJuego(jugadorGanador, FIN_PARTIDA);
            reiniciarRonda();
        }
    }

    private void finalizarJuegoEmpate() {
        juegoTerminado = true;
        deshabilitarTablero();
        pantallaResultadoJuego(null, EMPATE);
        reiniciarRonda();
    }

    private void actualizarPuntaje(Jugador jugadorGanador) {
        jugadorGanador.incrementarPuntaje();

        if (jugadorGanador.equals(jugador1)) {
            labelPuntajeJugadorUno.setText(String.valueOf(jugadorGanador.getPuntaje()));
        } else {
            labelPuntajeJugadorDos.setText(String.valueOf(jugadorGanador.getPuntaje()));
        }
    }

    private void finalizarPartida(Jugador jugadorGanador) {
        jugadorGanador.incrementarJuegosGanados();
        pantallaResultadoJuego(jugadorGanador, FIN_JUEGO);
        botonJugarDeNuevo.setVisible(true);
        habilitarBotonGuardar();
        System.out.println(jugador1);
    }

    private void pantallaResultadoJuego(Jugador jugadorGanador, String queMostrar) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("information.fxml"));
            Parent root = loader.load();

            // Obtener el controlador DESPUÉS de cargar el FXML
            InformacionController infoController = loader.getController();

            // Configurar los datos
            if (jugadorGanador != null) {
                String nombreGanador  = jugadorGanador.getNombre();
                String simboloGanador = jugadorGanador.getSimbolo();
                infoController.setNombreGanador(nombreGanador);
                infoController.setSimboloGanador(simboloGanador);
                infoController.setQueMostrar(queMostrar);
                infoController.setTableroController(this); // Para futuras referencias
            } else {
                infoController.setQueMostrar(queMostrar);
                infoController.setTableroController(this);
            }

            // Configurar la pantalla DESPUÉS de establecer los datos
            infoController.configurarPantalla();

            Scene escena = new Scene(root, 400, 126);
            Stage ventana = new Stage();

            // Obtener la ventana principal actual
            Stage ventanaPrincipal = (Stage) gridTablero.getScene().getWindow();

            configurarVentanaInfo(escena, ventana, ventanaPrincipal);

        } catch (IOException e) {
            System.err.println("Error cargando FXML: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Error general: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void configurarVentanaInfo(Scene escena, Stage ventana, Stage ventanaPrincipal) {
        ventana.setScene(escena);

        // Configurar modalidad correctamente
        ventana.initModality(Modality.WINDOW_MODAL);
        ventana.initOwner(ventanaPrincipal);

        // Configurar estilo y propiedades
        ventana.initStyle(StageStyle.UNDECORATED);
        ventana.setResizable(false);
        ventana.setTitle("Resultado del Juego");

        // Centrar en relación a la ventana principal
        ventana.centerOnScreen();

        // Mostrar la ventana y darle enfoque
        ventana.show();
        ventana.requestFocus();
        ventana.toFront();
    }

    private void reiniciarRonda() {
        Platform.runLater(() -> {
            try {
                Thread.sleep(1500); // Pausa para que el usuario vea el resultado
                habilitarTablero();
                limpiarTablero();
                movimientos = 0;
                ganador = "";
                juegoTerminado = false;
                jugadorActual = configuracion.getSimboloJugador1(); // Siempre empieza el jugador 1
                actualizarTurno();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }

    private void cambiarTurno() {
        if (jugadorActual.equals(jugador1.getSimbolo())) {
            jugadorActual = jugador2.getSimbolo();
        } else {
            jugadorActual = jugador1.getSimbolo();
        }
        actualizarTurno();
    }

    private void actualizarTurno() {
        Jugador jugadorEnTurno = jugadorActual.equals(jugador1.getSimbolo()) ? jugador1 : jugador2;
        labelTurno.setText("Turno de: " + jugadorEnTurno.getNombre());

        actualizarimagenesJugadores();

        // Actualizar imágenes de jugadores basándose en quién está jugando actualmente
        if (jugadorEnTurno.equals(jugador1)) {
            // Es el turno del jugador1
            if (jugador1.getSimbolo().equals("X")) {
                imagenXJugador.setImage(imgLadoIzquierdo);
                imagenOJugador.setImage(imagenAuxiliar);
            } else {
                imagenXJugador.setImage(imgLadoIzquierdo);
                imagenOJugador.setImage(imagenAuxiliar);
            }
        } else {
            // Es el turno del jugador2
            if (jugador2.getSimbolo().equals("X")) {
                imagenXJugador.setImage(imagenAuxiliar);
                imagenOJugador.setImage(imgLadoDerecho);
            } else {
                imagenXJugador.setImage(imagenAuxiliar);
                imagenOJugador.setImage(imgLadoDerecho);
            }
        }
    }

    private void actualizarimagenesJugadores() {
        if(jugador1.getSimbolo().equals("X") && jugador2.getSimbolo().equals("O")) {
            imgLadoDerecho   = imagenJugadorO;
            imgLadoIzquierdo = imagenJugadorX;
        } else {
            imgLadoIzquierdo = imagenJugadorO;
            imgLadoDerecho   = imagenJugadorX;

        }
    }

    private void establecerImagenBoton(Button boton, String simbolo) {
        ImageView imageView = new ImageView();
        imageView.setFitWidth(TAMAÑO_IMAGEN);
        imageView.setFitHeight(TAMAÑO_IMAGEN);
        imageView.setPreserveRatio(true);

        if (simbolo.equals("X")) {
            imageView.setImage(imagenX);
        } else {
            imageView.setImage(imagenO);
        }

        boton.setGraphic(imageView);
        boton.setUserData(simbolo);
    }

    private boolean estaVacio(Button boton) {
        return boton.getUserData() == null;
    }

    private String obtenerValorBoton(Button boton) {
        return boton.getUserData() != null ? boton.getUserData().toString() : "";
    }

    private String determinarGanador() {
        // Verificar filas
        for (int fila = 0; fila < TAMAÑO_TABLERO; fila++) {
            if (sonIguales(obtenerValorBoton(tablero[fila][0]),
                    obtenerValorBoton(tablero[fila][1]),
                    obtenerValorBoton(tablero[fila][2]))) {
                return obtenerValorBoton(tablero[fila][0]);
            }
        }

        // Verificar columnas
        for (int columna = 0; columna < TAMAÑO_TABLERO; columna++) {
            if (sonIguales(obtenerValorBoton(tablero[0][columna]),
                    obtenerValorBoton(tablero[1][columna]),
                    obtenerValorBoton(tablero[2][columna]))) {
                return obtenerValorBoton(tablero[0][columna]);
            }
        }

        // Verificar diagonales
        if (sonIguales(obtenerValorBoton(tablero[0][0]),
                obtenerValorBoton(tablero[1][1]),
                obtenerValorBoton(tablero[2][2]))) {
            return obtenerValorBoton(tablero[1][1]);
        }

        if (sonIguales(obtenerValorBoton(tablero[0][2]),
                obtenerValorBoton(tablero[1][1]),
                obtenerValorBoton(tablero[2][0]))) {
            return obtenerValorBoton(tablero[1][1]);
        }

        return "";
    }

    private boolean sonIguales(String a, String b, String c) {
        return !a.isEmpty() && a.equals(b) && b.equals(c);
    }

    private void deshabilitarTablero() {
        for (int fila = 0; fila < TAMAÑO_TABLERO; fila++) {
            for (int columna = 0; columna < TAMAÑO_TABLERO; columna++) {
                tablero[fila][columna].setDisable(true);
            }
        }
    }

    private void habilitarTablero() {
        for (int fila = 0; fila < TAMAÑO_TABLERO; fila++) {
            for (int columna = 0; columna < TAMAÑO_TABLERO; columna++) {
                tablero[fila][columna].setDisable(false);
            }
        }
    }

    private void limpiarTablero() {
        for (int fila = 0; fila < TAMAÑO_TABLERO; fila++) {
            for (int columna = 0; columna < TAMAÑO_TABLERO; columna++) {
                tablero[fila][columna].setUserData(null);
                tablero[fila][columna].setGraphic(null);
            }
        }
    }

    private void mostrarAlerta(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setContentText(mensaje);
        alerta.setHeaderText(null);
        alerta.setTitle("TicTacToe");
        alerta.show();
    }

    // Eventos FXML

    @FXML
    void jugarDeNuevo(ActionEvent event) {
        // Reiniciar puntajes
        jugador1.reiniciarPuntaje();
        jugador2.reiniciarPuntaje();
        labelPuntajeJugadorUno.setText("0");
        labelPuntajeJugadorDos.setText("0");

        // Reiniciar juego
        reiniciarRonda();
        botonJugarDeNuevo.setVisible(false);
    }
    @FXML
    void regresarMenu(ActionEvent event) {
        try {
            final Node nodo = (Node) event.getSource();
            final Stage ventanaActual = (Stage) nodo.getScene().getWindow();
            ventanaActual.close();

            FXMLLoader cargador = new FXMLLoader(App.class.getResource("app.fxml"));
            Scene escena = new Scene(cargador.load(),420,350);
            Stage ventanPrincipal = new Stage();

            ventanPrincipal.setScene(escena);
            ventanPrincipal.centerOnScreen();
            ventanPrincipal.initStyle(StageStyle.UNDECORATED);
            ventanPrincipal.setResizable(false);
            ventanPrincipal.show();
        }catch (IOException e){
            System.err.println("Eror al regresar "+e.getMessage());
            e.printStackTrace();
        }
    }
    @FXML
    void reiniciarJuego(ActionEvent event) {
        reinicarEstadoCompleto();
        mostrarAlerta("Juego reinciado correctamente! Comenzando nueva partida");
    }
    @FXML
    void guardarPartida(ActionEvent event) {
        // Verificar que haya una partida para guardar (que haya terminado)
        if (!juegoTerminado) {
            mostrarAlerta("No se puede guardar una partida en curso. Termina la partida primero.");
            return;
        }

        // Determinar el ganador real de la partida
        String ganadorPartida;
        boolean esEmpate = false;

        // Verificar quién ganó la partida completa (el que llegó a PUNTOS_PARA_GANAR)
        if (jugador1.getPuntaje() >= PUNTOS_PARA_GANAR) {
            ganadorPartida = jugador1.getNombre();
        } else if (jugador2.getPuntaje() >= PUNTOS_PARA_GANAR) {
            ganadorPartida = jugador2.getNombre();
        } else {
            // Si ninguno llegó a los puntos para ganar, consideramos empate o partida incompleta
            ganadorPartida = "EMPATE";
            esEmpate = true;
        }

        // Determinar el tipo de juego
        String tipoJuego = configuracion.esJuegoContraComputadora() ? "VS_COMPUTADORA" : "JUGADOR_VS_JUGADOR";

        // Guardar la partida en la base de datos
        boolean partidaGuardada = DBManager.guardarPartida(
                jugador1.getNombre(),
                jugador2.getNombre(),
                ganadorPartida,
                esEmpate,
                tipoJuego
        );

        // Mostrar resultado al usuario
        if (partidaGuardada) {
            mostrarAlerta("¡Partida guardada exitosamente!");
            // Opcional: Deshabilitar el botón después de guardar para evitar duplicados
            btnGuardarPartida.setDisable(true);
        } else {
            mostrarAlerta("Error al guardar la partida. Inténtalo de nuevo.");
        }
    }

    // Méodo auxiliar para habilitar el botón de guardar cuando termine una partida
    private void habilitarBotonGuardar() {
        if (btnGuardarPartida != null) {
            btnGuardarPartida.setDisable(false);
        }
    }

    // Méodo auxiliar para deshabilitar el botón cuando se reinicie el juego
    private void deshabilitarBotonGuardar() {
        if (btnGuardarPartida != null) {
            btnGuardarPartida.setDisable(true);
        }
    }

    private void reinicarEstadoCompleto() {
        juegoTerminado = false;

        jugador1.reiniciarPuntaje();
        jugador2.reiniciarPuntaje();


        labelPuntajeJugadorUno.setText("0");
        labelPuntajeJugadorDos.setText("0");


        limpiarTablero();
        habilitarTablero();


        movimientos = 0;
        ganador = "";
        jugadorActual = configuracion.getSimboloJugador1(); // Siempre empieza el jugador 1


        actualizarTurno();
        botonJugarDeNuevo.setVisible(false);
        deshabilitarBotonGuardar();

        System.out.println("Juego reiniciado completamente");
    }


    @FXML
    void cerrar(MouseEvent event) {
        Platform.exit();
        System.exit(0);
    }

    @FXML
    void entrarRaton(MouseEvent event) {
        labelCierre.setStyle("-fx-text-fill:red");
    }

    @FXML
    void salirRaton(MouseEvent event) {
        labelCierre.setStyle("-fx-text-fill:black");
    }

    @FXML
    void initialize() {
        cargarImagenes();
        botonJugarDeNuevo.setVisible(false);

        if (btnReiniciarJuego != null){
            btnReiniciarJuego.setVisible(true);
        }
        deshabilitarBotonGuardar();
    }

    private void cargarImagenes() {
        try {
            imagenO        = new Image(Objects.requireNonNull(
                    getClass().getResourceAsStream(RUTA_IMAGEN_CIRCULO)));
            imagenX        = new Image(Objects.requireNonNull(
                    getClass().getResourceAsStream(RUTA_IMAGEN_EQUIS)));
            imagenJugadorO = new Image(Objects.requireNonNull(
                    getClass().getResourceAsStream(RUTA_IMAGEN_JUGADOR_CIRCULO)));
            imagenJugadorX = new Image(Objects.requireNonNull(
                    getClass().getResourceAsStream(RUTA_IMAGEN_JUGADOR_EQUIS)));
            imagenAuxiliar = new Image(Objects.requireNonNull(
                    getClass().getResourceAsStream(RUTA_IMAGEN_JUGADOR_AUXILIAR)));
        } catch (Exception e) {
            System.err.println("Error cargando imágenes: " + e.getMessage());
        }
    }

}