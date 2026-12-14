package IESDONOSO.VisorImagen.Celia;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Aplicación de prueba del componente VisorImagen.
 *
 * Carga la única vista de la aplicación, conectado con el controlador
 * Para demostrar que el componente se puede usar desde fuera, el título de la ventana
 * se actualiza con el nombre del fichero cargado.
 *
 *
 * @author Celia
 * @version 1.0
 */
public class App extends Application {

    /** Título base de la ventana. */
    private static final String TITULO = "Visor de imágenes - Celia";


    /**
     * Punto de entrada de JavaFX: carga la vista {@code VisorImagen.fxml} y muestra la ventana.
     *
     * @param stage ventana principal que crea JavaFX
     * @throws IOException si no se encuentra o no se puede leer el FXML
     */
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("VisorImagen.fxml"));
        Parent raiz = loader.load();

        // El FXMLLoader crea el controlador indicado en el FXML; lo pedimos para usar el componente
        VisorImagenController visor = loader.getController();
        visor.getModelo().nombreArchivoProperty().addListener((obs, anterior, nuevo) ->
                stage.setTitle(nuevo.isEmpty() ? TITULO : TITULO + " - " + nuevo));

        stage.setTitle(TITULO);
        stage.setScene(new Scene(raiz, 640, 520));
        stage.setMinWidth(420);
        stage.setMinHeight(320);
        stage.show();
    }

    /**
     * Método main: arranca la aplicación JavaFX.
     *
     * @param args argumentos de la línea de comandos (no se usan)
     */
    public static void main(String[] args) {
        launch();
    }
}
