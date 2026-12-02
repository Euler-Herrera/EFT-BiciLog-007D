package cl.duoc.bicilog.model;

public class EnvioDocumentos extends OrdenEnvio {
    private int kilometros;
    private String prioridad;

    public EnvioDocumentos() {
    }

    public EnvioDocumentos(int id, String codigo, String descripcion, int cantidadEnvios,
                           String estado, int remitenteId, int kilometros, String prioridad) {
        super(id, codigo, descripcion, cantidadEnvios, estado, remitenteId);
        this.kilometros = kilometros;
        this.prioridad = prioridad;
    }

    @Override
    public String getTipoEnvio() {
        return "EnvioDocumentos";
    }

    public int getKilometros() {
        return kilometros;
    }

    public void setKilometros(int kilometros) {
        this.kilometros = kilometros;
    }

    public String getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(String prioridad) {
        this.prioridad = prioridad;
    }
}
