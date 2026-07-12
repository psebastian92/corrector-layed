package ar.edu.fatima.layed;

import java.util.ArrayList;

/**
 * ============================================================
 * BancoPreguntas — las 27 preguntas oficiales de la guía
 * ============================================================
 *
 * Son EXACTAMENTE las mismas del PDF "Guía de Estudio U1 a U5"
 * que los alumnos tienen para estudiar. Mismo texto, mismo orden.
 * Si algún día cambia la guía, hay que cambiar acá también
 * (fuente única de verdad: el PDF).
 *
 * ESTRUCTURA (¡U4 en acción!):
 *   Un ArrayList por unidad, guardados en un array de 5 posiciones.
 *   preguntas[0] = las de la U1, preguntas[1] = las de la U2, etc.
 *   (El índice va corrido en 1 respecto del número de unidad.)
 */
public class BancoPreguntas {

    private static final String[] TITULOS = {
            "Programación Básica en Java",
            "Programas Robustos: Validación de Datos",
            "Funciones en Java",
            "Estructuras de Datos",
            "Algoritmos de Procesamiento e Inteligencia Artificial"
    };

    /** Array de 5 listas: una por unidad. Se llena una sola vez (bloque static). */
    @SuppressWarnings("unchecked")
    private static final ArrayList<String>[] preguntas = new ArrayList[5];

