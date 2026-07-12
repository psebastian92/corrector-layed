package ar.edu.fatima.layed;

import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Properties;

/**
 * ============================================================
 * ListaAlumnos — carga y consulta el archivo alumnos.properties
 * ============================================================
 *
 * QUÉ HACE:
 *   Lee el archivo C:/LAyED/alumnos.properties UNA sola vez
 *   (la primera vez que alguien lo necesita) y lo guarda en memoria
 *   en un HashMap para consultas instantáneas.
 *
 * POR QUÉ UN HASHMAP (¡U4 en acción!):
 *   Necesitamos buscar POR CLAVE (el DNI) y obtener un VALOR (los datos
 *   del alumno). Es el caso de uso exacto del HashMap: acceso directo,
 *   sin recorrer ninguna lista.
 *
 * FORMATO DEL ARCHIVO (una línea por alumno):
 *   DNI=NombreCompleto|NombreDeUso|ApellidoCorto
 *   Ejemplo:
 *   49599670=Luis Joaquín Suleta Callasuca|Luis|Suleta
 */
public class ListaAlumnos {

    /** Ruta del archivo en el server. Java traduce las / a \ en Windows. */
    private static final String RUTA_ARCHIVO = "C:/LAyED/alumnos.properties";

    /**
     * El "diccionario" DNI → Alumno. Es static: existe UNA sola copia
     * compartida por todos los pedidos que lleguen al servidor.
     */
    private static HashMap<String, Alumno> alumnos = null;

    /**
     * Clase interna que representa a UN alumno.
     * (En 5to año esto sería una clase POO con getters; acá usamos
     * campos públicos para mantenerlo simple.)
     */
    public static class Alumno {
        public String dni;
        public String nombreCompleto;  // para el registro en la BD
        public String nombreUso;        // cómo se lo llama en clase
        public String apellidoCorto;    // para el saludo

        public Alumno(String dni, String nombreCompleto, String nombreUso, String apellidoCorto) {
            this.dni = dni;
            this.nombreCompleto = nombreCompleto;
            this.nombreUso = nombreUso;
            this.apellidoCorto = apellidoCorto;
        }
    }

    /**
     * Busca un alumno por DNI.
     * @return el Alumno si existe, o NULL si el DNI no está en la lista.
     *         (Igual que get() de HashMap: null = "no encontrado".)
     */
    public static Alumno buscarPorDni(String dni) {
        cargarSiHaceFalta();
        if (dni == null) return null;
        return alumnos.get(dni.trim());
    }

    /**
     * Carga el archivo la PRIMERA vez que se lo necesita.
     * Las siguientes llamadas no hacen nada (el HashMap ya está en memoria).
     *
     * "synchronized" evita que dos pedidos simultáneos lo carguen dos veces
     * (los Servlets atienden varios pedidos A LA VEZ, en hilos distintos).
     */
    private static synchronized void cargarSiHaceFalta() {
        if (alumnos != null) return;  // ya estaba cargado: no hacemos nada

        alumnos = new HashMap<>();
        Properties props = new Properties();

        try (InputStreamReader lector = new InputStreamReader(
                new FileInputStream(RUTA_ARCHIVO), StandardCharsets.UTF_8)) {

            // IMPORTANTE: usamos un Reader con UTF-8 explícito.
            // Si usáramos props.load(InputStream) directamente, Java leería
            // el archivo como ISO-8859-1 y las tildes llegarían rotas.
            props.load(lector);

            for (String dni : props.stringPropertyNames()) {
                String linea = props.getProperty(dni);
                // linea = "Nombre Completo|NombreUso|Apellido"
                String[] partes = linea.split("\\|");
                if (partes.length == 3) {
                    alumnos.put(dni.trim(), new Alumno(
                            dni.trim(),
                            partes[0].trim(),
                            partes[1].trim(),
                            partes[2].trim()
                    ));
                } else {
                    // Línea mal formada: la salteamos pero avisamos por consola
                    System.err.println("[ListaAlumnos] Línea mal formada para DNI " + dni);
                }
            }
            System.out.println("[ListaAlumnos] Cargados " + alumnos.size() + " alumnos.");

        } catch (Exception e) {
            // Si el archivo no existe o no se puede leer, dejamos el mapa
            // vacío: NADIE va a poder loguearse, y el error queda logueado.
            System.err.println("[ListaAlumnos] ERROR leyendo " + RUTA_ARCHIVO + ": " + e.getMessage());
        }
    }
}
