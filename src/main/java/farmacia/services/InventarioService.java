package farmacia.services;

import farmacia.dao.InventarioDAO;
import farmacia.dao.ProductoDAO;
import farmacia.models.Inventario;
import farmacia.models.Producto;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class InventarioService {

    private InventarioDAO inventarioDAO;
    private ProductoDAO productoDAO;

    public InventarioService(Connection conn) {
        this.inventarioDAO = new InventarioDAO(conn);
        this.productoDAO = new ProductoDAO(conn);
    }

    public List<Inventario> listarTodos() throws SQLException {
        return inventarioDAO.listarTodos();
    }

    public Inventario buscarPorId(int idInventario) throws SQLException {
        if (idInventario <= 0) {
            System.out.println("ID invalido");
            return null;
        }
        return inventarioDAO.buscarPorId(idInventario);
    }

    public List<Inventario> buscarPorIdProducto(int idProducto) throws SQLException {
        if (idProducto <= 0) {
            System.out.println("ID de producto invalido");
            return List.of();
        }
        return inventarioDAO.buscarPorIdProducto(idProducto);
    }

    public List<Inventario> buscarBajoStock(int umbral) throws SQLException {
        if (umbral <= 0) {
            umbral = 10;
        }
        return inventarioDAO.buscarBajoStock(umbral);
    }

    public List<Inventario> buscarPorCaducar(int dias) throws SQLException {
        if (dias <= 0) {
            dias = 90;
        }
        return inventarioDAO.buscarPorCaducar(dias);
    }

    public boolean agregarLote(Inventario inventario) throws SQLException {
        if (inventario == null) {
            System.out.println("El inventario no puede ser nulo");
            return false;
        }

        if (inventario.getIdProducto() <= 0) {
            System.out.println("Debe seleccionar un producto valido");
            return false;
        }

        Producto p = productoDAO.buscarPorId(inventario.getIdProducto());
        if (p == null) {
            System.out.println("El producto no existe");
            return false;
        }

        if (inventario.getLote() == null || inventario.getLote().trim().isEmpty()) {
            System.out.println("El numero de lote es obligatorio");
            return false;
        }

        if (inventario.getFechaCaducidad() == null) {
            System.out.println("La fecha de caducidad es obligatoria");
            return false;
        }

        if (inventario.getStockActual() < 0) {
            System.out.println("El stock no puede ser negativo");
            return false;
        }

        if (inventario.getPrecioVenta() == null || inventario.getPrecioVenta().compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("El precio de venta debe ser mayor a 0");
            return false;
        }

        return inventarioDAO.insertar(inventario);
    }

    public boolean actualizarLote(Inventario inventario) throws SQLException {
        if (inventario == null || inventario.getIdInventario() <= 0) {
            System.out.println("Inventario invalido");
            return false;
        }

        if (inventario.getStockActual() < 0) {
            System.out.println("El stock no puede ser negativo");
            return false;
        }

        if (inventario.getPrecioVenta() == null || inventario.getPrecioVenta().compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("El precio de venta debe ser mayor a 0");
            return false;
        }

        return inventarioDAO.actualizar(inventario);
    }

    public boolean actualizarStock(int idInventario, int cantidadVendida) throws SQLException {
        if (idInventario <= 0) {
            System.out.println("ID de inventario invalido");
            return false;
        }

        Inventario i = inventarioDAO.buscarPorId(idInventario);
        if (i == null) {
            System.out.println("Lote no encontrado");
            return false;
        }

        int nuevoStock = i.getStockActual() - cantidadVendida;
        if (nuevoStock < 0) {
            System.out.println("Stock insuficiente. Stock actual: " + i.getStockActual());
            return false;
        }

        return inventarioDAO.actualizarStock(idInventario, nuevoStock);
    }

    public boolean eliminarLote(int idInventario) throws SQLException {
        if (idInventario <= 0) {
            System.out.println("ID invalido");
            return false;
        }

        Inventario i = inventarioDAO.buscarPorId(idInventario);
        if (i == null) {
            System.out.println("Lote no encontrado");
            return false;
        }

        boolean eliminado = inventarioDAO.eliminar(idInventario);
        if (!eliminado) {
            System.out.println("No se puede eliminar: el lote tiene ventas asociadas");
        }
        return eliminado;
    }

    public int getStockTotalPorProducto(int idProducto) throws SQLException {
        return inventarioDAO.getStockTotalPorProducto(idProducto);
    }
}
