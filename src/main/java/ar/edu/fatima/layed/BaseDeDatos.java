package ar.edu.fatima.layed;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

/**
 * ============================================================
 * BaseDeDatos — registro en MySQL (sesiones y respuestas)
 * ============================================================
 *
 * QUÉ HACE:
 *   Dos INSERT y nada más. Coherente con lo que definimos:
 *   - registrarSesion(): una fila cada vez que un alumno entra con DNI válido.
 *   - registrarRespuesta(): una fila cada vez que envía una respuesta a la IA
 *     (múltiples filas si reintenta la misma pregunta — es intencional).
 *
 * REQUISITO: el .jar de MySQL Connector/J tiene que estar en WEB-INF/lib.
 *   (Ver LEEME.txt para el paso a paso.)
 *
 * CREDENCIALES:
 *   Hardcodeadas por decisión del docente (el código no sale de su PC,
 *   y el server es de acceso restringido). Completá los dos valores de abajo.
 *   Sugerencia: usá un usuario MySQL exclusivo con permisos mínimos
 *   (INSERT + SELECT solo sobre layed_corrector, solo desde localhost).
 */
public class BaseDeDatos {

	 static {
	        try {
	            Class.forName("com.mysql.cj.jdbc.Driver");
	        } catch (ClassNotFoundException e) {
	            System.err.println("[BaseDeDatos] No se pudo cargar el driver JDBC: " + e.getMessage());
	        }
	    }
	
    // ============ COMPLETAR ANTES DE DEPLOYAR ============
    private static final String DB_USER = "layed_app";
    private static final String DB_PASS = "layed2026";
    // =====================================================

    /**
     * URL de conexión JDBC. Desglose de los parámetros:
     * - localhost:3306          → MySQL corre en el mismo server que Tomcat.
     * - layed_corrector         → la base que creaste con esquema.sql.
     * - useUnicode + utf8mb4    → tildes y ñ correctas.
     * - serverTimezone          → evita el error clásico de zona horaria
     *                             del driver de MySQL.
     */
    private static final String URL =
            "jdbc:mysql://localhost:3306/layed_corrector"
            + "?useUnicode=true&characterEncoding=UTF-8"
            + "&serverTimezone=America/Argentina/Buenos_Aires";

    /**
     * Registra un login exitoso en la tabla "sesiones".
     * La fecha_hora la pone MySQL solo (DEFAULT CURRENT_TIMESTAMP).
     *
     * Devuelve true si se insertó bien, false si hubo error.
     * (Si la BD falla, el alumno IGUAL puede usar la app: preferimos
     * que practique sin registro a que no pueda practicar.)
     */
    public static boolean registrarSesion(String dni, String nombreCompleto) {
        String sql = "INSERT INTO sesiones (dni, nombre_completo) VALUES (?, ?)";

        // try-with-resources: la conexión y el statement se CIERRAN SOLOS
        // al salir del bloque, incluso si algo explota. (Spoiler de la
        // unidad de excepciones: esto es un try-catch con superpoderes.)
        try (Connection con = DriverManager.getConnection(URL, DB_USER, DB_PASS);
             PreparedStatement ps = con.prepareStatement(sql)) {

            // PreparedStatement + los "?" evitan inyección SQL:
            // el valor va como DATO, nunca como parte del comando.
            ps.setString(1, dni);
            ps.setString(2, nombreCompleto);
            ps.executeUpdate();
            return true;

        } catch (Exception e) {
            System.err.println("[BaseDeDatos] Error registrando sesión: " + e.getMessage());
            return false;
        }
    }

    /**
     * Registra un envío de respuesta en la tabla "respuestas".
     * NO guardamos el texto: solo unidad + número de pregunta + quién.
     */
    public static boolean registrarRespuesta(String dni, int unidad, int numeroPregunta) {
        String sql = "INSERT INTO respuestas (dni, unidad, numero_pregunta) VALUES (?, ?, ?)";

        try (Connection con = DriverManager.getConnection(URL, DB_USER, DB_PASS);
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, dni);
            ps.setInt(2, unidad);
            ps.setInt(3, numeroPregunta);
            ps.executeUpdate();
            return true;

        } catch (Exception e) {
            System.err.println("[BaseDeDatos] Error registrando respuesta: " + e.getMessage());
            return false;
        }
    }
}
