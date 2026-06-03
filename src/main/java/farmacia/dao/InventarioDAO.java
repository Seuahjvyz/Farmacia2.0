package farmacia.dao;

import farmacia.models.Inventario;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class InventarioDAO {

    private Connection conn;

    public InventarioDAO(Connection conn) {
        this.conn = conn;
    }

    public List<Inventario> listarTodos() throws SQLException {
        List<Inventario> inventarios = new ArrayList<>();

        String sql = "SELECT i.*, p.nombre_comercial as nombre_producto "
                + "FROM inventario i "
                + "JOIN producto p ON i.id_producto = p.id_producto "
                + "ORDER BY p.nombre_comercial, i.fecha_caducidad";

        try (PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                inventarios.add(mapearInventario(rs));
            }
        }
        return inventarios;
    }

    public Inventario buscarPorId(int idInventario) throws SQLException {
        String sql = "SELECT i.*, p.nombre_comercial as nombre_producto "
                + "FROM inventario i "
                + "JOIN producto p ON i.id_producto = p.id_producto "
                + "WHERE i.id_inventario = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idInventario);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearInventario(rs);
                }
            }
        }
        return null;
    }

    public List<Inventario> buscarPorIdProducto(int idProducto) throws SQLException {
        List<Inventario> inventarios = new ArrayList<>();

        String sql = "SELECT i.*, p.nombre_comercial as nombre_producto "
                + "FROM inventario i "
                + "JOIN producto p ON i.id_producto = p.id_producto "
                + "WHERE i.id_producto = ? "
                + "ORDER BY i.fecha_caducidad";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idProducto);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    inventarios.add(mapearInventario(rs));
                }
            }
        }
        return inventarios;
    }

    public List<Inventario> buscarBajoStock(int umbral) throws SQLException {
        List<Inventario> inventarios = new ArrayList<>();

        String sql = "SELECT i.*, p.nombre_comercial as nombre_producto "
                + "FROM inventario i "
                + "JOIN producto p ON i.id_producto = p.id_producto "
                + "WHERE i.stock_actual < ? AND i.stock_actual > 0 "
                + "ORDER BY i.stock_actual";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, umbral);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    inventarios.add(mapearInventario(rs));
                }
            }
        }
        return inventarios;
    }

    public List<Inventario> buscarPorCaducar(int dias) throws SQLException {
        List<Inventario> inventarios = new ArrayList<>();

        String sql = "SELECT i.*, p.nombre_comercial as nombre_producto "
                + "FROM inventario i "
                + "JOIN producto p ON i.id_producto = p.id_producto "
                + "WHERE i.fecha_caducidad BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL ? DAY) "
                + "AND i.stock_actual > 0 "
                + "ORDER BY i.fecha_caducidad";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, dias);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    inventarios.add(mapearInventario(rs));
                }
            }
        }
        return inventarios;
    }

    public boolean insertar(Inventario inventario) throws SQLException {
        String sql = "INSERT INTO inventario (id_producto, lote, fecha_caducidad, "
                + "stock_actual, precio_compra, precio_venta) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, inventario.getIdProducto());
            stmt.setString(2, inventario.getLote());
            stmt.setDate(3, inventario.getFechaCaducidad());
            stmt.setInt(4, inventario.getStockActual());
            stmt.setBigDecimal(5, inventario.getPrecioCompra());
            stmt.setBigDecimal(6, inventario.getPrecioVenta());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        inventario.setIdInventario(generatedKeys.getInt(1));
                        return true;
                    }
                }
            }
            return false;
        }
    }

    public boolean actualizar(Inventario inventario) throws SQLException {
        String sql = "UPDATE inventario SET id_producto = ?, lote = ?, fecha_caducidad = ?, "
                + "stock_actual = ?, precio_compra = ?, precio_venta = ? "
                + "WHERE id_inventario = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, inventario.getIdProducto());
            stmt.setString(2, inventario.getLote());
            stmt.setDate(3, inventario.getFechaCaducidad());
            stmt.setInt(4, inventario.getStockActual());
            stmt.setBigDecimal(5, inventario.getPrecioCompra());
            stmt.setBigDecimal(6, inventario.getPrecioVenta());
            stmt.setInt(7, inventario.getIdInventario());

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean actualizarStock(int idInventario, int nuevoStock) throws SQLException {
        String sql = "UPDATE inventario SET stock_actual = ? WHERE id_inventario = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, nuevoStock);
            stmt.setInt(2, idInventario);

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int idInventario) throws SQLException {
        String checkSql = "SELECT COUNT(*) FROM detalle_venta WHERE id_inventario = ?";
        try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            checkStmt.setInt(1, idInventario);
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                return false;
            }
        }

        String sql = "DELETE FROM inventario WHERE id_inventario = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idInventario);
            return stmt.executeUpdate() > 0;
        }
    }

    public int getStockTotalPorProducto(int idProducto) throws SQLException {
        String sql = "SELECT COALESCE(SUM(stock_actual), 0) as stock_total "
                + "FROM inventario WHERE id_producto = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idProducto);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("stock_total");
                }
            }
        }
        return 0;
    }

    private Inventario mapearInventario(ResultSet rs) throws SQLException {
        Inventario i = new Inventario();
        i.setIdInventario(rs.getInt("id_inventario"));
        i.setIdProducto(rs.getInt("id_producto"));
        i.setNombreProducto(rs.getString("nombre_producto"));
        i.setLote(rs.getString("lote"));
        i.setFechaCaducidad(rs.getDate("fecha_caducidad"));
        i.setStockActual(rs.getInt("stock_actual"));
        i.setPrecioCompra(rs.getBigDecimal("precio_compra"));
        i.setPrecioVenta(rs.getBigDecimal("precio_venta"));
        return i;
    }
}
