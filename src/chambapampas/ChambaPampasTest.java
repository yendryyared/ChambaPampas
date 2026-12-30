package chambapampas;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.InputMismatchException;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.ClassOrderer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestClassOrder;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;

/**
 * Pruebas unitarias de Chamba Pampas, ordenadas de lo más simple a lo más completo:
 * Nivel 1: objeto pubEmpleo. Nivel 2: texto del empleo.
 * Nivel 3: base de datos. Nivel 4: menú y programa completo.
 * <p>
 * Cada prueba empieza con la base vacía. La base real se respalda antes
 * de empezar y se restaura al terminar.
 */
@ExtendWith(ChambaPampasTest.Avance.class)
@TestClassOrder(ClassOrderer.OrderAnnotation.class)
class ChambaPampasTest {

    /** Total de pruebas; actualizar al agregar o quitar pruebas. */
    static final int TOTAL = 24;

    /** Archivo real de la base de datos y su respaldo mientras se prueba. */
    static final Path BD = Path.of(ChambaPampas.BD);
    static final Path RESPALDO = Path.of(ChambaPampas.BD + ".respaldo");

    /** Imprime una barra de avance por cada prueba terminada. */
    static class Avance implements TestWatcher {
        private static int aprobadas = 0;
        private static int fallidas = 0;

        /**
         * Registra una prueba aprobada y actualiza la barra de avance.
         *
         * @param contexto datos de la prueba terminada
         */
        @Override
        public void testSuccessful(ExtensionContext contexto) {
            aprobadas++;
            imprimir("OK   ", contexto);
        }

        /**
         * Registra una prueba fallida y actualiza la barra de avance.
         *
         * @param contexto datos de la prueba terminada
         * @param causa    error que hizo fallar la prueba
         */
        @Override
        public void testFailed(ExtensionContext contexto, Throwable causa) {
            fallidas++;
            imprimir("FALLO", contexto);
        }

        /**
         * Muestra la barra, el número de pruebas terminadas y el resultado.
         *
         * @param estado   texto del resultado (OK o FALLO)
         * @param contexto datos de la prueba terminada
         */
        private void imprimir(String estado, ExtensionContext contexto) {
            int hechas = Math.min(aprobadas + fallidas, TOTAL);
            String barra = "#".repeat(hechas) + "-".repeat(TOTAL - hechas);
            System.out.printf("[%s] %2d/%d %s %s%n",
                    barra, hechas, TOTAL, estado, contexto.getDisplayName());
        }
    }

    // ---------- Utilidades ----------

    /** Consola y teclado originales, y lo que se imprime durante cada prueba. */
    private final PrintStream salidaOriginal = System.out;
    private final InputStream entradaOriginal = System.in;
    private final ByteArrayOutputStream salida = new ByteArrayOutputStream();

    /**
     * Se ejecuta una vez antes de las pruebas. Aparta la base de datos real
     * para que las pruebas no la modifiquen.
     *
     * @throws IOException si no se puede mover el archivo
     */
    @BeforeAll
    static void respaldarBaseDeDatos() throws IOException {
        assertFalse(Files.exists(RESPALDO),
                "Existe " + RESPALDO + " de una ejecución interrumpida: "
                        + "renómbrelo a " + BD + " antes de probar");
        if (Files.exists(BD)) {
            Files.move(BD, RESPALDO);
        }
    }

