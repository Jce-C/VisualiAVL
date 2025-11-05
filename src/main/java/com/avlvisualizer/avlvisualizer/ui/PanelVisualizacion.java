package com.avlvisualizer.avlvisualizer.ui;

import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.util.Duration;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.geometry.Pos;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import com.avlvisualizer.avlvisualizer.models.ArbolAVL;
import com.avlvisualizer.avlvisualizer.models.NodoAVL;
import com.avlvisualizer.avlvisualizer.animaciones.AnimadorNodos;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class PanelVisualizacion {

    private ArbolAVL arbol;
    private PrincipalUI principal;
    private Pane pane;
    private AnimadorNodos animador;

    private Map<NodoAVL, Circle> circulos;
    private Map<NodoAVL, Text> textos;
    private Map<NodoAVL, Text> balanceTextos;
    private Map<Circle, NodoAVL> circuloNodoMap;

    private static final double RADIO = 25;
    private static final double ESPACIO_Y = 100;
    private static final Random random = new Random();

    private Label labelNodos;
    private Label labelAltura;
    private Label labelEstado;

    public PanelVisualizacion(ArbolAVL arbol, PrincipalUI principal) {
        this.arbol = arbol;
        this.principal = principal;
        this.animador = new AnimadorNodos(arbol);
        this.circulos = new HashMap<>();
        this.textos = new HashMap<>();
        this.balanceTextos = new HashMap<>();
        this.circuloNodoMap = new HashMap<>();
    }

    public Pane crearPanel() {
        pane = new Pane();
        pane.setStyle("-fx-background-color: #1a1a2e;");
        pane.setPrefHeight(700);
        pane.setMinHeight(600);

        javafx.animation.AnimationTimer timer = new javafx.animation.AnimationTimer() {
            @Override
            public void handle(long now) {
                redibujar();
            }
        };
        timer.start();

        return pane;
    }

    private double ultimoAncho = 0;
    private double ultimoAlto = 0;

    public void redibujar() {
        if (pane.getWidth() == 0 || pane.getHeight() == 0) {
            return;
        }

        actualizarContadores();

        // SI el árbol está vacío
        if (arbol.estaVacio()) {
            if (pane.getChildren().size() > 0 && pane.getChildren().get(0) instanceof Label) {
                return;
            }
            pane.getChildren().clear();
            circulos.clear();
            textos.clear();
            balanceTextos.clear();
            circuloNodoMap.clear();

            Label msg = new Label("Árbol vacío - Inserta valores");
            msg.setStyle("-fx-text-fill: #666; -fx-font-size: 18;");
            msg.setLayoutX(pane.getWidth() / 2 - 150);
            msg.setLayoutY(pane.getHeight() / 2 - 20);
            pane.getChildren().add(msg);
            return;
        }

        // CALCULAR offset adaptativo (SIEMPRE)
        int altura = arbol.raiz != null ? arbol.raiz.altura : 0;
        double offsetBase = pane.getWidth() / Math.pow(2, altura + 1);
        offsetBase = Math.max(offsetBase, 40);

        // DETECTAR cambio de tamaño de ventana
        boolean ventanaRedimensionada = (ultimoAncho != pane.getWidth() || ultimoAlto != pane.getHeight());
        ultimoAncho = pane.getWidth();
        ultimoAlto = pane.getHeight();

        // SI el árbol TIENE nodos pero los circulos están vacíos = PRIMERA VEZ
        if (circulos.isEmpty()) {
            pane.getChildren().clear();
            dibujarRamas(arbol.raiz, pane.getWidth() / 2, 50, offsetBase);
            dibujarNodos(arbol.raiz, pane.getWidth() / 2, 50, offsetBase);
        } else if (ventanaRedimensionada) {
            // La ventana cambió de tamaño
            pane.getChildren().clear();
            dibujarRamas(arbol.raiz, pane.getWidth() / 2, 50, offsetBase);

            actualizarNodosExistentes(arbol.raiz, pane.getWidth() / 2, 50, offsetBase);

            // Volver a agregar los Circles/Textos
            for (Circle circulo : circulos.values()) {
                if (!pane.getChildren().contains(circulo)) {
                    pane.getChildren().add(circulo);
                }
            }
            for (Text texto : textos.values()) {
                if (!pane.getChildren().contains(texto)) {
                    pane.getChildren().add(texto);
                }
            }
            for (Text textoBalance : balanceTextos.values()) {
                if (!pane.getChildren().contains(textoBalance)) {
                    pane.getChildren().add(textoBalance);
                }
            }
        } else {
            // Ventana NO cambió = solo actualizar (con offset recalculado)
            actualizarNodosExistentes(arbol.raiz, pane.getWidth() / 2, 50, offsetBase);
        }
    }



    /**
     * Actualiza nodos ya existentes SIN recrearlos
     * Preserva los eventos de mouse
     */

    private String generarColorAleatorioHex() {
        String[] colores = {
                "#FF6B6B",
                "#4ECDC4",
                "#45B7D1",
                "#FFA07A",
                "#98D8C8",
                "#F7DC6F",
                "#BB8FCE",
                "#85C1E2"
        };
        return colores[random.nextInt(colores.length)];
    }





    private void actualizarNodosExistentes(NodoAVL nodo, double x, double y, double offset) {
        if (nodo == null) return;

        actualizarNodosExistentes(nodo.izquierdo, x - offset, y + 100, offset / 2);
        actualizarNodosExistentes(nodo.derecho, x + offset, y + 100, offset / 2);

        // Obtener el Circle ya existente
        Circle circulo = circulos.get(nodo);
        if (circulo != null) {
            // Actualizar posición
            circulo.setCenterX(x);
            circulo.setCenterY(y);

// Actualizar color si cambió
            Color color = Color.web("#FFFF00"); // Color por defecto

            if (nodo.colorVisualizacion != null) {
                if (nodo.colorVisualizacion.startsWith("random-")) {
                    // Color aleatorio guardado
                    String colorHex = nodo.colorVisualizacion.substring(7); // Quitar "random-"
                    try {
                        color = Color.web(colorHex);
                    } catch (Exception ex) {
                        color = Color.web("#FFFF00");
                    }
                } else if (nodo.colorVisualizacion.equals("random")) {
                    // Primera vez - generar y guardar
                    String colorHex = generarColorAleatorioHex();
                    nodo.colorVisualizacion = "random-" + colorHex;
                    color = Color.web(colorHex);
                } else {
                    // Colores de búsqueda
                    switch (nodo.colorVisualizacion) {
                        case "busqueda-color1": color = Color.web("#ff6b6b"); break;
                        case "busqueda-color2": color = Color.web("#51cf66"); break;
                        case "busqueda-color3": color = Color.web("#ffd43b"); break;
                        case "busqueda-color4": color = Color.web("#a78bfa"); break;
                    }
                }
            }

            circulo.setFill(color);

            // Actualizar texto
            Text texto = textos.get(nodo);
            if (texto != null) {
                texto.setLayoutX(x - 8);
                texto.setLayoutY(y + 7);
            }

            // Actualizar balance
            Text textoBalance = balanceTextos.get(nodo);
            if (textoBalance != null) {
                textoBalance.setText(String.valueOf(nodo.obtenerBalanceFactor()));
                textoBalance.setLayoutX(x - 6);
                textoBalance.setLayoutY(y - 35);
            }
        }
    }

    private void actualizarContadores() {
        if (arbol.estaVacio()) {
            principal.getPanelControles().actualizarContador(0, 0, "Vacío");
            return;
        }

        int cantNodos = arbol.obtenerTodosNodos().size();
        int altura = arbol.raiz != null ? arbol.raiz.altura : 0;
        String estado = "Balanceado";

        principal.getPanelControles().actualizarContador(cantNodos, altura, estado);
    }

    private void dibujarRamas(NodoAVL nodo, double x, double y, double offset) {
        if (nodo == null) return;

        if (nodo.izquierdo != null) {
            double xIzq = x - offset;
            double yIzq = y + ESPACIO_Y;

            Line linea = new Line(x, y, xIzq, yIzq);
            linea.setStroke(Color.web("#00FF00"));
            linea.setStrokeWidth(2);
            pane.getChildren().add(linea);

            dibujarRamas(nodo.izquierdo, xIzq, yIzq, offset / 2);
        }

        if (nodo.derecho != null) {
            double xDer = x + offset;
            double yDer = y + ESPACIO_Y;

            Line linea = new Line(x, y, xDer, yDer);
            linea.setStroke(Color.web("#00FF00"));
            linea.setStrokeWidth(2);
            pane.getChildren().add(linea);

            dibujarRamas(nodo.derecho, xDer, yDer, offset / 2);
        }
    }

    private void dibujarNodos(NodoAVL nodo, double x, double y, double offset) {
        if (nodo == null) return;

        dibujarNodos(nodo.izquierdo, x - offset, y + ESPACIO_Y, offset / 2);
        dibujarNodos(nodo.derecho, x + offset, y + ESPACIO_Y, offset / 2);

        Color color = Color.web("#FFFF00");
        if (nodo.colorVisualizacion != null && !nodo.colorVisualizacion.equals("random")) {
            switch (nodo.colorVisualizacion) {
                case "busqueda-color1": color = Color.web("#ff6b6b"); break;
                case "busqueda-color2": color = Color.web("#51cf66"); break;
                case "busqueda-color3": color = Color.web("#ffd43b"); break;
                case "busqueda-color4": color = Color.web("#a78bfa"); break;
            }
        } else if (nodo.colorVisualizacion != null && nodo.colorVisualizacion.equals("random")) {
            color = generarColorAleatorio();
        }

        Circle circulo = new Circle(x, y, RADIO);
        circulo.setFill(color);
        circulo.setStroke(Color.web("#FFFFFF"));
        circulo.setStrokeWidth(2);

        Text texto = new Text(String.valueOf(nodo.valor));
        texto.setFont(new Font("Arial", 18));
        texto.setFill(Color.BLACK);
        texto.setTextAlignment(TextAlignment.CENTER);
        texto.setLayoutX(x - 8);
        texto.setLayoutY(y + 7);

        int balanceFactor = nodo.obtenerBalanceFactor();
        Text textoBalance = new Text(String.valueOf(balanceFactor));
        textoBalance.setFont(new Font("Arial", 12));
        textoBalance.setFill(Color.web("#FFD700"));
        textoBalance.setTextAlignment(TextAlignment.CENTER);
        textoBalance.setLayoutX(x - 6);
        textoBalance.setLayoutY(y - 35);

        pane.getChildren().addAll(circulo, texto, textoBalance);
        circulos.put(nodo, circulo);
        textos.put(nodo, texto);
        balanceTextos.put(nodo, textoBalance);
        circuloNodoMap.put(circulo, nodo);

        configurarEventosNodo(circulo, nodo);
    }

    private void configurarEventosNodo(Circle circulo, NodoAVL nodo) {
        circulo.setOnMouseEntered(event -> {
            mostrarTooltip(circulo, nodo);
        });

        circulo.setOnMouseExited(event -> {
            ocultarTooltip();
        });

        circulo.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.SECONDARY) {
                mostrarMenuContextual(circulo, nodo, event);
            }
        });
    }

    private void mostrarTooltip(Circle circulo, NodoAVL nodo) {
        int balance = nodo.obtenerBalanceFactor();
        String info = "Valor: " + nodo.valor + "\nAltura: " + nodo.altura + "\nBalance: " + balance;

        if (tooltipLabel == null) {
            tooltipLabel = new Label();
            tooltipLabel.setStyle("-fx-background-color: #2d2d2d; -fx-text-fill: #FFFFFF; " +
                    "-fx-border-color: #007ACC; -fx-border-width: 1; -fx-padding: 5;");
            tooltipLabel.setFont(new Font("Arial", 11));
            pane.getChildren().add(tooltipLabel);
        }

        tooltipLabel.setText(info);
        tooltipLabel.setLayoutX(circulo.getCenterX() + 35);
        tooltipLabel.setLayoutY(circulo.getCenterY() - 30);
        tooltipLabel.setVisible(true);
    }

    private Label tooltipLabel;

    private void ocultarTooltip() {
        if (tooltipLabel != null) {
            tooltipLabel.setVisible(false);
        }
    }

    private void mostrarMenuContextual(Circle circulo, NodoAVL nodo, MouseEvent event) {
        ContextMenu menu = new ContextMenu();

        MenuItem eliminar = new MenuItem("Eliminar");
        eliminar.setOnAction(e -> {
            arbol.eliminar(nodo.valor);
            principal.getPanelControles().registrarOperacion("Eliminado: " + nodo.valor);

            // IMPORTANTE: Limpiar los mapas para forzar recalcular posiciones
            circulos.clear();
            textos.clear();
            balanceTextos.clear();
            circuloNodoMap.clear();

            redibujar();
        });

        MenuItem cambiarColor = new MenuItem("Cambiar color");
        cambiarColor.setOnAction(e -> {
            String colorHex = generarColorAleatorioHex();
            nodo.colorVisualizacion = "random-" + colorHex;
            System.out.println("Color cambiado a: " + nodo.colorVisualizacion);
            redibujar();
        });

        menu.getItems().addAll(eliminar, cambiarColor);
        menu.show(circulo, event.getScreenX(), event.getScreenY());
    }

    private Color generarColorAleatorio() {
        Color[] colores = {
                Color.web("#FF6B6B"),
                Color.web("#4ECDC4"),
                Color.web("#45B7D1"),
                Color.web("#FFA07A"),
                Color.web("#98D8C8"),
                Color.web("#F7DC6F"),
                Color.web("#BB8FCE"),
                Color.web("#85C1E2")
        };
        return colores[random.nextInt(colores.length)];
    }

    public void guardarEstadoActual() {
        if (animador != null) {
            animador.guardarEstado("Op", "");
        }
    }

    public AnimadorNodos getAnimador() {
        return animador;
    }
}