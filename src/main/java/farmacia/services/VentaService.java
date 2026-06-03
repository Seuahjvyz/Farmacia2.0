package farmacia.services;

import farmacia.dao.InventarioDAO;
import farmacia.dao.VentaDAO;
import farmacia.models.DetalleVenta;
import farmacia.models.Inventario;
import farmacia.models.Venta;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class VentaService {

    private VentaDAO ventaDAO;
    private InventarioDAO inventarioDAO;
    private Connection conn;

    public VentaService(Connection conn) {
        this.conn = conn;
        this.ventaDAO = new VentaDAO(conn);
        this.inventarioDAO = new InventarioDAO(conn);
    }

    public int registrarVenta(Venta venta, List<DetalleVenta> detalles) throws SQLException {
        boolean autoCommitOriginal = conn.getAutoCommit();

        try {
            conn.setAutoCommit(false);

            int idVenta = ventaDAO.insertarVenta(venta);
            if (idVenta <= 0) {
                throw new SQLException("Error al insertar la venta");
            }

            for (DetalleVenta detalle : detalles) {
                detalle.setIdVenta(idVenta);

                boolean insertado = ventaDAO.insertarDetalle(detalle);
                if (!insertado) {
                    throw new SQLException("Error al insertar detalle");
                }

                Inventario i = inventarioDAO.buscarPorId(detalle.getIdInventario());
                if (i == null) {
                    throw new SQLException("Inventario no encontrado para ID: " + detalle.getIdInventario());
                }

                int nuevoStock = i.getStockActual() - detalle.getCantidad();
                if (nuevoStock < 0) {
                    throw new SQLException("Stock insuficiente para producto: " + i.getNombreProducto());
                }

                boolean stockActualizado = inventarioDAO.actualizarStock(detalle.getIdInventario(), nuevoStock);
                if (!stockActualizado) {
                    throw new SQLException("Error al actualizar stock");
                }
            }

            conn.commit();
            return idVenta;

        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } catch (Exception e) {
            conn.rollback();
            throw new SQLException("Error en transaccion: " + e.getMessage());
        } finally {
            conn.setAutoCommit(autoCommitOriginal);
        }
    }

    public Venta buscarVentaPorId(int idVenta) throws SQLException {
        if (idVenta <= 0) {
            System.out.println("ID invalido");
            return null;
        }
        return ventaDAO.buscarVentaPorId(idVenta);
    }

    public List<DetalleVenta> buscarDetallesPorVenta(int idVenta) throws SQLException {
        return ventaDAO.buscarDetallesPorVenta(idVenta);
    }

    public List<Venta> listarVentasPorUsuario(int idUsuario) throws SQLException {
        if (idUsuario <= 0) {
            System.out.println("ID de usuario invalido");
            return List.of();
        }
        return ventaDAO.listarVentasPorUsuario(idUsuario);
    }

    public List<Venta> listarVentasDelDia() throws SQLException {
        return ventaDAO.listarVentasDelDia();
    }

    public List<Venta> listarTodasVentas() throws SQLException {
        return ventaDAO.listarTodasVentas();
    }

    public List<Venta> listarVentasDelMes() throws SQLException {
        return ventaDAO.listarVentasDelMes();
    }

    public List<Object[]> productosMasVendidos() throws SQLException {
        return ventaDAO.productosMasVendidos();
    }

    public List<Venta> listarVentasPorUserVendedor(String userVendedor) throws SQLException {
        if (userVendedor == null || userVendedor.trim().isEmpty()) {
            System.out.println("Usuario invalido");
            return List.of();
        }
        return ventaDAO.listarVentasPorUserVendedor(userVendedor);
    }

    public boolean cancelarVenta(int idVenta) throws SQLException {
        if (idVenta <= 0) {
            System.out.println("ID invalido");
            return false;
        }

        Venta v = ventaDAO.buscarVentaPorId(idVenta);
        if (v == null) {
            System.out.println("Venta no encontrada");
            return false;
        }

        if (!v.getEstado().equals("Activa")) {
            System.out.println("Solo se pueden cancelar ventas en estado Activa. Estado actual: " + v.getEstado());
            return false;
        }

        return ventaDAO.cancelarVenta(idVenta);
    }

    // Cancela la venta y devuelve el stock de cada producto al inventario (uso exclusivo del Admin)
    public boolean cancelarVentaConDevolucion(int idVenta, Connection conexion) throws SQLException {
        if (idVenta <= 0) {
            System.out.println("ID invalido");
            return false;
        }

        Venta v = ventaDAO.buscarVentaPorId(idVenta);
        if (v == null) {
            System.out.println("Venta no encontrada");
            return false;
        }

        if (!v.getEstado().equals("Activa")) {
            System.out.println("Solo se pueden cancelar ventas en estado Activa. Estado actual: " + v.getEstado());
            return false;
        }

        boolean autoCommitOriginal = conexion.getAutoCommit();
        try {
            conexion.setAutoCommit(false);

            List<DetalleVenta> detalles = ventaDAO.buscarDetallesPorVenta(idVenta);
            for (DetalleVenta d : detalles) {
                Inventario inv = inventarioDAO.buscarPorId(d.getIdInventario());
                if (inv != null) {
                    int stockRestaurado = inv.getStockActual() + d.getCantidad();
                    boolean actualizado = inventarioDAO.actualizarStock(d.getIdInventario(), stockRestaurado);
                    if (!actualizado) {
                        throw new SQLException("Error al restaurar stock del producto: " + inv.getNombreProducto());
                    }
                }
            }

            boolean cancelado = ventaDAO.cancelarVenta(idVenta);
            if (!cancelado) {
                throw new SQLException("Error al cambiar estado de la venta");
            }

            conexion.commit();
            return true;

        } catch (SQLException e) {
            conexion.rollback();
            throw e;
        } finally {
            conexion.setAutoCommit(autoCommitOriginal);
        }
    }

    public BigDecimal calcularSubtotal(List<DetalleVenta> detalles) {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (DetalleVenta d : detalles) {
            subtotal = subtotal.add(d.getSubtotal());
        }
        return subtotal;
    }

    public BigDecimal calcularTotalConDescuento(BigDecimal subtotal, BigDecimal descuento) {
        return subtotal.subtract(descuento);
    }

    public BigDecimal calcularIVA(BigDecimal totalConDescuento) {
        BigDecimal iva = totalConDescuento.multiply(new BigDecimal("0.16"));
        return iva.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calcularTotal(BigDecimal totalConDescuento, BigDecimal iva) {
        return totalConDescuento.add(iva);
    }
}