    /**
     * Se ejecuta una vez al final. Borra la base de prueba y devuelve la real.
     *
     * @throws IOException si no se puede borrar o mover el archivo
     */
    @AfterAll
    static void restaurarBaseDeDatos() throws IOException {
        Files.deleteIfExists(BD);
        if (Files.exists(RESPALDO)) {
            Files.move(RESPALDO, BD, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /**
     * Antes de cada prueba: deja la base vacía y captura la salida de consola.
     *
     * @throws IOException si no se puede borrar la base de prueba
     */
    @BeforeEach
    void prepararPrueba() throws IOException {
        Files.deleteIfExists(BD);
        System.setOut(new PrintStream(salida, true));
    }

    /** Después de cada prueba: restaura la entrada y la salida originales. */
    @AfterEach
    void restaurarConsola() {
        System.setOut(salidaOriginal);
        System.setIn(entradaOriginal);
    }

    /**
     * Devuelve lo que se imprimió durante la prueba.
     *
     * @return texto capturado de la consola
     */
    private String consola() {
        return salida.toString();
    }

    /**
     * Ejecuta main simulando lo que el usuario escribe, línea por línea.
     * Usar solo texto sin tildes: main lee con la codificación por defecto.
     * La última respuesta debe cerrar el programa, salvo que se espere un error.
     *
     * @param lineas respuestas del usuario, en orden
     */
    private void ejecutarMain(String... lineas) {
        String texto = String.join("\n", lineas) + "\n";
        System.setIn(new ByteArrayInputStream(texto.getBytes(StandardCharsets.UTF_8)));
        // main lee con la codificación por defecto: usar solo texto sin tildes
        ChambaPampas.main(new String[0]);
    }

    /**
     * Crea el empleo de ejemplo que usan varias pruebas.
     *
     * @return publicación de un albañil con sueldo de 1200 soles
     */
    private static pubEmpleo albanil() {
        return new pubEmpleo("Albañil", 1200, "999888777", "Jr. Lima", "Urgente");
    }

    /**
     * Cuenta cuántas veces aparece un fragmento dentro de un texto.
     *
     * @param texto     texto donde se busca
     * @param fragmento parte que se cuenta
     * @return número de apariciones
     */
    private static int contar(String texto, String fragmento) {
        return (texto.length() - texto.replace(fragmento, "").length()) / fragmento.length();
    }

    // ---------- Nivel 1 ----------

    /** Nivel 1: creación de objetos pubEmpleo. */
    @Nested
    @Order(1)
    @DisplayName("Nivel 1 - Creación del empleo")
    @TestMethodOrder(MethodOrderer.OrderAnnotation.class)
    class Creacion {

        /** P01. Verifica que el constructor asigne el nombre y el sueldo. */
        @Test
        @Order(1)
        @DisplayName("P01 El constructor guarda nombre y sueldo")
        void constructorGuardaLosDatos() {
            pubEmpleo e = albanil();
            assertEquals("Albañil", e.tEmpl);
            assertEquals(1200, e.sueldo);
        }

        /** P02. Verifica que el constructor asigne contacto, dirección y comentario. */
        @Test
        @Order(2)
        @DisplayName("P02 El constructor guarda contacto, dirección y comentario")
        void constructorGuardaLosDatosDeContacto() {
            pubEmpleo e = albanil();
            assertAll(
                    () -> assertEquals("999888777", e.contacto),
                    () -> assertEquals("Jr. Lima", e.direccion),
                    () -> assertEquals("Urgente", e.comentario));
        }

        /** P03. Sin datos, los textos quedan en null y el sueldo en 0. */
        @Test
        @Order(3)
        @DisplayName("P03 El constructor vacío deja los campos sin valor")
        void constructorVacio() {
            pubEmpleo e = new pubEmpleo();
            assertAll(
                    () -> assertNull(e.tEmpl),
                    () -> assertEquals(0.0, e.sueldo),
                    () -> assertNull(e.contacto),
                    () -> assertNull(e.direccion),
                    () -> assertNull(e.comentario));
        }

        /** P04. Un sueldo con céntimos se conserva (margen de 0.001). */
        @Test
        @Order(4)
        @DisplayName("P04 El sueldo conserva los céntimos")
        void sueldoConDecimales() {
            pubEmpleo e = new pubEmpleo("Mozo", 1025.50, "1", "2", "3");
            assertEquals(1025.50, e.sueldo, 0.001);
        }

        /** P05. Documenta una limitación: no se valida que el sueldo sea positivo. */
        @Test
        @Order(5)
        @DisplayName("P05 Comportamiento actual: se acepta un sueldo negativo")
        void sueldoNegativoSeAcepta() {
            pubEmpleo e = new pubEmpleo("Mozo", -50, "1", "2", "3");
            assertEquals(-50, e.sueldo);
        }
    }

    // ---------- Nivel 2 ----------

    /** Nivel 2: representación en texto de un empleo. */
    @Nested
    @Order(2)
    @DisplayName("Nivel 2 - Texto del empleo")
    @TestMethodOrder(MethodOrderer.OrderAnnotation.class)
    class Texto {

        /** P06. El texto del empleo incluye el sueldo con el símbolo S/. */
        @Test
        @Order(1)
        @DisplayName("P06 El texto muestra el sueldo en soles")
        void toStringMuestraElSueldo() {
            assertTrue(albanil().toString().contains("Sueldo: S/ 1200.0"));
        }

        /** P07. Compara la línea completa: etiquetas, orden y separadores. */
        @Test
        @Order(2)
        @DisplayName("P07 El texto completo respeta formato y orden")
        void toStringFormatoCompleto() {
            assertEquals("Empleo: Albañil | Sueldo: S/ 1200.0 | Contacto: 999888777"
                    + " | Dirección: Jr. Lima | Comentario: Urgente", albanil().toString());
        }

        /** P08. Un empleo sin datos se convierte en texto sin lanzar errores. */
        @Test
        @Order(3)
        @DisplayName("P08 Un empleo vacío se muestra sin provocar errores")
        void toStringDeEmpleoVacio() {
            assertEquals("Empleo: null | Sueldo: S/ 0.0 | Contacto: null"
                    + " | Dirección: null | Comentario: null", new pubEmpleo().toString());
        }

        /** P09. Al cambiar el sueldo, el texto muestra el nuevo valor y no el anterior. */
        @Test
        @Order(4)
        @DisplayName("P09 El texto refleja un cambio de sueldo")
        void toStringReflejaCambios() {
            pubEmpleo e = albanil();
            e.sueldo = 1500;
            assertTrue(e.toString().contains("S/ 1500.0"));
            assertFalse(e.toString().contains("1200"));
        }
    }

    // ---------- Nivel 3 ----------

    /** Nivel 3: guardado y lectura en la base de datos NeoDatis. */
    @Nested
    @Order(3)
    @DisplayName("Nivel 3 - Base de datos")
    @TestMethodOrder(MethodOrderer.OrderAnnotation.class)
    class BaseDeDatos {

        /** P10. Con la base vacía, listar muestra un aviso. */
        @Test
        @Order(1)
        @DisplayName("P10 Listar sin datos avisa que no hay empleos")
        void listarVacio() {
            ChambaPampas.listar();
            assertTrue(consola().contains("No hay empleos publicados todavía."));
        }

        /** P11. Guardar muestra la confirmación y crea el archivo de la base. */
        @Test
        @Order(2)
        @DisplayName("P11 Guardar confirma y crea el archivo")
        void guardarCreaArchivo() {
            ChambaPampas.guardar(albanil());
            assertTrue(consola().contains("Empleo publicado correctamente."));
            assertTrue(Files.exists(BD));
        }

        /** P12. Lo que se guarda se lista después con los mismos datos. */
        @Test
        @Order(3)
        @DisplayName("P12 Un empleo guardado se recupera con todos sus datos")
        void guardarYRecuperar() {
            ChambaPampas.guardar(albanil());
            ChambaPampas.listar();
            assertTrue(consola().contains("1. " + albanil()));
        }

        /** P13. Tres empleos guardados aparecen numerados del 1 al 3. */
        @Test
        @Order(4)
        @DisplayName("P13 Varios empleos se listan numerados")
        void variosEmpleos() {
            ChambaPampas.guardar(albanil());
            ChambaPampas.guardar(new pubEmpleo("Cocinera", 1100, "1", "2", "3"));
            ChambaPampas.guardar(new pubEmpleo("Chofer", 1800, "4", "5", "6"));
            ChambaPampas.listar();
            String texto = consola();
            assertAll(
                    () -> assertTrue(texto.contains("1. Empleo: ")),
                    () -> assertTrue(texto.contains("2. Empleo: ")),
                    () -> assertTrue(texto.contains("3. Empleo: ")),
                    () -> assertTrue(texto.contains("Cocinera")),
                    () -> assertTrue(texto.contains("Chofer")));
        }

        /** P14. Guardar dos veces datos iguales produce dos publicaciones. */
        @Test
        @Order(5)
        @DisplayName("P14 Dos publicaciones con iguales datos se guardan por separado")
        void publicacionesRepetidas() {
            ChambaPampas.guardar(albanil());
            ChambaPampas.guardar(albanil());
            ChambaPampas.listar();
            assertEquals(2, contar(consola(), "Empleo: Albañil"));
        }

        /**
         * P15. Provoca un fallo al abrir la base y verifica el mensaje de guardar.
         *
         * @throws IOException si no se puede crear la carpeta de prueba
         */
        @Test
        @Order(6)
        @DisplayName("P15 Si la base no se puede abrir, guardar informa el error")
        void guardarConError() throws IOException {
            Files.createDirectory(BD); // una carpeta en lugar del archivo
            ChambaPampas.guardar(albanil());
            assertTrue(consola().contains("No se pudo guardar"));
            assertFalse(consola().contains("publicado correctamente"));
        }

        /**
         * P16. Provoca un fallo al abrir la base y verifica el mensaje de listar.
         *
         * @throws IOException si no se puede crear la carpeta de prueba
         */
        @Test
        @Order(7)
        @DisplayName("P16 Si la base no se puede abrir, listar informa el error")
        void listarConError() throws IOException {
            Files.createDirectory(BD);
            ChambaPampas.listar();
            assertTrue(consola().contains("No se pudo leer"));
        }
    }

    // ---------- Nivel 4 ----------

    /** Nivel 4: menú y programa completo, con respuestas simuladas. */
    @Nested
    @Order(4)
    @DisplayName("Nivel 4 - Menú y programa completo")
    @TestMethodOrder(MethodOrderer.OrderAnnotation.class)
    class Programa {

        /** P17. El menú imprime las opciones 1, 2 y 0. */
        @Test
        @Order(1)
        @DisplayName("P17 El menú muestra sus tres opciones")
        void menuMuestraOpciones() {
            ChambaPampas.Menu();
            assertAll(
                    () -> assertTrue(consola().contains("1. Buscar empleo")),
                    () -> assertTrue(consola().contains("2. Publicar empleo")),
                    () -> assertTrue(consola().contains("0. Salir")));
        }

        /** P18. Elegir 0 muestra la despedida y termina el programa. */
        @Test
        @Order(2)
        @DisplayName("P18 La opción 0 despide y termina")
        void opcionSalir() {
            ejecutarMain("0");
            assertTrue(consola().contains("Hasta luego."));
        }

        /** P19. Una opción inexistente muestra un aviso y el menú vuelve a aparecer. */
        @Test
        @Order(3)
        @DisplayName("P19 Una opción inexistente avisa y repite el menú")
        void opcionNoPermitida() {
            ejecutarMain("9", "0");
            assertTrue(consola().contains("Opción no permitida"));
            assertEquals(2, contar(consola(), "CHAMBA PAMPAS"));
        }

        /** P20. Elegir 1 muestra el encabezado de la lista de empleos. */
        @Test
        @Order(4)
        @DisplayName("P20 La opción 1 muestra la lista de empleos")
        void opcionBuscar() {
            ejecutarMain("1", "0");
            assertTrue(consola().contains("Lista de Empleos"));
        }

        /** P21. Elegir 2 solicita los datos y confirma la publicación. */
        @Test
        @Order(5)
        @DisplayName("P21 La opción 2 pide los cinco datos y publica")
        void opcionPublicar() {
            ejecutarMain("2", "Jardinero", "900", "987654321", "Av. Sol", "Medio tiempo", "0");
            assertAll(
                    () -> assertTrue(consola().contains("Nombre del empleo: ")),
                    () -> assertTrue(consola().contains("Sueldo: ")),
                    () -> assertTrue(consola().contains("Contacto: ")),
                    () -> assertTrue(consola().contains("Comentario del contratista: ")),
                    () -> assertTrue(consola().contains("Empleo publicado correctamente.")));
        }

        /** P22. Publica un empleo, lo busca y sale, en una sola ejecución. */
        @Test
        @Order(6)
        @DisplayName("P22 Flujo completo: publicar, buscar y salir")
        void flujoCompleto() {
            ejecutarMain("2", "Jardinero", "900", "987654321", "Av. Sol", "Medio tiempo",
                    "1", "0");
            assertTrue(consola().contains("1. Empleo: Jardinero | Sueldo: S/ 900.0"
                    + " | Contacto: 987654321"));
        }

        /**
         * P23. Documenta una limitación: una letra en el menú lanza
         * InputMismatchException.
         */
        @Test
        @Order(7)
        @DisplayName("P23 Limitación actual: una letra en el menú detiene el programa")
        void letraEnElMenu() {
            assertThrows(InputMismatchException.class, () -> ejecutarMain("abc", "0"));
        }

        /**
         * P24. Documenta una limitación: un sueldo no numérico lanza
         * InputMismatchException.
         */
        @Test
        @Order(8)
        @DisplayName("P24 Limitación actual: un sueldo con texto detiene el programa")
        void sueldoConTexto() {
            assertThrows(InputMismatchException.class,
                    () -> ejecutarMain("2", "Jardinero", "mil", "0"));
        }
    }
}