package chambapampas;

/**
 * Representa una publicación de empleo.
 * Sus objetos se almacenan directamente en la base de datos NeoDatis.
 */
class pubEmpleo {
    /** Nombre del empleo. */
    String tEmpl;
    /** Sueldo ofrecido, en soles. */
    double sueldo;
    /** Medio de contacto del contratista. */
    String contacto;
    /** Dirección asociada al empleo. */
    String direccion;
    /** Comentario del contratista. */
    String comentario;

    /** Crea una publicación vacía. */
    public pubEmpleo() {
    }

    /**
     * Crea una publicación con todos sus datos.
     *
     * @param xtEmpl      nombre del empleo
     * @param xsueldo     sueldo en soles
     * @param xcontacto   medio de contacto
     * @param xdireccion  dirección
     * @param xcomentario comentario del contratista
     */
    public pubEmpleo(String xtEmpl, double xsueldo, String xcontacto, String xdireccion, String xcomentario) {
        this.tEmpl = xtEmpl;
        this.sueldo = xsueldo;
        this.contacto = xcontacto;
        this.direccion = xdireccion;
        this.comentario = xcomentario;
    }

    /**
     * Devuelve los datos de la publicación en una sola línea.
     *
     * @return texto con los datos del empleo
     */
    @Override
    public String toString() {
        return "Empleo: " + tEmpl +
                " | Sueldo: S/ " + sueldo +
                " | Contacto: " + contacto +
                " | Dirección: " + direccion +
                " | Comentario: " + comentario;
    }
}
