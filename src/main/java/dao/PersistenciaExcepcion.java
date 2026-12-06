package dao;

public class PersistenciaExcepcion extends Exception {

    public PersistenciaExcepcion(String message) {
        super(message);
    }

    public PersistenciaExcepcion(String mensaje, Throwable causa) {super(mensaje, causa); }
}
