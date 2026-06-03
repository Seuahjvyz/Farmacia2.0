package farmacia.services;

import farmacia.dao.ProductoDAO;
import farmacia.models.Producto;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class ProductoService {

    private ProductoDAO productoDAO;

    public ProductoService(Connection conn) {
        this.productoDAO = new ProductoDAO(conn);
    }

    // Listar todos los productos
    public List<Producto> listarTodos() throws SQLException {
        return productoDAO.listarTodos();
    }

    // Buscar por ID
    public Producto buscarPorId(int idProducto) throws SQLException {
        if (idProducto <= 0) {
            System.out.println("ID inválido");
            return null;
        }
        return productoDAO.buscarPorId(idProducto);
    }

    // Buscar por nombre o sustancia activa
    public List<Producto> buscarPorNombre(String criterio) throws SQLException {
        if (criterio == null || criterio.trim().isEmpty()) {
            System.out.println("El criterio de búsqueda no puede estar vacío");
            return List.of();
        }
        return productoDAO.buscarPorNombre(criterio);
    }

    // Crear producto
    public boolean crearProducto(Producto producto) throws SQLException {
        // Validaciones
        if (producto == null) {
            System.out.println("El producto no puede ser nulo");
            return false;
        }

        if (producto.getNombreComercial() == null || producto.getNombreComercial().trim().isEmpty()) {
            System.out.println("El nombre comercial es obligatorio");
            return false;
        }

        if (producto.getSustanciaActiva() == null || producto.getSustanciaActiva().trim().isEmpty()) {
            System.out.println("La sustancia activa es obligatoria");
            return false;
        }

        if (producto.getMarcaLaboratorio() == null || producto.getMarcaLaboratorio().trim().isEmpty()) {
            System.out.println("La marca/laboratorio es obligatoria");
            return false;
        }

        if (producto.getFormaFarmaceutica() == null || producto.getFormaFarmaceutica().trim().isEmpty()) {
            System.out.println("La forma farmacéutica es obligatoria");
            return false;
        }

        int id = productoDAO.insertar(producto);
        if (id > 0) {
            producto.setIdProducto(id);
            return true;
        }
        return false;
    }

    // Actualizar producto
    public boolean actualizarProducto(Producto producto) throws SQLException {
        if (producto == null || producto.getIdProducto() <= 0) {
            System.out.println("Producto inválido");
            return false;
        }

        if (producto.getNombreComercial() == null || producto.getNombreComercial().trim().isEmpty()) {
            System.out.println("El nombre comercial es obligatorio");
            return false;
        }

        return productoDAO.actualizar(producto);
    }

    // Eliminar producto
    public boolean eliminarProducto(int idProducto) throws SQLException {
        if (idProducto <= 0) {
            System.out.println("ID inválido");
            return false;
        }

        Producto p = productoDAO.buscarPorId(idProducto);
        if (p == null) {
            System.out.println("Producto no encontrado");
            return false;
        }

        boolean eliminado = productoDAO.eliminar(idProducto);
        if (!eliminado) {
            System.out.println("No se puede eliminar: el producto tiene inventario asociado");
        }
        return eliminado;
    }
}
