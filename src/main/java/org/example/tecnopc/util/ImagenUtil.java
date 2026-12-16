package org.example.tecnopc.util;

import javafx.scene.image.Image;
import org.example.tecnopc.model.ComponentePC;
import org.example.tecnopc.model.Procesador;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;

public class ImagenUtil {

    public static byte[] leerArchivo(File archivo) throws IOException {
        return Files.readAllBytes(archivo.toPath());
    }

    public static byte[] imagenPorDefecto(String tipo) throws IOException {
        String ruta = Procesador.TIPO.equals(tipo) ? "/images/procesador.png" : "/images/grafica.png";
        try (InputStream in = ImagenUtil.class.getResourceAsStream(ruta)) {
            return in.readAllBytes();
        }
    }

    public static Image cargar(ComponentePC componente) {
        byte[] bytes = componente.getImagen();
        if (bytes != null && bytes.length > 0) {
            return new Image(new ByteArrayInputStream(bytes));
        }
        try {
            return new Image(new ByteArrayInputStream(imagenPorDefecto(componente.getTipo())));
        } catch (IOException e) {
            return null;
        }
    }
}
