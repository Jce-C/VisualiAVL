package com.avlvisualizer.avlvisualizer.ui;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.paint.Color;
import javafx.geometry.Pos;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import com.avlvisualizer.avlvisualizer.models.ArbolAVL;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase PanelControles: Maneja todos los inputs y botones de la aplicación
 *
 * Funcionalidades:
 * - Insertar uno o múltiples valores (ej: 5,10,15)
 * - Eliminar uno o múltiples valores
 * - Buscar uno o múltiples valores (con colores)
 * - Limpiar el árbol
 */
public class PanelControles {

    private ArbolAVL arbol;
    private PrincipalUI principal;

    // Componentes de entrada
    private TextField inputInsertar;
    private TextField inputEliminar;
    private TextField inputBuscar;
    private Label labelOperaciones;
    private ListView<String> listaOperaciones;

    // ============ CONSTRUCTOR ============

    public PanelControles(ArbolAVL arbol, PrincipalUI principal) {
        this.arbol = arbol;
        this.principal = principal;
    }

    // ============ CREAR CONTROLES ============

    /**
     * Construye todo el panel de controles
     * @return VBox con todos los controles
     */
    public VBox crearControles() {
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(0));
        vbox.setStyle("-fx-background-color: #252526;");

        // Título
        Label titulo = new Label("⚙️ CONTROLES");
        titulo.setStyle("-fx-font-size: 13; -fx-text-fill: #007ACC; -fx-font-weight: bold;");

        Separator sep1 = new Separator();
        sep1.setStyle("-fx-text-fill: #444;");

        // Grupo Insertar
        VBox grupoInsertar = crearGrupoInsertar();

        // Grupo Eliminar
        VBox grupoEliminar = crearGrupoEliminar();

        // Grupo Buscar
        VBox grupoBuscar = crearGrupoBuscar();

        Separator sep2 = new Separator();
        sep2.setStyle("-fx-text-fill: #444;");

        // Botón Limpiar
        Button btnLimpiar = new Button("🗑️ LIMPIAR ÁRBOL");
        btnLimpiar.setPrefHeight(35);
        btnLimpiar.setStyle("-fx-font-size: 11; -fx-background-color: #6a9955; -fx-text-fill: white; -fx-font-weight: bold;");
        btnLimpiar.setOnAction(e -> limpiarArbol());

        // Estadísticas
        Label labelOps = new Label("OPERACIONES:");
        labelOps.setStyle("-fx-font-size: 11; -fx-text-fill: #888;");

        labelOperaciones = new Label("0");
        labelOperaciones.setStyle("-fx-font-size: 16; -fx-text-fill: #007ACC; -fx-font-weight: bold;");

        HBox hboxOps = new HBox(5);
        hboxOps.getChildren().addAll(labelOps, labelOperaciones);

        // Agregar todo al VBox principal
        vbox.getChildren().addAll(
                titulo,
                sep1,
                grupoInsertar,
                grupoEliminar,
                grupoBuscar,
                sep2,
                btnLimpiar,
                hboxOps
        );

