package farmacia.models;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Venta {

    private int idVenta;
    private Timestamp fechaHora;
    private int idUsuario;
    private String nombreVendedor;
    private BigDecimal subtotal;
    private BigDecimal descuento;
    private BigDecimal totalConDescuento;
    private BigDecimal iva;
    private BigDecimal total;
    private String metodoPago;
    private String estado;

    public Venta() {
    }

    public int getIdVenta() {
        return idVenta;
    }

    public void setIdVenta(int idVenta) {
        this.idVenta = idVenta;
    }

    public Timestamp getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(Timestamp fechaHora) {
        this.fechaHora = fechaHora;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNombreVendedor() {
        return nombreVendedor;
    }

    public void setNombreVendedor(String nombreVendedor) {
        this.nombreVendedor = nombreVendedor;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public BigDecimal getDescuento() {
        return descuento;
    }

    public void setDescuento(BigDecimal descuento) {
        this.descuento = descuento;
    }

    public BigDecimal getTotalConDescuento() {
        return totalConDescuento;
    }

    public void setTotalConDescuento(BigDecimal totalConDescuento) {
        this.totalConDescuento = totalConDescuento;
    }

    public BigDecimal getIva() {
        return iva;
    }

    public void setIva(BigDecimal iva) {
        this.iva = iva;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public String getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    @Override
    public String toString() {
        return "Venta ID: " + idVenta
                + " | Fecha: " + fechaHora
                + " | Vendedor: " + nombreVendedor
                + " | Total: $" + total
                + " | Estado: " + estado;
    }
}
