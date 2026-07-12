package ar.edu.fatima.layed;

import java.io.IOException;
import java.io.PrintWriter;

import org.json.JSONObject;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * ============================================================
 * CorregirServlet — el corazón del sistema
 * ============================================================
 *
 * RUTA: POST /corregir
 * PARÁMETROS (formulario): unidad, pregunta (número), respuesta (texto)
 *
 * FLUJO COMPLETO DE UN PEDIDO:
 *   1. ¿Hay sesión? (¿se logueó?) → si no, 401 y afuera.
 *   2. ¿Unidad y número de pregunta son válidos? → si no, 400.
 *   3. ¿La respuesta pasa el filtro antivagancia? → si no, mensaje
 *      de empujón SIN llamar a la IA (nos ahorramos el pedido).
 *   4. Llamar a Groq con el material de la unidad + pregunta + respuesta.
 *   5. Registrar en MySQL que este alumno contestó esta pregunta.
 *   6. Devolver la devolución de la IA al navegador.
 */
@WebServlet("/corregir")
public class CorregirServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json; charset=UTF-8");
        JSONObject salida = new JSONObject();

        // ---- 1) Verificar sesión ----
        HttpSession sesion = request.getSession(false);
        if (sesion == null || sesion.getAttribute("alumno") == null) {
            response.setStatus(401);
            salida.put("ok", false);
            salida.put("error", "Tu sesión expiró. Volvé a ingresar con tu DNI.");
            try (PrintWriter out = response.getWriter()) { out.print(salida.toString()); }
            return;
        }
        ListaAlumnos.Alumno alumno = (ListaAlumnos.Alumno) sesion.getAttribute("alumno");

        // ---- 2) Validar unidad y número de pregunta ----
        int unidad, numeroPregunta;
        try {
            unidad = Integer.parseInt(request.getParameter("unidad"));
            numeroPregunta = Integer.parseInt(request.getParameter("pregunta"));
        } catch (Exception e) {
            response.setStatus(400);
            salida.put("ok", false);
            salida.put("error", "Datos del pedido inválidos.");
            try (PrintWriter out = response.getWriter()) { out.print(salida.toString()); }
            return;
        }

        // El server decide qué pregunta corresponde a ese número:
        // el texto NUNCA viene del navegador (nadie puede inventar preguntas).
        String textoPregunta = BancoPreguntas.getPregunta(unidad, numeroPregunta);
        if (textoPregunta == null) {
            response.setStatus(400);
            salida.put("ok", false);
            salida.put("error", "Esa pregunta no existe.");
            try (PrintWriter out = response.getWriter()) { out.print(salida.toString()); }
            return;
        }

        String respuestaAlumno = request.getParameter("respuesta");
        if (respuestaAlumno == null) respuestaAlumno = "";

        // ---- 3) Filtro antivagancia DEL LADO DEL SERVER ----
        // El system prompt ya tiene su cláusula, pero chequear acá primero
        // nos AHORRA el pedido a Groq (tokens y segundos) en los casos obvios.
        // Doble red: si algo se escapa de este filtro, lo agarra el prompt.
        String limpia = respuestaAlumno.trim();
        String sinEspacios = limpia.replaceAll("\\s", "");

        boolean esVaga =
                limpia.isBlank()
                || sinEspacios.length() < 15
                || limpia.equalsIgnoreCase("no se")
                || limpia.equalsIgnoreCase("no sé")
                || limpia.equalsIgnoreCase("ni idea")
                || limpia.equalsIgnoreCase("no me acuerdo");

        if (esVaga) {
            salida.put("ok", true);
            salida.put("vaga", true);  // el frontend puede mostrarlo distinto si quiere
            salida.put("devolucion",
                    "No hay respuesta que corregir todavía. Volvé al material de la Unidad "
                    + unidad + ", buscá lo que se pregunta, y probá de nuevo escribiendo con "
                    + "tus palabras lo que puedas. No importa si no está perfecto — importa "
                    + "que lo intentes.");
            // OJO: NO registramos en la BD — un envío vacío no cuenta como
            // "contestó la pregunta".
            try (PrintWriter out = response.getWriter()) { out.print(salida.toString()); }
            return;
        }

        // ---- 4) Llamar a la IA (esto tarda entre 3 y 8 segundos) ----
        String devolucion = ClienteIA.corregir(unidad, textoPregunta, respuestaAlumno);

        // ---- 5) Registrar el envío en MySQL ----
        // Solo si la corrección salió bien (no registramos errores de conexión).
        boolean correccionOk = !devolucion.startsWith("ERROR_CONFIG")
                && !devolucion.startsWith("No pude conectar")
                && !devolucion.startsWith("Hubo un problema")
                && !devolucion.startsWith("La IA está saturada");
        if (correccionOk) {
            BaseDeDatos.registrarRespuesta(alumno.dni, unidad, numeroPregunta);
        }

        // ---- 6) Devolver la devolución ----
        salida.put("ok", correccionOk);
        salida.put("devolucion", devolucion);

        try (PrintWriter out = response.getWriter()) {
            out.print(salida.toString());
        }
    }
}
