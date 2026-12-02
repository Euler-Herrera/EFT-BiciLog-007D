package cl.duoc.bicilog.model;

public class EnvioPaquete extends OrdenEnvio {
    private String tamano;
    private String proteccion;

    public EnvioPaquete() {
    }

    public EnvioPaquete(int id, String codigo, String descripcion, int cantidadEnvios,
                        String estado, int remitenteId, String tamano, String proteccion) {
        super(id, codigo, descripcion, cantidadEnvios, estado, remitenteId);
        this.tamano = tamano;
        this.proteccion = proteccion;
    }

    @Override
    public String getTipoEnvio() {
        return "EnvioPaquete";
    }

    public String getTamano() {
        return tamano;
    }

    public void setTamano(String tamano) {
        this.tamano = tamano;
    }

    public String getProteccion() {
        return proteccion;
    }

    public void setProteccion(String proteccion) {
        this.proteccion = proteccion;
    }
}