    /*
     * BLOQUE STATIC: se ejecuta UNA sola vez, cuando Java carga esta clase.
     * Es el lugar ideal para llenar datos fijos como estos.
     */
    static {
        for (int i = 0; i < 5; i++) preguntas[i] = new ArrayList<>();

        // ---------------- UNIDAD 1 (6 preguntas) ----------------
        preguntas[0].add("Explicá con tus palabras la diferencia entre un tipo de dato primitivo y uno no primitivo. Dá al menos dos ejemplos de los primitivos, uno del no primitivo.");
        preguntas[0].add("¿Por qué la operación 7 / 3 devuelve 2 en Java y no 2.33? Explicá qué tienen que ver los tipos de los números que participan. Contá también las dos estrategias que vimos para conservar los decimales (una actúa sobre las variables desde el principio, la otra sobre una operación ya escrita) y cuál es la diferencia de fondo entre ellas. Sin código.");     preguntas[0].add("Explicá cuándo conviene usar for, cuándo while y cuándo do-while. Para cada uno, dá un ejemplo de la vida real (no de código) que ayude a decidir.");
        preguntas[0].add("Explicá la diferencia entre break y continue dentro de un bucle. Dá un ejemplo de la vida real donde cada uno tenga sentido (situaciones del aula, del kiosko, de una fila).");
        preguntas[0].add("Explicá la diferencia entre if / else if y switch. ¿En qué situaciones conviene cada uno? Dá un ejemplo donde switch sea la mejor opción y otro donde no lo sea.");
        preguntas[0].add("¿Cuál es la diferencia entre next(), nextInt() y next().charAt(0) al leer con Scanner? ¿Qué tipo de dato devuelve cada uno y en qué caso usarías cada uno?");

        // ---------------- UNIDAD 2 (3 preguntas) ----------------
        preguntas[1].add("¿Qué significa que un programa sea robusto? Describí un ejemplo de programa ingenuo (sin validaciones) y explicá qué tipo de datos \"basura\" podría aceptar sin protestar.");
        preguntas[1].add("Explicá el patrón de validación con while. ¿Por qué la condición del while describe el dato inválido y no el válido? ¿Y por qué el dato se pide dos veces en el código (una antes del while, otra adentro)?");
        preguntas[1].add("Tenés que validar que una nota ingresada esté entre 1 y 10. ¿Qué dos situaciones hacen que la nota sea inválida? Para rechazarla en el while, ¿usarías || o &&? Explicá por qué. Sin código.");
      
        // ---------------- UNIDAD 3 (6 preguntas) ----------------
        preguntas[2].add("Explicá qué es una función y por qué las usamos. Tomá como referencia el ejemplo del \"main choclo\" que vimos en clase: ¿qué problemas concretos resuelven las funciones cuando el programa crece?");
        preguntas[2].add("¿Cuál es la diferencia entre un parámetro y un argumento? No es necesario código. Solo la diferencia conceptual.");
        preguntas[2].add("Explicá la pregunta guía de la unidad: \"¿esta función tiene que HACER algo, o tiene que DEVOLVERME algo?\". Dá dos ejemplos de funciones que deban ser void, y dos que deban tener retorno. Justificá cada elección.");
        preguntas[2].add("Nombrá los tres errores clásicos que aparecen al escribir funciones con retorno. Sin código");
        preguntas[2].add("Explicá qué es y cuándo se usa un return; \"pelado\" (sin valor) dentro de una función void. Dá un ejemplo de una situación donde tenga sentido usarlo.");
        preguntas[2].add("Si quisieras calcular el promedio de tres alumnos y después compararlos entre sí, ¿por qué una función void no serviría? ¿Qué tipo de función necesitás y por qué?");

        // ---------------- UNIDAD 4 (7 preguntas) ----------------
        preguntas[3].add("¿Cuál es la diferencia principal entre un array y un ArrayList? Explicá en qué situación conviene usar cada uno.");
        preguntas[3].add("Explicá las siglas LIFO y FIFO y contá cómo se aplican a las estructuras Stack y Queue. Dá un ejemplo del mundo real para cada una que ayude a recordar cuál es cuál.");
        preguntas[3].add("Para cada uno de estos problemas, decidí qué estructura conviene (Array, ArrayList, Stack, Queue o HashMap) y justificá:\n- Guardar las notas del boletín de exactamente 12 materias.\n- Programar el botón de \"deshacer\" (Ctrl+Z) de un editor.\n- El orden de atención de los pacientes en una guardia.\n- El stock del kiosko: asociar cada producto con su cantidad.\n- Una lista de alumnos donde no sabés cuántos van a inscribirse.");
        preguntas[3].add("Explicá qué es un HashMap y en qué se diferencia de un ArrayList a la hora de acceder a un elemento. Contá qué hacen los métodos put(), get() y keySet(). ¿Los elementos salen en el orden en que los cargaste? ¿Por qué?");
        preguntas[3].add("¿Qué diferencia hay entre los métodos pop() y peek() de un Stack? ¿Y entre offer() y poll() de una Queue? Explicá qué hace cada uno.");
        preguntas[3].add("¿Qué es una matriz y en qué se diferencia de un array común? Explicá qué representan las variables i y j al recorrerla con dos for anidados, y por qué el orden importa.");
        preguntas[3].add("Explicá qué son las listas paralelas. Describí cómo se relacionan las posiciones entre las dos listas, y cuál es el riesgo principal que tienen (¿qué pasa si te olvidás de mantenerlas sincronizadas?).");

        // ---------------- UNIDAD 5 (6 preguntas) ----------------
        preguntas[4].add("Explicá con tus palabras cómo funciona el ordenamiento por burbuja y el ordenamiento por inserción. En un array casi ordenado, ¿cuál conviene y por qué?");
        preguntas[4].add("¿Cuál es el requisito fundamental de la búsqueda binaria? ¿Qué pasa si la ejecutás sobre un array desordenado? Explicá también por qué con un millón de elementos ordenados necesita apenas unos veinte pasos.");
        preguntas[4].add("Al implementar el algoritmo de burbuja, ¿por qué necesitamos una variable auxiliar (aux) para intercambiar dos elementos? ¿Qué pasaría si intentáramos hacer el intercambio sin ella?");
        preguntas[4].add("Si Java ya tiene el método sort(), ¿por qué en clase igualmente programamos burbuja e inserción \"a mano\"? Dá al menos dos razones.");
        preguntas[4].add("Explicá con tus palabras qué es un LLM y qué relación tiene con la IA. ¿Qué es un token y por qué es importante para nosotros cuando programamos con la API?");
        preguntas[4].add("Explicá para qué sirven los roles system, user y assistant en una conversación con la IA. ¿Por qué mandamos todo el historial en cada pedido? ¿Qué pasa si no lo hacemos?");
    }

    /** Devuelve el título de la unidad (1 a 5), o null si el número es inválido. */
    public static String getTitulo(int unidad) {
        if (unidad < 1 || unidad > 5) return null;
        return TITULOS[unidad - 1];
    }

    /** Devuelve la lista de preguntas de una unidad (1 a 5), o null si es inválida. */
    public static ArrayList<String> getPreguntas(int unidad) {
        if (unidad < 1 || unidad > 5) return null;
        return preguntas[unidad - 1];
    }

    /**
     * Devuelve UNA pregunta puntual, o null si unidad/número son inválidos.
     * Ojo con el corrimiento: la pregunta "1" está en el índice 0.
     */
    public static String getPregunta(int unidad, int numero) {
        ArrayList<String> lista = getPreguntas(unidad);
        if (lista == null) return null;
        if (numero < 1 || numero > lista.size()) return null;
        return lista.get(numero - 1);
    }
}