        return vbox;
    }

    // ============ GRUPO INSERTAR ============

    private VBox crearGrupoInsertar() {
        VBox grupo = new VBox(6);

        Label label = new Label("📥 Insertar (ej: 5,10,15)");
        label.setStyle("-fx-font-size: 11; -fx-text-fill: #cccccc; -fx-font-weight: bold;");

        inputInsertar = new TextField();
        inputInsertar.setPromptText("Valores separados por coma");
        inputInsertar.setStyle("-fx-font-size: 11; -fx-padding: 8px; -fx-background-color: #1e1e1e; -fx-text-fill: #fff; -fx-border-color: #555;");

        Button btnInsertar = new Button("Insertar");
        btnInsertar.setPrefHeight(30);
        btnInsertar.setStyle("-fx-font-size: 11; -fx-background-color: #007ACC; -fx-text-fill: white; -fx-font-weight: bold;");
        btnInsertar.setOnAction(e -> insertarValores());

        grupo.getChildren().addAll(label, inputInsertar, btnInsertar);
        return grupo;
    }

    // ============ GRUPO ELIMINAR ============

    private VBox crearGrupoEliminar() {
        VBox grupo = new VBox(6);

        Label label = new Label("🗑️ Eliminar (ej: 10,20)");
        label.setStyle("-fx-font-size: 11; -fx-text-fill: #cccccc; -fx-font-weight: bold;");

        inputEliminar = new TextField();
        inputEliminar.setPromptText("Valores a eliminar");
        inputEliminar.setStyle("-fx-font-size: 11; -fx-padding: 8px; -fx-background-color: #1e1e1e; -fx-text-fill: #fff; -fx-border-color: #555;");

        Button btnEliminar = new Button("Eliminar");
        btnEliminar.setPrefHeight(30);
        btnEliminar.setStyle("-fx-font-size: 11; -fx-background-color: #f44747; -fx-text-fill: white; -fx-font-weight: bold;");
        btnEliminar.setOnAction(e -> eliminarValores());

        grupo.getChildren().addAll(label, inputEliminar, btnEliminar);
        return grupo;
    }

    // ============ GRUPO BUSCAR ============

    private VBox crearGrupoBuscar() {
        VBox grupo = new VBox(6);

        Label label = new Label("🔍 Buscar (ej: 5,15,20)");
        label.setStyle("-fx-font-size: 11; -fx-text-fill: #cccccc; -fx-font-weight: bold;");

        inputBuscar = new TextField();
        inputBuscar.setPromptText("Valores a buscar");
        inputBuscar.setStyle("-fx-font-size: 11; -fx-padding: 8px; -fx-background-color: #1e1e1e; -fx-text-fill: #fff; -fx-border-color: #555;");

        Button btnBuscar = new Button("Buscar");
        btnBuscar.setPrefHeight(30);
        btnBuscar.setStyle("-fx-font-size: 11; -fx-background-color: #dcdcaa; -fx-text-fill: #1e1e1e; -fx-font-weight: bold;");
        btnBuscar.setOnAction(e -> buscarValores());

        grupo.getChildren().addAll(label, inputBuscar, btnBuscar);
        return grupo;
    }

    // ============ ACCIONES DE LOS BOTONES ============

    /**
     * Inserta múltiples valores del input
     */
    private void insertarValores() {
        String input = inputInsertar.getText().trim();

        if (input.isEmpty()) {
            mostrarAlerta("Error", "Por favor ingresa valores", Alert.AlertType.WARNING);
            return;
        }

        try {
            int[] valores = parsearValores(input);

            if (valores.length == 0) {
                mostrarAlerta("Error", "No se ingresaron valores válidos", Alert.AlertType.WARNING);
                return;
            }

            // Insertar todos los valores
            List<Integer> insertados = arbol.insertarMultiples(valores);

            // Mensaje de confirmación
            String mensaje = "Se insertaron " + insertados.size() + " de " + valores.length + " valores";
            mostrarAlerta("Éxito", mensaje, Alert.AlertType.INFORMATION);

            // Limpiar input
            inputInsertar.clear();

            // Actualizar UI
            actualizarUI();

        } catch (NumberFormatException e) {
            mostrarAlerta("Error", "Por favor ingresa números válidos separados por coma", Alert.AlertType.ERROR);
        }
    }

    /**
     * Elimina múltiples valores del input
     * Si uno no existe, muestra error y NO elimina ninguno
     */
    private void eliminarValores() {
        String input = inputEliminar.getText().trim();

        if (input.isEmpty()) {
            mostrarAlerta("Error", "Por favor ingresa valores", Alert.AlertType.WARNING);
            return;
        }

        try {
            int[] valores = parsearValores(input);

            if (valores.length == 0) {
                mostrarAlerta("Error", "No se ingresaron valores válidos", Alert.AlertType.WARNING);
                return;
            }

            // Intentar eliminar todos
            boolean exitoso = arbol.eliminarMultiples(valores);

            if (exitoso) {
                String mensaje = "Se eliminaron " + valores.length + " valores";
                mostrarAlerta("Éxito", mensaje, Alert.AlertType.INFORMATION);
                inputEliminar.clear();
            } else {
                mostrarAlerta("Error", "Uno o más valores no existen en el árbol.\nNo se eliminó nada.", Alert.AlertType.ERROR);
                // El input se mantiene para que el usuario lo corrija
            }

            // Actualizar UI
            actualizarUI();

        } catch (NumberFormatException e) {
            mostrarAlerta("Error", "Por favor ingresa números válidos separados por coma", Alert.AlertType.ERROR);
        }
    }

    /**
     * Busca múltiples valores y los destaca con colores
     */
    private void buscarValores() {
        String input = inputBuscar.getText().trim();

        if (input.isEmpty()) {
            mostrarAlerta("Aviso", "Por favor ingresa valores a buscar", Alert.AlertType.WARNING);
            return;
        }

        try {
            int[] valores = parsearValores(input);

            if (valores.length == 0) {
                mostrarAlerta("Error", "No se ingresaron valores válidos", Alert.AlertType.WARNING);
                return;
            }

            // Buscar valores
            List<Integer> encontrados = arbol.buscarMultiples(valores);

            // Asignar colores a cada valor encontrado
            String[] colores = {"busqueda-color1", "busqueda-color2", "busqueda-color3", "busqueda-color4"};

            List<com.avlvisualizer.avlvisualizer.models.NodoAVL> todosNodos = arbol.obtenerTodosNodos();
            for (int i = 0; i < encontrados.size(); i++) {
                int valorBuscado = encontrados.get(i);
                String color = colores[i % colores.length];

                // Marcar el nodo con el color
                for (com.avlvisualizer.avlvisualizer.models.NodoAVL nodo : todosNodos) {
                    if (nodo.valor == valorBuscado) {
                        nodo.colorVisualizacion = color;
                    }
                }
            }

            String mensaje = "Encontrados " + encontrados.size() + " de " + valores.length + " valores";
            mostrarAlerta("Búsqueda", mensaje, Alert.AlertType.INFORMATION);

            inputBuscar.clear();

            // Actualizar UI con los colores
            actualizarUI();

        } catch (NumberFormatException e) {
            mostrarAlerta("Error", "Por favor ingresa números válidos separados por coma", Alert.AlertType.ERROR);
        }
    }

    /**
     * Limpia completamente el árbol
     */
    private void limpiarArbol() {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar");
        confirmacion.setHeaderText("¿Deseas limpiar el árbol?");
        confirmacion.setContentText("Se eliminarán todos los nodos.");

        if (confirmacion.showAndWait().isPresent() &&
                confirmacion.getResult() == ButtonType.OK) {

            arbol.limpiar();
            limpiarInputs();

            // LIMPIAR HISTORIAL
            if (principal.getListaHistorial() != null) {
                principal.getListaHistorial().getItems().clear();
                principal.getListaHistorial().getItems().add("(sin operaciones)");
            }

            actualizarUI();
            mostrarAlerta("Éxito", "Árbol limpiado", Alert.AlertType.INFORMATION);
        }
    }

    // ============ UTILIDADES ============

    /**
     * Parsea un string de valores separados por coma a array de int
     * Ejemplo: "5,10,15" → [5, 10, 15]
     */
    private int[] parsearValores(String input) {
        String[] partes = input.split(",");
        int[] valores = new int[partes.length];

        for (int i = 0; i < partes.length; i++) {
            valores[i] = Integer.parseInt(partes[i].trim());
        }

        return valores;
    }

    /**
     * Limpia todos los campos de entrada
     */
    private void limpiarInputs() {
        inputInsertar.clear();
        inputEliminar.clear();
        inputBuscar.clear();
    }

    /**
     * Actualiza toda la UI después de una operación
     */
    private void actualizarUI() {
        // 1. Redibujar el canvas
        if (principal.getPanelVisualizacion() != null) {
            principal.getPanelVisualizacion().redibujar();
        }

        // 2. Actualizar contador de operaciones
        actualizarContadorOperaciones();

        // 3. Actualizar historial en el panel derecho
        if (principal.getListaHistorial() != null) {
            principal.getListaHistorial().getItems().clear();
            java.util.List<String> ops = arbol.obtenerOperaciones();
            for (String op : ops) {
                principal.getListaHistorial().getItems().add(op);
            }
        }

        // 4. Guardar estado en el historial
        if (principal.getPanelVisualizacion() != null) {
            principal.getPanelVisualizacion().guardarEstadoActual();
        }
    }

    /**
     * Actualiza el contador de operaciones en la pantalla
     */
    private void actualizarContadorOperaciones() {
        int totalOps = arbol.obtenerOperaciones().size();
        labelOperaciones.setText(String.valueOf(totalOps));
    }

    /**
     * Muestra una alerta al usuario
     */
    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    public void actualizarContador(int nodos, int altura, String estado) {
        if (principal.getLabelNodos() != null) {
            principal.getLabelNodos().setText("NODOS: " + nodos);
        }
        if (principal.getLabelAltura() != null) {
            principal.getLabelAltura().setText("ALTURA: " + altura);
        }
        if (principal.getLabelEstado() != null) {
            principal.getLabelEstado().setText("ESTADO: " + estado);
        }
    }

    public void registrarOperacion(String operacion) {
        // Registrar una operación específica
        if (principal.getListaHistorial() != null) {
            principal.getListaHistorial().getItems().add(operacion);
        }
    }
}