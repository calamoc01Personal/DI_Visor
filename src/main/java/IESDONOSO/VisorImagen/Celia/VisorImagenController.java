package IESDONOSO.VisorImagen.Celia;

import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;

/**
 * <b>CONTROLADOR</b> del componente VisorImagen (el único controlador de la aplicación).
 * <p>
 * Une la <b>vista</b> ({@code VisorImagen.fxml}) con el <b>modelo</b> ({@link VisorImagenModelo}):
 * </p>
 * <ul>
 *     <li>Botón <i>Cargar imagen…</i> → abre un {@link FileChooser} y pide al modelo que cargue el fichero.</li>
 *     <li>Slider → cambia la escala del modelo (enlace bidireccional).</li>
 *     <li>Modelo → el {@link ImageView} muestra la imagen con el ancho
 *         {@code anchoOriginal × escala / 100}, conservando la proporción.</li>
 *     <li>Si la imagen no cabe, el {@link ScrollPane} muestra barras de desplazamiento.</li>
 * </ul>
 * <p>Ejemplo de uso desde otra clase:</p>
 * <pre>{@code
 * FXMLLoader loader = new FXMLLoader(VisorImagenController.class.getResource("VisorImagen.fxml"));
 * Parent visor = loader.load();
 * VisorImagenController ctrl = loader.getController();
 * ctrl.getModelo().setEscala(50);
 * }</pre>
 *
 * @author Celia
 * @version 1.0
 * @see VisorImagenModelo
 */
public class VisorImagenController {

    /** Nodo del componente raiz */
    @FXML private BorderPane raiz;
    /** Etiqueta superior con el nombre y tamaño del fichero. */
    @FXML private Label lblNombre;
    /** Contenedor con barras de desplazamiento. */
    @FXML private ScrollPane contenedor;
    /** Panel que centra la imagen dentro del contenedor. */
    @FXML private StackPane panelImagen;
    /** Nodo que dibuja la imagen. */
    @FXML private ImageView imgVista;
    /** Mensaje que se ve mientras no hay imagen. */
    @FXML private Label lblSinImagen;
    /** Botón para cargar una imagen del disco. */
    @FXML private Button btnCargar;
    /** Slider que modifica el tamaño de la imagen. */
    @FXML private Slider sldTamano;
    /** Etiqueta con el porcentaje actual. */
    @FXML private Label lblPorcentaje;

    /** Modelo con los datos del componente. */
    private final VisorImagenModelo modelo = new VisorImagenModelo();

    /** Carpeta en la que se abrió el último fichero, para que el diálogo empiece ahí. */
    private File ultimaCarpeta;

    /**
     * Constructor vacío
     */
    public VisorImagenController() {
    }

    /**
     * cuando ya ha creado todos los nodos marcados de FXML.
     * Se crean los enlace de bind.
     */
    @FXML
    private void initialize() {
        // Slider <-> escala del modelo
        sldTamano.setMin(VisorImagenModelo.ESCALA_MIN);
        sldTamano.setMax(VisorImagenModelo.ESCALA_MAX);
        sldTamano.valueProperty().bindBidirectional(modelo.escalaProperty());
        sldTamano.disableProperty().bind(modelo.imagenProperty().isNull());

        // hace la escala en porcentaje
        lblPorcentaje.textProperty().bind(Bindings.format("%.0f %%", modelo.escalaProperty()));

        //ImageView: muestra la imagen del modelo con el ancho según la escala
        imgVista.setPreserveRatio(true);
        imgVista.setSmooth(true);
        imgVista.imageProperty().bind(modelo.imagenProperty());
        imgVista.fitWidthProperty().bind(Bindings.createDoubleBinding(
                modelo::getAnchoMostrado, modelo.imagenProperty(), modelo.escalaProperty()));

        /* El panel interior ocupa como mínimo todo el hueco visible, así la imagen
             queda centrada cuando es pequeña y aparecen barras cuando es grande.*/
        panelImagen.minWidthProperty().bind(Bindings.createDoubleBinding(
                () -> contenedor.getViewportBounds().getWidth(), contenedor.viewportBoundsProperty()));
        panelImagen.minHeightProperty().bind(Bindings.createDoubleBinding(
                () -> contenedor.getViewportBounds().getHeight(), contenedor.viewportBoundsProperty()));

        // Mensaje "no hay imagen"
        lblSinImagen.visibleProperty().bind(modelo.imagenProperty().isNull());

        // Etiqueta superior: nombre y tamaño original
        lblNombre.textProperty().bind(Bindings.createStringBinding(() -> {
            Image img = modelo.getImagen();
            if (img == null) {
                return "Ninguna imagen cargada";
            }
            return String.format("%s  (%.0f × %.0f px)",
                    modelo.getNombreArchivo(), img.getWidth(), img.getHeight());
        }, modelo.imagenProperty(), modelo.nombreArchivoProperty()));
    }

    /**
     * Acción del botón <i>Cargar imagen…</i>: abre el diálogo de selección de ficheros
     * y, si el usuario elige uno, lo carga en el modelo.
     * Si el fichero no es una imagen válida, muestra un mensaje de error.
     */
    @FXML
    private void cargarImagen() {
        FileChooser selector = new FileChooser();
        selector.setTitle("Selecciona una imagen");
        selector.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Imágenes", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"),
                new FileChooser.ExtensionFilter("Todos los ficheros", "*.*"));
        if (ultimaCarpeta != null && ultimaCarpeta.isDirectory()) {
            selector.setInitialDirectory(ultimaCarpeta);
        }

        Window ventana = raiz.getScene() == null ? null : raiz.getScene().getWindow();
        File fichero = selector.showOpenDialog(ventana);
        if (fichero != null) {
            ultimaCarpeta = fichero.getParentFile();
            cargarImagen(fichero);
        }
    }

    /**
     * Carga una imagen sin abrir el diálogo (útil para usar el componente desde código).
     * Si falla, muestra una alerta de error.
     *
     * @param fichero fichero de imagen que se quiere mostrar
     * @return {@code true} si la imagen se cargó correctamente
     */
    public boolean cargarImagen(File fichero) {
        try {
            modelo.cargarImagen(fichero);
            contenedor.setHvalue(0.5);
            contenedor.setVvalue(0.5);
            return true;
        } catch (IllegalArgumentException ex) {
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Error");
            alerta.setHeaderText("No se pudo cargar la imagen");
            alerta.setContentText(ex.getMessage());
            alerta.showAndWait();
            return false;
        }
    }

    /**
     * Devuelve el modelo del componente, para leer o cambiar la imagen y la escala desde fuera.
     * @return el modelo
     */
    public VisorImagenModelo getModelo() {
        return modelo;
    }

    /**
     * Devuelve el nodo raíz del componente.
     * @return el {@link BorderPane} raíz
     */
    public BorderPane getRaiz() {
        return raiz;
    }
}
