package farmacia.models;

import java.sql.Timestamp;

public class Producto {

    private int idProducto;
    private String nombreComercial;
    private String sustanciaActiva;
    private String concentracion;
    private String contenidoTotal;
    private String descripcion;
    private String marcaLaboratorio;
    private String formaFarmaceutica;
    private String viaAdministracion;
    private String presentacion;
    private boolean esPatente;
    private boolean requiereReceta;
    private boolean requiereRefrigeracion;
    private String ubicacionAnaquel;
    private Timestamp fechaRegistro;

    // Constructor vacío
    public Producto() {
    }

    // Constructor completo (sin id y fechaRegistro)
    public Producto(String nombreComercial, String sustanciaActiva, String concentracion,
            String contenidoTotal, String descripcion, String marcaLaboratorio,
            String formaFarmaceutica, String viaAdministracion, String presentacion,
            boolean esPatente, boolean requiereReceta, boolean requiereRefrigeracion,
            String ubicacionAnaquel) {
        this.nombreComercial = nombreComercial;
        this.sustanciaActiva = sustanciaActiva;
        this.concentracion = concentracion;
        this.contenidoTotal = contenidoTotal;
        this.descripcion = descripcion;
        this.marcaLaboratorio = marcaLaboratorio;
        this.formaFarmaceutica = formaFarmaceutica;
        this.viaAdministracion = viaAdministracion;
        this.presentacion = presentacion;
        this.esPatente = esPatente;
        this.requiereReceta = requiereReceta;
        this.requiereRefrigeracion = requiereRefrigeracion;
        this.ubicacionAnaquel = ubicacionAnaquel;
    }

    // Getters y Setters
    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public String getNombreComercial() {
        return nombreComercial;
    }

    public void setNombreComercial(String nombreComercial) {
        this.nombreComercial = nombreComercial;
    }

    public String getSustanciaActiva() {
        return sustanciaActiva;
    }

    public void setSustanciaActiva(String sustanciaActiva) {
        this.sustanciaActiva = sustanciaActiva;
    }

    public String getConcentracion() {
        return concentracion;
    }

    public void setConcentracion(String concentracion) {
        this.concentracion = concentracion;
    }

    public String getContenidoTotal() {
        return contenidoTotal;
    }

    public void setContenidoTotal(String contenidoTotal) {
        this.contenidoTotal = contenidoTotal;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getMarcaLaboratorio() {
        return marcaLaboratorio;
    }

    public void setMarcaLaboratorio(String marcaLaboratorio) {
        this.marcaLaboratorio = marcaLaboratorio;
    }

    public String getFormaFarmaceutica() {
        return formaFarmaceutica;
    }

    public void setFormaFarmaceutica(String formaFarmaceutica) {
        this.formaFarmaceutica = formaFarmaceutica;
    }

    public String getViaAdministracion() {
        return viaAdministracion;
    }

    public void setViaAdministracion(String viaAdministracion) {
        this.viaAdministracion = viaAdministracion;
    }

    public String getPresentacion() {
        return presentacion;
    }

    public void setPresentacion(String presentacion) {
        this.presentacion = presentacion;
    }

    public boolean isEsPatente() {
        return esPatente;
    }

    public void setEsPatente(boolean esPatente) {
        this.esPatente = esPatente;
    }

    public boolean isRequiereReceta() {
        return requiereReceta;
    }

    public void setRequiereReceta(boolean requiereReceta) {
        this.requiereReceta = requiereReceta;
    }

    public boolean isRequiereRefrigeracion() {
        return requiereRefrigeracion;
    }

    public void setRequiereRefrigeracion(boolean requiereRefrigeracion) {
        this.requiereRefrigeracion = requiereRefrigeracion;
    }

    public String getUbicacionAnaquel() {
        return ubicacionAnaquel;
    }

    public void setUbicacionAnaquel(String ubicacionAnaquel) {
        this.ubicacionAnaquel = ubicacionAnaquel;
    }

    public Timestamp getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(Timestamp fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    @Override
    public String toString() {
        return "ID: " + idProducto
                + " | Nombre: " + nombreComercial
                + " | Sustancia: " + sustanciaActiva
                + " | Concentración: " + concentracion
                + " | Contenido: " + contenidoTotal
                + " | Laboratorio: " + marcaLaboratorio
                + " | Forma: " + formaFarmaceutica
                + " | Vía: " + viaAdministracion
                + " | Presentación: " + presentacion
                + " | Receta: " + (requiereReceta ? "Si" : "No")
                + " | Refrigeración: " + (requiereRefrigeracion ? "Si" : "No")
                + " | Patente: " + (esPatente ? "Si" : "No")
                + " | Ubicación: " + (ubicacionAnaquel != null ? ubicacionAnaquel : "N/A")
                + " | Descripción: " + (descripcion != null && !descripcion.isEmpty() ? descripcion : "N/A");
    }
}
