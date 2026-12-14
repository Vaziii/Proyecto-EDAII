package modelo;

/** Representa un punto de la red logística, como una bodega o un centro. */
public class Nodo {
    private String id;
    private String nombre;
    private String tipo;

    /** Crea un nodo con su identificador, nombre y tipo. */
    public Nodo(String id, String nombre, String tipo) {
        this.id = id;
        this.nombre = nombre;
        this.tipo = tipo;
    }

    /** Devuelve el identificador único del nodo. */
    public String getId() {
        return id;
    }

    /** Devuelve el nombre descriptivo del nodo. */
    public String getNombre() {
        return nombre;
    }

    /** Devuelve la categoría del nodo. */
    public String getTipo() {
        return tipo;
    }

    /** Devuelve una representación breve del nodo. */
    @Override
    public String toString() {
        return id + " (" + nombre + ", " + tipo + ")";
    }
}
