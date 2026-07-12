package ar.edu.fatima.layed;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;

import org.json.JSONArray;
import org.json.JSONObject;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * ============================================================
 * PreguntasServlet — entrega las preguntas de una unidad
 * ============================================================
 *
 * RUTA: GET /preguntas?unidad=N
 *
 * DEVUELVE (JSON):
 *   {
 *     "unidad": 3,
 *     "titulo": "Funciones en Java",
 *     "preguntas": ["texto 1", "texto 2", ...]
 *   }
 *
 * POR QUÉ LAS PREGUNTAS VIVEN EN EL SERVER Y NO EN EL HTML:
 *   Fuente única de verdad. Si algún día cambia una pregunta, se cambia
 *   en BancoPreguntas.java y TODOS los alumnos ven la nueva versión,
 *   sin tocar el frontend. Además, el registro en la BD guarda
 *   unidad + número: conviene que el server sea quien define qué
 *   pregunta corresponde a cada número.
 *
 * SEGURIDAD MÍNIMA:
 *   Este endpoint requiere sesión activa (haberse logueado antes).
 *   No es información sensible (las preguntas están en el PDF público),
 *   pero mantiene el flujo ordenado: sin login no se navega.
 */
@WebServlet("/preguntas")
public class PreguntasServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json; charset=UTF-8");
        JSONObject salida = new JSONObject();

        // ---- ¿Hay sesión? (getSession(false) = NO crear una nueva) ----
        if (request.getSession(false) == null
                || request.getSession(false).getAttribute("alumno") == null) {
            response.setStatus(401);  // 401 = "no autorizado"
            salida.put("ok", false);
            salida.put("error", "Tenés que ingresar con tu DNI primero.");
            try (PrintWriter out = response.getWriter()) { out.print(salida.toString()); }
            return;
        }

        // ---- Leer y validar el parámetro "unidad" ----
        int unidad;
        try {
            unidad = Integer.parseInt(request.getParameter("unidad"));
        } catch (Exception e) {
            // Si mandaron "unidad=hola" o nada, parseInt explota → 400.
            // (Try-catch para conversión de tipos: EL caso de uso legítimo.)
            response.setStatus(400);  // 400 = "pedido mal armado"
            salida.put("ok", false);
            salida.put("error", "Unidad inválida.");
            try (PrintWriter out = response.getWriter()) { out.print(salida.toString()); }
            return;
        }

        ArrayList<String> lista = BancoPreguntas.getPreguntas(unidad);
        if (lista == null) {
            response.setStatus(400);
            salida.put("ok", false);
            salida.put("error", "La unidad tiene que estar entre 1 y 5.");
            try (PrintWriter out = response.getWriter()) { out.print(salida.toString()); }
            return;
        }

        // ---- Armar la respuesta ----
        salida.put("ok", true);
        salida.put("unidad", unidad);
        salida.put("titulo", BancoPreguntas.getTitulo(unidad));
        salida.put("preguntas", new JSONArray(lista));

        try (PrintWriter out = response.getWriter()) {
            out.print(salida.toString());
        }
    }
}
