package farmacia.dao;

import farmacia.models.Producto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO {

    private Connection conn;

    public ProductoDAO(Connection conn) {
        this.conn = conn;
    }

    // LISTAR todos los productos (ordenado por ID)
    public List<Producto> listarTodos() throws SQLException {
        List<Producto> productos = new ArrayList<>();

        String sql = "SELECT * FROM producto ORDER BY id_producto";

        try (PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                productos.add(mapearProducto(rs));
            }
        }
        return productos;
    }

    // BUSCAR por ID
    public Producto buscarPorId(int idProducto) throws SQLException {
        String sql = "SELECT * FROM producto WHERE id_producto = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idProducto);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearProducto(rs);
                }
            }
        }
        return null;
    }

    // BUSCAR por nombre comercial o sustancia activa (búsqueda parcial)
    public List<Producto> buscarPorNombre(String criterio) throws SQLException {
        List<Producto> productos = new ArrayList<>();

        // Busca en nombre_comercial O en sustancia_activa
        String sql = "SELECT * FROM producto WHERE LOWER(nombre_comercial) LIKE LOWER(?) "
                + "OR LOWER(sustancia_activa) LIKE LOWER(?) ORDER BY id_producto";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            String busqueda = "%" + criterio + "%";
            stmt.setString(1, busqueda);
            stmt.setString(2, busqueda);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    productos.add(mapearProducto(rs));
                }
            }
        }
        return productos;
    }

    // INSERTAR nuevo producto (retorna el ID generado)
    public int insertar(Producto producto) throws SQLException {
        String sql = "INSERT INTO producto (nombre_comercial, sustancia_activa, "
                + "concentracion, contenido_total, descripcion, marca_laboratorio, "
                + "forma_farmaceutica, via_administracion, presentacion, es_patente, "
                + "requiere_receta, requiere_refrigeracion, ubicacion_anaquel) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, producto.getNombreComercial());
            stmt.setString(2, producto.getSustanciaActiva());
            stmt.setString(3, producto.getConcentracion());
            stmt.setString(4, producto.getContenidoTotal());
            stmt.setString(5, producto.getDescripcion());
            stmt.setString(6, producto.getMarcaLaboratorio());
            stmt.setString(7, producto.getFormaFarmaceutica());
            stmt.setString(8, producto.getViaAdministracion());
            stmt.setString(9, producto.getPresentacion());
            stmt.setBoolean(10, producto.isEsPatente());
            stmt.setBoolean(11, producto.isRequiereReceta());
            stmt.setBoolean(12, producto.isRequiereRefrigeracion());
            stmt.setString(13, producto.getUbicacionAnaquel());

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

    // ACTUALIZAR producto
    public boolean actualizar(Producto producto) throws SQLException {
        String sql = "UPDATE producto SET nombre_comercial = ?, sustancia_activa = ?, "
                + "concentracion = ?, contenido_total = ?, descripcion = ?, "
                + "marca_laboratorio = ?, forma_farmaceutica = ?, via_administracion = ?, "
                + "presentacion = ?, es_patente = ?, requiere_receta = ?, "
                + "requiere_refrigeracion = ?, ubicacion_anaquel = ? "
                + "WHERE id_producto = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, producto.getNombreComercial());
            stmt.setString(2, producto.getSustanciaActiva());
            stmt.setString(3, producto.getConcentracion());
            stmt.setString(4, producto.getContenidoTotal());
            stmt.setString(5, producto.getDescripcion());
            stmt.setString(6, producto.getMarcaLaboratorio());
            stmt.setString(7, producto.getFormaFarmaceutica());
            stmt.setString(8, producto.getViaAdministracion());
            stmt.setString(9, producto.getPresentacion());
            stmt.setBoolean(10, producto.isEsPatente());
            stmt.setBoolean(11, producto.isRequiereReceta());
            stmt.setBoolean(12, producto.isRequiereRefrigeracion());
            stmt.setString(13, producto.getUbicacionAnaquel());
            stmt.setInt(14, producto.getIdProducto());

            return stmt.executeUpdate() > 0;
        }
    }

    // ELIMINAR producto (solo si no tiene inventario asociado)
    public boolean eliminar(int idProducto) throws SQLException {
        // Primero verificar si tiene inventario asociado
        String checkSql = "SELECT COUNT(*) FROM inventario WHERE id_producto = ?";
        try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            checkStmt.setInt(1, idProducto);
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                // Tiene inventario, no se puede eliminar
                return false;
            }
        }

        String sql = "DELETE FROM producto WHERE id_producto = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idProducto);
            return stmt.executeUpdate() > 0;
        }
    }

    // Mapear ResultSet a objeto Producto
    private Producto mapearProducto(ResultSet rs) throws SQLException {
        Producto p = new Producto();
        p.setIdProducto(rs.getInt("id_producto"));
        p.setNombreComercial(rs.getString("nombre_comercial"));
        p.setSustanciaActiva(rs.getString("sustancia_activa"));
        p.setConcentracion(rs.getString("concentracion"));
        p.setContenidoTotal(rs.getString("contenido_total"));
        p.setDescripcion(rs.getString("descripcion"));
        p.setMarcaLaboratorio(rs.getString("marca_laboratorio"));
        p.setFormaFarmaceutica(rs.getString("forma_farmaceutica"));
        p.setViaAdministracion(rs.getString("via_administracion"));
        p.setPresentacion(rs.getString("presentacion"));
        p.setEsPatente(rs.getBoolean("es_patente"));
        p.setRequiereReceta(rs.getBoolean("requiere_receta"));
        p.setRequiereRefrigeracion(rs.getBoolean("requiere_refrigeracion"));
        p.setUbicacionAnaquel(rs.getString("ubicacion_anaquel"));
        p.setFechaRegistro(rs.getTimestamp("fecha_registro"));
        return p;
    }
}
