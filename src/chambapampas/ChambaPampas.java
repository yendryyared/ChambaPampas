package chambapampas;

import java.util.Scanner;

import org.neodatis.odb.ODB;
import org.neodatis.odb.ODBFactory;
import org.neodatis.odb.Objects;

/**
 * Aplicación de consola para publicar y consultar empleos.
 * Requiere la librería NeoDatis ODB.
 */
public class ChambaPampas {
    /** Nombre del archivo de la base de datos. */
    static final String BD = "chambapampas.neodatis";

    /**
     * Guarda una publicación en la base de datos.
     * Si ocurre un error, muestra un mensaje en consola.
     *
     * @param empleo publicación que se va a guardar
     */
    public static void guardar(pubEmpleo empleo) {
        try {
            ODB odb = ODBFactory.open(BD);
            try {
                odb.store(empleo);
            } finally {
                // Cierra la base de datos aunque ocurra un error
                odb.close();
            }
            System.out.println("Empleo publicado correctamente.");
        } catch (Exception e) {
            System.out.println("No se pudo guardar: " + e.getMessage());
        }
    }

    /**
     * Muestra numeradas todas las publicaciones guardadas,
     * o un aviso si todavía no hay ninguna.
     */
    public static void listar() {
        System.out.println("\nLista de Empleos");
        try {
            ODB odb = ODBFactory.open(BD);
            try {
                // Recupera todos los objetos de tipo pubEmpleo
                Objects<pubEmpleo> empleos = odb.getObjects(pubEmpleo.class);
                if (empleos.isEmpty()) {
                    System.out.println("No hay empleos publicados todavía.");
                }
                int i = 1;
                while (empleos.hasNext()) {
                    System.out.println(i++ + ". " + empleos.next());
                }
            } finally {
                odb.close();
            }
        } catch (Exception e) {
            System.out.println("No se pudo leer: " + e.getMessage());
        }
    }

    /** Muestra las opciones del menú principal. */
    public static void Menu() {
        System.out.println("\nCHAMBA PAMPAS");
        System.out.println("Elija una opción");
        System.out.println("1. Buscar empleo");
        System.out.println("2. Publicar empleo");
        System.out.println("0. Salir");
    }

    /**
     * Punto de entrada. Repite el menú hasta que se elija la opción 0.
     * La opción 1 lista todos los empleos, sin filtros de búsqueda.
     * La opción 2 pide los datos y publica un empleo.
     *
     * @param args argumentos de línea de comandos (no se usan)
     */
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int opc;

        do {
            Menu();
            opc = sc.nextInt();
            sc.nextLine(); // Consume el salto de línea pendiente

            switch (opc) {
                case 1:
                    listar();
                    break;

                case 2:
                    System.out.print("Nombre del empleo: ");
                    String nombre = sc.nextLine();
                    System.out.print("Sueldo: ");
                    double sueldo = sc.nextDouble();
                    sc.nextLine(); // Consume el salto de línea pendiente
                    System.out.print("Contacto: ");
                    String contacto = sc.nextLine();
                    System.out.print("Dirección: ");
                    String direccion = sc.nextLine();
                    System.out.print("Comentario del contratista: ");
                    String comentario = sc.nextLine();

                    guardar(new pubEmpleo(nombre, sueldo, contacto, direccion, comentario));
                    break;

                case 0:
                    System.out.println("Hasta luego.");
                    break;

                default:
                    System.out.println("Opción no permitida");
            }
        } while (opc != 0);

        sc.close();
    }
}