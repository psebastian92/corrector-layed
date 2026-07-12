package ar.edu.fatima.layed;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * ============================================================
 * MaterialUnidades — carga los .txt del material de cada unidad
 * ============================================================
 *
 * QUÉ HACE:
 *   Lee C:/LAyED/materiales/u1.txt ... u5.txt y los guarda en memoria
 *   (se cargan la primera vez que se piden, después quedan cacheados).
 *
 * PARA QUÉ:
 *   El texto de la unidad se pega dentro del system prompt antes de
 *   mandarle el pedido a Groq. Así la IA corrige contra LO QUE SE ENSEÑÓ,
 *   no contra su conocimiento general.
 */
public class MaterialUnidades {

    private static final String CARPETA = "C:/LAyED/materiales/";

    /** Cache: material[0] = texto de u1.txt, etc. null = todavía no cargado. */
    private static final String[] material = new String[5];

    /**
     * Devuelve el texto completo del material de la unidad (1 a 5).
     * Si el archivo no existe, devuelve un aviso (así la IA no corrige
     * "contra la nada" sin que nos enteremos).
     */
    public static synchronized String getMaterial(int unidad) {
        if (unidad < 1 || unidad > 5) return "";
        int i = unidad - 1;

        if (material[i] == null) {
            try {
                // Files.readString lee TODO el archivo de una, en UTF-8.
                material[i] = Files.readString(
                        Paths.get(CARPETA + "u" + unidad + ".txt"),
                        StandardCharsets.UTF_8);
                System.out.println("[MaterialUnidades] Cargado u" + unidad + ".txt ("
                        + material[i].length() + " caracteres)");
            } catch (Exception e) {
                System.err.println("[MaterialUnidades] ERROR leyendo u" + unidad + ".txt: "
                        + e.getMessage());
                material[i] = "(MATERIAL NO DISPONIBLE — avisar al docente)";
            }
        }
        return material[i];
    }
}
