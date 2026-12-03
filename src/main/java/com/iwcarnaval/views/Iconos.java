package com.iwcarnaval.views;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Html;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Iconos vectoriales de la aplicación (Lucide, licencia ISC; ver {@code icons/LICENSE-lucide.txt}).
 *
 * <p>Cada icono es un fichero SVG de {@code META-INF/resources/icons}. Se inserta <b>en línea</b> para que
 * herede el color del texto ({@code currentColor}) y se lee una sola vez. Los iconos son decorativos
 * ({@code aria-hidden}): el significado lo da siempre el texto que los acompaña.</p>
 */
public final class Iconos {

    private static final Map<String, String> CACHE = new ConcurrentHashMap<>();

    private Iconos() {
    }

    /**
     * @param nombre nombre del fichero sin extensión, p. ej. {@code "trophy"}
     * @return componente con el icono en línea
     */
    public static Component de(String nombre) {
        return new Html("<span class=\"icono\" aria-hidden=\"true\">" + svg(nombre) + "</span>");
    }

    /**
     * @param modalidad modalidad
     * @return nombre del icono que la representa
     */
    public static String de(com.iwcarnaval.agrupacion.Modalidad modalidad) {
        return switch (modalidad) {
            case CHIRIGOTA -> "laugh";
            case COMPARSA -> "music";
            case CORO -> "users";
            case CUARTETO -> "users-round";
        };
    }

    private static String svg(String nombre) {
        return CACHE.computeIfAbsent(nombre, n -> {
            try (InputStream in = Iconos.class.getResourceAsStream("/META-INF/resources/icons/" + n + ".svg")) {
                if (in == null) {
                    throw new IllegalArgumentException("No existe el icono " + n);
                }
                String contenido = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                return contenido.replaceAll("(?s)<!--.*?-->", "")
                        .replaceAll("\\s(width|height|class)=\"[^\"]*\"", "")
                        .replaceAll("\\s+", " ").trim();
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
    }
}
