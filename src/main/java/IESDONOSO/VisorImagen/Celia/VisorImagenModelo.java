package IESDONOSO.VisorImagen.Celia;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.image.Image;

import java.io.File;

/**
 * <b>MODELO</b> del componente VisorImagen.
 * <p>
 * Guarda los datos del componente, sin saber nada de la interfaz gráfica:
 * </p>
 * <ul>
 *     <li>{@code imagen}: la imagen que se muestra (o {@code null} si todavía no hay ninguna).</li>
 *     <li>{@code escala}: el tamaño de la imagen en porcentaje (100 = tamaño original).
 *         Siempre queda dentro del rango [{@link #ESCALA_MIN}, {@link #ESCALA_MAX}].</li>
 *     <li>{@code nombreArchivo}: el nombre del fichero cargado, para mostrarlo en la vista.</li>
 * </ul>
 * <p>
 * Todos los datos son <i>propiedades JavaFX</i>, de modo que el controlador puede
 * enlazarlas ({@code bind}) con los nodos de la vista y la pantalla se actualiza sola.
 * </p>
 *
 * @author Celia
 * @version 1.0
 * @see VisorImagenController
 */
public class VisorImagenModelo {

    /** Escala mínima permitida, en porcentaje. */
    public static final double ESCALA_MIN = 10;

    /** Escala máxima permitida, en porcentaje. */
    public static final double ESCALA_MAX = 300;

    /** Escala inicial (tamaño original de la imagen), en porcentaje. */
    public static final double ESCALA_INICIAL = 100;

    /** Imagen mostrada; {@code null} mientras no se haya cargado ninguna. */
    private final ObjectProperty<Image> imagen = new SimpleObjectProperty<>(this, "imagen");

    /** Escala de la imagen en porcentaje. */
    private final DoubleProperty escala = new SimpleDoubleProperty(this, "escala", ESCALA_INICIAL);

    /** Nombre del fichero cargado (solo lectura desde fuera). */
    private final ReadOnlyStringWrapper nombreArchivo = new ReadOnlyStringWrapper(this, "nombreArchivo", "");

    /**
     * Crea un modelo vacío: sin imagen y con la escala al {@value #ESCALA_INICIAL} %.
     */
    public VisorImagenModelo() {
        // Si alguien asigna una escala fuera de rango, se corrige automáticamente.
        escala.addListener((obs, anterior, nueva) -> {
            double corregida = limitar(nueva.doubleValue());
            if (corregida != nueva.doubleValue()) {
                escala.set(corregida);
            }
        });
    }

    /**
     * Carga una imagen desde un fichero del disco y la convierte en la imagen actual.
     * La escala vuelve al {@value #ESCALA_INICIAL} %.
     *
     * @param fichero fichero de imagen (PNG, JPG, GIF o BMP)
     * @throws IllegalArgumentException si el fichero es {@code null}, no existe
     *                                  o no contiene una imagen válida
     */
    public void cargarImagen(File fichero) {
        if (fichero == null || !fichero.isFile()) {
            throw new IllegalArgumentException("El fichero no existe: " + fichero);
        }
        // Carga síncrona (backgroundLoading = false) para poder comprobar el error al momento.
        Image nueva = new Image(fichero.toURI().toString(), false);
        if (nueva.isError()) {
            throw new IllegalArgumentException("No se pudo leer la imagen: " + fichero.getName(),
                    nueva.getException());
        }
        setImagen(nueva);
        nombreArchivo.set(fichero.getName());
        setEscala(ESCALA_INICIAL);
    }

    /**
     * Calcula el ancho, en píxeles, con el que debe dibujarse la imagen
     * según la escala actual.
     *
     * @return ancho original × escala / 100, o {@code 0} si no hay imagen
     */
    public double getAnchoMostrado() {
        Image img = getImagen();
        return img == null ? 0 : img.getWidth() * getEscala() / 100.0;
    }

    /**
     * Indica si ya hay una imagen cargada.
     *
     * @return {@code true} si hay imagen
     */
    public boolean hayImagen() {
        return getImagen() != null;
    }

    /**
     * Ajusta un valor para que quede dentro de [{@link #ESCALA_MIN}, {@link #ESCALA_MAX}].
     *
     * @param valor valor que se quiere usar como escala
     * @return el mismo valor si está dentro del rango, o el límite más cercano
     */
    public static double limitar(double valor) {
        return Math.max(ESCALA_MIN, Math.min(ESCALA_MAX, valor));
    }

    // ------------------------------------------------------------ imagen

    /**
     * Devuelve la imagen actual.
     *
     * @return la imagen, o {@code null} si no hay ninguna
     */
    public Image getImagen() {
        return imagen.get();
    }

    /**
     * Cambia la imagen actual.
     *
     * @param img nueva imagen (puede ser {@code null} para vaciar el visor)
     */
    public void setImagen(Image img) {
        imagen.set(img);
        if (img == null) {
            nombreArchivo.set("");
        }
    }

    /**
     * Propiedad de la imagen, para enlazarla con un {@code ImageView}.
     *
     * @return la propiedad {@code imagen}
     */
    public ObjectProperty<Image> imagenProperty() {
        return imagen;
    }

    // ------------------------------------------------------------ escala

    /**
     * Devuelve la escala actual.
     *
     * @return escala en porcentaje
     */
    public double getEscala() {
        return escala.get();
    }

    /**
     * Cambia la escala. Si el valor está fuera de rango se ajusta al límite.
     *
     * @param porcentaje nueva escala en porcentaje (100 = tamaño original)
     */
    public void setEscala(double porcentaje) {
        escala.set(limitar(porcentaje));
    }

    /**
     * Propiedad de la escala, para enlazarla con un {@code Slider}.
     *
     * @return la propiedad {@code escala}
     */
    public DoubleProperty escalaProperty() {
        return escala;
    }

    // ------------------------------------------------------------ nombreArchivo

    /**
     * Devuelve el nombre del fichero cargado.
     *
     * @return nombre del fichero, o cadena vacía si no hay imagen
     */
    public String getNombreArchivo() {
        return nombreArchivo.get();
    }

    /**
     * Propiedad de solo lectura con el nombre del fichero cargado.
     *
     * @return la propiedad {@code nombreArchivo}
     */
    public ReadOnlyStringProperty nombreArchivoProperty() {
        return nombreArchivo.getReadOnlyProperty();
    }
}
