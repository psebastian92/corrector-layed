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
 * LoginServlet — la puerta de entrada
 * ============================================================
 *
 * RUTA: POST /login      (la anotación @WebServlet define la URL;
 *                         con Tomcat 10 no hace falta web.xml)
 *
 * FLUJO:
 *   1. Recibe el DNI que el alumno escribió en la pantalla 1.
 *   2. Lo busca en alumnos.properties (vía ListaAlumnos).
 *   3. Si NO está → responde error, NO registra nada, NO deja pasar.
 *   4. Si está → crea la SESIÓN (HttpSession), registra el login en MySQL
 *      y devuelve el nombre para el saludo.
 *
 * ¿QUÉ ES HttpSession?
 *   Es la "pulserita del boliche": el server le da al navegador una marca
 *   (una cookie con un ID) y a partir de ahí sabe que los próximos pedidos
 *   vienen del mismo alumno, sin que tenga que mandar el DNI cada vez.
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Los formularios web viajan en UTF-8: hay que decírselo al request
        // ANTES de leer cualquier parámetro, o las tildes llegan rotas.
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json; charset=UTF-8");

        String dni = request.getParameter("dni");
        JSONObject salida = new JSONObject();

        // ---- Buscar en la lista oficial ----
        ListaAlumnos.Alumno alumno = ListaAlumnos.buscarPorDni(dni);

        if (alumno == null) {
            // DNI desconocido → rechazar. Sin registro, sin sesión.
            salida.put("ok", false);
            salida.put("error", "Ese DNI no figura en la lista de 4° TC. Revisalo y probá de nuevo.");
        } else {
            // DNI válido → crear la sesión y guardar al alumno en ella.
            HttpSession sesion = request.getSession(true);
            sesion.setAttribute("alumno", alumno);

            // Registrar el login en MySQL (si la BD falla, igual lo dejamos
            // pasar: mejor que practique sin registro a que no practique).
            BaseDeDatos.registrarSesion(alumno.dni, alumno.nombreCompleto);

            salida.put("ok", true);
            salida.put("nombre", alumno.nombreUso);
            salida.put("apellido", alumno.apellidoCorto);
        }

        try (PrintWriter out = response.getWriter()) {
            out.print(salida.toString());
        }
    }
}
