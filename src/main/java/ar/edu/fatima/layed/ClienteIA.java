package ar.edu.fatima.layed;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * ============================================================ ClienteIA — el
 * puente entre nuestro Servlet y la IA
 * ============================================================
 *
 * Es la MISMA técnica que usamos en el programa de consola de la U5, adaptada
 * al server: 1. Armar el JSON del pedido (con org.json, para no pelear con
 * comillas). 2. Mandarlo por HTTP POST con HttpClient (viene con Java desde la
 * v11). 3. Navegar el JSON de la respuesta: choices → 0 → message → content.
 *
 * ------------------------------------------------------------ NOVEDAD: CADENA
 * DE PROVEEDORES (plan A y plan B)
 * ------------------------------------------------------------ Groq tiene un
 * límite gratuito de tokens por día. Si 27 alumnos practican a la vez la noche
 * antes de la prueba, ese límite se puede agotar — y la app quedaría muerta
 * justo cuando más la necesitan.
 *
 * Solución: si Groq falla, PROBAMOS CON MISTRAL automáticamente. El alumno no
 * se entera de nada: recibe su devolución igual.
 *
 * ¿Por qué se puede hacer así de fácil? Porque las dos APIs hablan el MISMO
 * idioma (el formato que popularizó OpenAI). Mismo cuerpo JSON, mismo camino
 * para leer la respuesta. Lo ÚNICO que cambia es la URL, la clave y el modelo.
 * Por eso alcanza con una clase Proveedor de tres campos.
 *
 * (Dato para la clase: esto se llama "degradación elegante". El sistema no se
 * cae del todo cuando algo falla: baja un escalón y sigue funcionando.)
 *
 * ------------------------------------------------------------ LAS API KEYS
 * viven en variables de entorno del sistema, NUNCA en el código:
 * GROQ_API_KEY_CORRECTOR_LAYED MISTRAL_API_KEY_CORRECTOR_LAYED Si la de Mistral
 * no está definida, el respaldo simplemente se saltea: la app sigue andando
 * solo con Groq.
 *
 * REQUISITO: el .jar de org.json en WEB-INF/lib (ver LEEME.txt).
 */
public class ClienteIA {

	/**
	 * Un proveedor de IA: dónde pegarle, con qué clave y con qué modelo. (Una clase
	 * chiquita adentro de otra: se llama "clase anidada". La usamos porque solo
	 * tiene sentido dentro de ClienteIA.)
	 */
	private static class Proveedor {
		final String nombre; // para los logs
		final String url;
		final String modelo;
		final String nombreVariable; // la variable de entorno con la clave

		Proveedor(String nombre, String url, String modelo, String nombreVariable) {
			this.nombre = nombre;
			this.url = url;
			this.modelo = modelo;
			this.nombreVariable = nombreVariable;
		}
	}

	/**
	 * LA CADENA DE RESPALDO, en orden de preferencia. Se prueban de arriba hacia
	 * abajo hasta que uno funcione.
	 *
	 * Groq va primero porque es MUCHO más rápido (responde en 2-3 segundos).
	 * Mistral es el paracaídas: más lento, pero su límite mensual de tokens es
	 * enorme. Si querés agregar un tercero, lo sumás acá y listo: el resto del
	 * código no se toca.
	 */
	/**
     * LA CADENA DE RESPALDO, en orden de preferencia.
     * Se prueban de arriba hacia abajo hasta que uno funcione.
     *
     * El orden NO es por precio: es por qué tan bien sigue las instrucciones.
     * Un modelo que regala la respuesta correcta es peor que no tener corrector.
     */
    private static final Proveedor[] CADENA = {

        // 1) EL BUENO. Razonamiento + structured outputs. 4x más barato que
        //    el Llama 70b y sigue mejor el prompt de cuatro bloques.
        new Proveedor("Plan A",
                      "https://api.groq.com/openai/v1/chat/completions",
                      "openai/gpt-oss-120b",
                      "GROQ_API_KEY_CORRECTOR_LAYED"),

        // 2) EL DE SIEMPRE. Ya sabemos que corrige bien con nuestro prompt.
        //    Los límites de Groq son POR MODELO: si se agota el 120b,
        //    este todavía tiene cuota propia.
        new Proveedor("Plan B",
                      "https://api.groq.com/openai/v1/chat/completions",
                      "llama-3.3-70b-versatile",
                      "GROQ_API_KEY_CORRECTOR_LAYED"),

        // 3) TERCER MODELO DE GROQ, otra cuota más. También tiene razonamiento.
        //    Si los dos de arriba se agotaron, este sigue en pie.
        new Proveedor("Plan C",
                      "https://api.groq.com/openai/v1/chat/completions",
                      "qwen/qwen3-32b",
                      "GROQ_API_KEY_CORRECTOR_LAYED"),

        // 4) OTRA EMPRESA. El paracaídas de verdad: si Groq entero se cae
        //    (o si su límite es por organización y no por modelo), Mistral
        //    sigue vivo. Usamos el LARGE, no el small: el chico regalaba
        //    la respuesta correcta en el bloque de redacción.
        new Proveedor("Plan D",
                      "https://api.mistral.ai/v1/chat/completions",
                      "mistral-large-latest",
                      "MISTRAL_API_KEY_CORRECTOR_LAYED")
    };

	/**
	 * Un solo HttpClient para toda la app (crearlo es caro; reusarlo, gratis).
	 */
	private static final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

