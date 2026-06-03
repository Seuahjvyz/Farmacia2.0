package farmacia.dao;

import farmacia.models.DetalleVenta;
import farmacia.models.Venta;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class VentaDAO {

    private Connection conn;

    public VentaDAO(Connection conn) {
        this.conn = conn;
    }

    public int insertarVenta(Venta venta) throws SQLException {
        String sql = "INSERT INTO venta (fecha_hora, id_usuario, subtotal, descuento, "
                + "total_con_descuento, iva, total, metodo_pago, estado) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setTimestamp(1, venta.getFechaHora());
            stmt.setInt(2, venta.getIdUsuario());
            stmt.setBigDecimal(3, venta.getSubtotal());
            stmt.setBigDecimal(4, venta.getDescuento());
            stmt.setBigDecimal(5, venta.getTotalConDescuento());
            stmt.setBigDecimal(6, venta.getIva());
            stmt.setBigDecimal(7, venta.getTotal());
            stmt.setString(8, venta.getMetodoPago());
            stmt.setString(9, venta.getEstado());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1);
                    }
                }
            }
            return -1;
        }
    }

    public boolean insertarDetalle(DetalleVenta detalle) throws SQLException {
        String sql = "INSERT INTO detalle_venta (id_venta, id_inventario, cantidad, "
                + "precio_unitario, subtotal) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, detalle.getIdVenta());
            stmt.setInt(2, detalle.getIdInventario());
            stmt.setInt(3, detalle.getCantidad());
            stmt.setBigDecimal(4, detalle.getPrecioUnitario());
            stmt.setBigDecimal(5, detalle.getSubtotal());

            return stmt.executeUpdate() > 0;
        }
    }

    public Venta buscarVentaPorId(int idVenta) throws SQLException {
        String sql = "SELECT v.*, u.nombre as nombre_vendedor "
                + "FROM venta v "
                + "JOIN usuario u ON v.id_usuario = u.id_usuario "
                + "WHERE v.id_venta = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idVenta);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearVenta(rs);
                }
            }
        }
        return null;
    }

    public List<DetalleVenta> buscarDetallesPorVenta(int idVenta) throws SQLException {
        List<DetalleVenta> detalles = new ArrayList<>();

        String sql = "SELECT dv.*, p.nombre_comercial as nombre_producto, i.lote "
                + "FROM detalle_venta dv "
                + "JOIN inventario i ON dv.id_inventario = i.id_inventario "
                + "JOIN producto p ON i.id_producto = p.id_producto "
                + "WHERE dv.id_venta = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idVenta);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    DetalleVenta d = new DetalleVenta();
                    d.setIdDetalle(rs.getInt("id_detalle"));
                    d.setIdVenta(rs.getInt("id_venta"));
                    d.setIdInventario(rs.getInt("id_inventario"));
                    d.setNombreProducto(rs.getString("nombre_producto"));
                    d.setLote(rs.getString("lote"));
                    d.setCantidad(rs.getInt("cantidad"));
                    d.setPrecioUnitario(rs.getBigDecimal("precio_unitario"));
                    d.setSubtotal(rs.getBigDecimal("subtotal"));
                    detalles.add(d);
                }
            }
        }
        return detalles;
    }

    public List<Venta> listarVentasPorUsuario(int idUsuario) throws SQLException {
        List<Venta> ventas = new ArrayList<>();

        String sql = "SELECT v.*, u.nombre as nombre_vendedor "
                + "FROM venta v "
                + "JOIN usuario u ON v.id_usuario = u.id_usuario "
                + "WHERE v.id_usuario = ? "
                + "ORDER BY v.fecha_hora DESC";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idUsuario);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ventas.add(mapearVenta(rs));
                }
            }
        }
        return ventas;
    }

    public List<Venta> listarVentasDelDia() throws SQLException {
        List<Venta> ventas = new ArrayList<>();

        String sql = "SELECT v.*, u.nombre as nombre_vendedor "
                + "FROM venta v "
                + "JOIN usuario u ON v.id_usuario = u.id_usuario "
                + "WHERE DATE(v.fecha_hora) = CURDATE() "
                + "ORDER BY v.fecha_hora DESC";

        try (PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                ventas.add(mapearVenta(rs));
            }
        }
        return ventas;
    }

    public List<Venta> listarTodasVentas() throws SQLException {
        List<Venta> ventas = new ArrayList<>();

        String sql = "SELECT v.*, u.nombre as nombre_vendedor "
                + "FROM venta v "
                + "JOIN usuario u ON v.id_usuario = u.id_usuario "
                + "ORDER BY v.fecha_hora DESC";

        try (PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                ventas.add(mapearVenta(rs));
            }
        }
        return ventas;
    }

    public boolean cancelarVenta(int idVenta) throws SQLException {
        String sql = "UPDATE venta SET estado = 'Cancelada' WHERE id_venta = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idVenta);
            return stmt.executeUpdate() > 0;
        }
    }

    public List<Venta> listarVentasDelMes() throws SQLException {
        List<Venta> ventas = new ArrayList<>();

        String sql = "SELECT v.*, u.nombre as nombre_vendedor "
                + "FROM venta v "
                + "JOIN usuario u ON v.id_usuario = u.id_usuario "
                + "WHERE MONTH(v.fecha_hora) = MONTH(CURDATE()) "
                + "AND YEAR(v.fecha_hora) = YEAR(CURDATE()) "
                + "ORDER BY v.fecha_hora DESC";

        try (PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                ventas.add(mapearVenta(rs));
            }
        }
        return ventas;
    }

    // Retorna lista de Object[]{nombreProducto, totalVendido} ordenada por cantidad
    public List<Object[]> productosMasVendidos() throws SQLException {
        List<Object[]> resultado = new ArrayList<>();

        String sql = "SELECT p.nombre_comercial, SUM(dv.cantidad) as total_vendido, "
                + "SUM(dv.subtotal) as ingreso_total "
                + "FROM detalle_venta dv "
                + "JOIN inventario i ON dv.id_inventario = i.id_inventario "
                + "JOIN producto p ON i.id_producto = p.id_producto "
                + "JOIN venta v ON dv.id_venta = v.id_venta "
                + "WHERE v.estado = 'Activa' "
                + "GROUP BY p.id_producto, p.nombre_comercial "
                + "ORDER BY total_vendido DESC "
                + "LIMIT 20";

        try (PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                resultado.add(new Object[]{
                    rs.getString("nombre_comercial"),
                    rs.getInt("total_vendido"),
                    rs.getBigDecimal("ingreso_total")
                });
            }
        }
        return resultado;
    }

    public List<Venta> listarVentasPorUserVendedor(String userVendedor) throws SQLException {
        List<Venta> ventas = new ArrayList<>();

        String sql = "SELECT v.*, u.nombre as nombre_vendedor "
                + "FROM venta v "
                + "JOIN usuario u ON v.id_usuario = u.id_usuario "
                + "WHERE u.user = ? "
                + "ORDER BY v.fecha_hora DESC";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, userVendedor);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ventas.add(mapearVenta(rs));
                }
            }
        }
        return ventas;
    }

    private Venta mapearVenta(ResultSet rs) throws SQLException {
        Venta v = new Venta();
        v.setIdVenta(rs.getInt("id_venta"));
        v.setFechaHora(rs.getTimestamp("fecha_hora"));
        v.setIdUsuario(rs.getInt("id_usuario"));
        v.setNombreVendedor(rs.getString("nombre_vendedor"));
        v.setSubtotal(rs.getBigDecimal("subtotal"));
        v.setDescuento(rs.getBigDecimal("descuento"));
        v.setTotalConDescuento(rs.getBigDecimal("total_con_descuento"));
        v.setIva(rs.getBigDecimal("iva"));
        v.setTotal(rs.getBigDecimal("total"));
        v.setMetodoPago(rs.getString("metodo_pago"));
        v.setEstado(rs.getString("estado"));
        return v;
    }
}