	/**
	 * Envía la pregunta + la respuesta del alumno a la IA y devuelve la devolución
	 * como texto plano.
	 *
	 * Recorre la CADENA de proveedores: si el primero falla, prueba el siguiente.
	 * Solo devuelve error si fallaron TODOS.
	 */
	public static String corregir(int unidad, String textoPregunta, String respuestaAlumno) {

		// El cuerpo del pedido es IDÉNTICO para todos los proveedores
		// (formato compatible con OpenAI), así que lo armamos UNA sola vez,
		// afuera del bucle. Solo hay que cambiarle el nombre del modelo.
		JSONObject cuerpo = armarCuerpo(unidad, textoPregunta, respuestaAlumno);

		boolean huboAlgunaClave = false;

		// ---- Recorremos la cadena: plan A, plan B, plan C... ----
		for (Proveedor p : CADENA) {

			String apiKey = System.getenv(p.nombreVariable);

			// Sin clave configurada → este proveedor no existe para nosotros.
			// No es un error: puede que ni siquiera hayas dado de alta el respaldo.
			if (apiKey == null || apiKey.isBlank()) {
				System.out.println("[ClienteIA] " + p.nombre + " sin clave (" + p.nombreVariable + "). Lo salteo.");
				continue;
			}
			huboAlgunaClave = true;

			// Le ponemos al cuerpo el modelo de ESTE proveedor.
			cuerpo.put("model", p.modelo);

			String devolucion = intentarCon(p, apiKey, cuerpo);

			if (devolucion != null) {
				// ¡Funcionó! Devolvemos y no probamos los que siguen.
				System.out.println("[ClienteIA] Corrección resuelta por " + p.nombre + ".");
				return devolucion;
			}

			// Si llegamos acá, este proveedor falló. El for sigue con el próximo.
			System.err.println("[ClienteIA] " + p.nombre + " falló. Paso al siguiente.");
		}

		// ---- Si salimos del for, es que NINGUNO anduvo ----
		if (!huboAlgunaClave) {
			System.err.println("[ClienteIA] No hay NINGUNA clave de IA configurada.");
			return "El servidor no tiene configurada la clave de la IA. Avisale al profe.";
		}

		return "En este momento no puedo conectar con la IA. "
				+ "Guardá tu respuesta en un archivo aparte y probá de nuevo en un rato.";
	}

	/**
	 * Intenta UNA corrección con UN proveedor.
	 *
	 * @return la devolución si salió bien, o null si falló (null es la señal de
	 *         "probá con el siguiente").
	 */
	private static String intentarCon(Proveedor p, String apiKey, JSONObject cuerpo) {
		try {
			HttpRequest pedido = HttpRequest.newBuilder().uri(URI.create(p.url))
					.header("Content-Type", "application/json").header("Authorization", "Bearer " + apiKey)
					.timeout(Duration.ofSeconds(45)) // la IA puede tardar
					.POST(HttpRequest.BodyPublishers.ofString(cuerpo.toString())).build();

			HttpResponse<String> respuesta = http.send(pedido, HttpResponse.BodyHandlers.ofString());

			// ---- ¿Salió bien? (200 = OK en HTTP) ----
			if (respuesta.statusCode() != 200) {
				System.err.println(
						"[ClienteIA] " + p.nombre + " devolvió " + respuesta.statusCode() + ": " + respuesta.body());
				// 429 = sin cuota. 5xx = el proveedor se cayó.
				// En cualquier caso: null → que pruebe el siguiente.
				return null;
			}

			// ---- Navegar el JSON: choices → 0 → message → content ----
			// (El mismo camino en capas que practicamos en la U5.)
			JSONObject json = new JSONObject(respuesta.body());
			String contenido = json.getJSONArray("choices").getJSONObject(0).getJSONObject("message")
					.getString("content");

			// Una respuesta vacía es tan inútil como un error: probamos el siguiente.
			if (contenido == null || contenido.isBlank())
				return null;

			return contenido;

		} catch (Exception e) {
			// Sin internet, timeout, JSON raro... da igual: este proveedor no sirve.
			System.err.println("[ClienteIA] Excepción con " + p.nombre + ": " + e.getMessage());
			return null;
		}
	}

	/**
	 * Arma el cuerpo del pedido (sin el modelo, que lo pone cada proveedor).
	 *
	 * Usamos JSONObject en vez de concatenar Strings a mano: así las comillas,
	 * saltos de línea y tildes del texto del alumno quedan escapadas SIEMPRE.
	 */
	private static JSONObject armarCuerpo(int unidad, String textoPregunta, String respuestaAlumno) {

		JSONObject mensajeSystem = new JSONObject();
		mensajeSystem.put("role", "system");
		mensajeSystem.put("content", SystemPrompt.para(unidad));

		// El mensaje del usuario junta la pregunta y la respuesta,
		// bien rotuladas para que la IA no las confunda.
		JSONObject mensajeUser = new JSONObject();
		mensajeUser.put("role", "user");
		mensajeUser.put("content", "PREGUNTA (Unidad " + unidad + "):\n" + textoPregunta + "\n\nRESPUESTA DEL ALUMNO:\n"
				+ respuestaAlumno);

		JSONArray mensajes = new JSONArray();
		mensajes.put(mensajeSystem);
		mensajes.put(mensajeUser);

		JSONObject cuerpo = new JSONObject();
		cuerpo.put("messages", mensajes);
		cuerpo.put("max_tokens", 1000);
		// temperature baja = correcciones más consistentes entre alumnos
		// (menos "creatividad", más criterio estable).
		cuerpo.put("temperature", 0.3);

		return cuerpo;
	}
}