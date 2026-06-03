package farmacia.menus;

import farmacia.db.Conexion;
import farmacia.models.DetalleVenta;
import farmacia.models.Inventario;
import farmacia.models.Producto;
import farmacia.models.Usuario;
import farmacia.models.Venta;
import farmacia.services.InventarioService;
import farmacia.services.ProductoService;
import farmacia.services.VentaService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class MenuVendedor {

    private static Scanner scanner = new Scanner(System.in);
    private static Connection conn;
    private static Usuario usuarioActual;

    // ==================== UTILIDADES ====================
    private static String truncar(String texto, int max) {
        if (texto == null) {
            return "...";
        }
        return texto.length() > max ? texto.substring(0, max - 3) + "..." : texto;
    }

    private static boolean confirmar(String mensaje) {
        System.out.print(mensaje + " (s/n): ");
        return scanner.nextLine().trim().equalsIgnoreCase("s");
    }

    // ==================== INICIO ====================
    public static void iniciar(Usuario usuario) {
        usuarioActual = usuario;
        try {
            conn = Conexion.getConnection();
            mostrarMenuPrincipal();
        } catch (SQLException e) {
            System.out.println("Error de conexion: " + e.getMessage());
        } finally {
            Conexion.cerrarConexion(conn);
        }
    }

    private static void mostrarMenuPrincipal() {
        boolean salir = false;
        while (!salir) {
            System.out.println("\n----------------------------------------");
            System.out.println("           MENU VENDEDOR");
            System.out.println("----------------------------------------");
            System.out.println("Vendedor: " + usuarioActual.getNombre());
            System.out.println("----------------------------------------");
            System.out.println("1. Registrar venta");
            System.out.println("2. Consultar productos y stock");
            System.out.println("3. Mis ventas");
            System.out.println("0. Cerrar sesion");
            System.out.print("Opcion: ");

            try {
                int opcion = Integer.parseInt(scanner.nextLine().trim());
                switch (opcion) {
                    case 1:
                        registrarVenta();
                        break;
                    case 2:
                        consultarProductosYStock();
                        break;
                    case 3:
                        misVentas();
                        break;
                    case 0:
                        if (confirmar("Confirmar cierre de sesion")) {
                            System.out.println("Cerrando sesion...");
                            salir = true;
                        }
                        break;
                    default:
                        System.out.println("Opcion no valida");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Ingrese un numero");
            }
        }
    }

    // ==================== CONSULTAR PRODUCTOS ====================
    private static void consultarProductosYStock() {
        System.out.println("\n--- PRODUCTOS Y STOCK ---");
        try {
            ProductoService productoService = new ProductoService(conn);
            InventarioService inventarioService = new InventarioService(conn);
            List<Producto> productos = productoService.listarTodos();

            if (productos.isEmpty()) {
                System.out.println("No hay productos registrados");
                return;
            }

            System.out.println("\n" + String.format("%-5s | %-25s | %-20s | %-12s | %-10s | %-8s | %-8s | %-15s | %-7s",
                    "ID", "Nombre Comercial", "Sustancia Activa", "Laboratorio",
                    "Disponible", "Stock", "Costo", "Presentacion", "Receta"));
            System.out.println("-".repeat(120));

            for (Producto p : productos) {
                List<Inventario> lotes = inventarioService.buscarPorIdProducto(p.getIdProducto());
                int stockTotal = lotes.stream().mapToInt(Inventario::getStockActual).sum();
                BigDecimal precioVenta = lotes.stream()
                        .filter(l -> l.getStockActual() > 0)
                        .min(Comparator.comparing(Inventario::getFechaCaducidad))
                        .map(Inventario::getPrecioVenta)
                        .orElse(BigDecimal.ZERO);

                System.out.println(String.format("%-5s | %-25s | %-20s | %-12s | %-10s | %-8s | %-8s | %-15s | %-7s",
                        p.getIdProducto(),
                        truncar(p.getNombreComercial(), 25),
                        truncar(p.getSustanciaActiva(), 20),
                        truncar(p.getMarcaLaboratorio(), 12),
                        stockTotal > 0 ? "Activo" : "Inactivo",
                        stockTotal,
                        "$" + precioVenta,
                        truncar(p.getPresentacion(), 15),
                        p.isRequiereReceta() ? "Si" : "No"));
            }
            System.out.println("-".repeat(120));
            System.out.println("Total productos: " + productos.size());

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ==================== REGISTRAR VENTA ====================
    private static void registrarVenta() {
        System.out.println("\n--- REGISTRAR VENTA ---");

        List<DetalleVenta> carrito = new ArrayList<>();

        try {
            ProductoService productoService = new ProductoService(conn);
            InventarioService inventarioService = new InventarioService(conn);

            // ── AGREGAR PRODUCTOS ──────────────────────────────────────
            boolean agregarMas = true;
            while (agregarMas) {

                System.out.print("\nBuscar producto (nombre o sustancia activa): ");
                String criterio = scanner.nextLine().trim();
                if (criterio.isEmpty()) {
                    System.out.println("Ingrese un criterio de busqueda");
                    continue;
                }

                List<Producto> encontrados = productoService.buscarPorNombre(criterio);
                if (encontrados.isEmpty()) {
                    System.out.println("No se encontraron productos con: " + criterio);
                    System.out.print("Desea buscar otro producto? (s/n): ");
                    agregarMas = scanner.nextLine().trim().equalsIgnoreCase("s");
                    continue;
                }

                // Mostrar resultados de busqueda
                System.out.println("\n" + String.format("%-5s | %-25s | %-20s | %-8s | %-8s",
                        "ID", "Nombre Comercial", "Sustancia Activa", "Stock", "Precio"));
                System.out.println("-".repeat(73));
                for (Producto p : encontrados) {
                    List<Inventario> lotes = inventarioService.buscarPorIdProducto(p.getIdProducto());
                    int stockTotal = lotes.stream().mapToInt(Inventario::getStockActual).sum();
                    BigDecimal precio = lotes.stream()
                            .filter(l -> l.getStockActual() > 0)
                            .min(Comparator.comparing(Inventario::getFechaCaducidad))
                            .map(Inventario::getPrecioVenta)
                            .orElse(BigDecimal.ZERO);
                    System.out.println(String.format("%-5s | %-25s | %-20s | %-8s | %-8s",
                            p.getIdProducto(),
                            truncar(p.getNombreComercial(), 25),
                            truncar(p.getSustanciaActiva(), 20),
                            stockTotal,
                            "$" + precio));
                }
                System.out.println("-".repeat(73));

                System.out.print("ID del producto a agregar (0 para buscar otro): ");
                int idProducto;
                try {
                    idProducto = Integer.parseInt(scanner.nextLine().trim());
                } catch (NumberFormatException e) {
                    System.out.println("ID invalido");
                    return;  // error -> regresa al menu
                }

                if (idProducto == 0) {
                    continue;
                }

                Producto producto = productoService.buscarPorId(idProducto);
                if (producto == null) {
                    System.out.println("Producto no encontrado");
                    return;
                }

                // Lote con caducidad mas proxima con stock
                List<Inventario> lotes = inventarioService.buscarPorIdProducto(idProducto);
                Inventario loteDisponible = lotes.stream()
                        .filter(l -> l.getStockActual() > 0)
                        .min(Comparator.comparing(Inventario::getFechaCaducidad))
                        .orElse(null);

                if (loteDisponible == null) {
                    System.out.println("Sin stock disponible: " + producto.getNombreComercial());
                    System.out.print("Desea agregar otro producto? (s/n): ");
                    agregarMas = scanner.nextLine().trim().equalsIgnoreCase("s");
                    continue;
                }

                // Stock disponible considerando lo ya en carrito
                int yaEnCarrito = carrito.stream()
                        .filter(d -> d.getIdInventario() == loteDisponible.getIdInventario())
                        .mapToInt(DetalleVenta::getCantidad).sum();
                int stockDisponible = loteDisponible.getStockActual() - yaEnCarrito;

                if (stockDisponible <= 0) {
                    System.out.println("Ya agregaste todo el stock disponible de este producto");
                    System.out.print("Desea agregar otro producto? (s/n): ");
                    agregarMas = scanner.nextLine().trim().equalsIgnoreCase("s");
                    continue;
                }

                System.out.println("----------------------------------------");
                System.out.println("Producto:    " + producto.getNombreComercial());
                System.out.println("Laboratorio: " + producto.getMarcaLaboratorio());
                System.out.println("Lote:        " + loteDisponible.getLote()
                        + " (cad: " + loteDisponible.getFechaCaducidad() + ")");
                System.out.println("Precio:      $" + loteDisponible.getPrecioVenta());
                System.out.println("Stock:       " + stockDisponible + " unidades");
                System.out.println("----------------------------------------");

                System.out.print("Cantidad (max " + stockDisponible + "): ");
                int cantidad;
                try {
                    cantidad = Integer.parseInt(scanner.nextLine().trim());
                } catch (NumberFormatException e) {
                    System.out.println("Cantidad invalida");
                    return;
                }

                if (cantidad <= 0 || cantidad > stockDisponible) {
                    System.out.println("Cantidad invalida (debe ser entre 1 y " + stockDisponible + ")");
                    return;
                }

                // Sumar si el mismo lote ya está en carrito
                boolean yaExiste = false;
                for (DetalleVenta d : carrito) {
                    if (d.getIdInventario() == loteDisponible.getIdInventario()) {
                        int nueva = d.getCantidad() + cantidad;
                        d.setCantidad(nueva);
                        d.setSubtotal(d.getPrecioUnitario().multiply(new BigDecimal(nueva)));
                        yaExiste = true;
                        break;
                    }
                }
                if (!yaExiste) {
                    DetalleVenta detalle = new DetalleVenta();
                    detalle.setIdInventario(loteDisponible.getIdInventario());
                    detalle.setNombreProducto(producto.getNombreComercial());
                    detalle.setLote(loteDisponible.getLote());
                    detalle.setCantidad(cantidad);
                    detalle.setPrecioUnitario(loteDisponible.getPrecioVenta());
                    detalle.setSubtotal(loteDisponible.getPrecioVenta().multiply(new BigDecimal(cantidad)));
                    carrito.add(detalle);
                }

                System.out.println("Agregado: " + cantidad + "x " + producto.getNombreComercial()
                        + " = $" + loteDisponible.getPrecioVenta().multiply(new BigDecimal(cantidad)));

                System.out.print("Desea agregar otro producto? (s/n): ");
                agregarMas = scanner.nextLine().trim().equalsIgnoreCase("s");
            }

            if (carrito.isEmpty()) {
                System.out.println("No se agregaron productos. Operacion cancelada.");
                return;
            }

            // ── RESUMEN DEL CARRITO ────────────────────────────────────
            BigDecimal subtotal = BigDecimal.ZERO;
            System.out.println("\n========== RESUMEN DE VENTA ==========");
            System.out.println(String.format("%-25s | %-6s | %-10s | %-10s",
                    "Producto", "Cant.", "Precio", "Subtotal"));
            System.out.println("-".repeat(58));
            for (DetalleVenta d : carrito) {
                System.out.println(String.format("%-25s | %-6s | %-10s | %-10s",
                        truncar(d.getNombreProducto(), 25),
                        d.getCantidad(),
                        "$" + d.getPrecioUnitario(),
                        "$" + d.getSubtotal()));
                subtotal = subtotal.add(d.getSubtotal());
            }
            System.out.println("-".repeat(58));
            System.out.println("Subtotal: $" + subtotal);

            // ── DESCUENTO EN PORCENTAJE ────────────────────────────────
            System.out.print("Descuento en % (0 si no hay): ");
            BigDecimal porcentajeDescuento;
            try {
                porcentajeDescuento = new BigDecimal(scanner.nextLine().trim());
                if (porcentajeDescuento.compareTo(BigDecimal.ZERO) < 0
                        || porcentajeDescuento.compareTo(new BigDecimal("100")) > 0) {
                    System.out.println("Porcentaje invalido, se aplica 0%");
                    porcentajeDescuento = BigDecimal.ZERO;
                }
            } catch (NumberFormatException e) {
                System.out.println("Valor invalido, descuento en 0%");
                porcentajeDescuento = BigDecimal.ZERO;
            }

            BigDecimal descuentoAplicado = subtotal
                    .multiply(porcentajeDescuento)
                    .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
            BigDecimal totalConDescuento = subtotal.subtract(descuentoAplicado);
            BigDecimal iva = totalConDescuento.multiply(new BigDecimal("0.16"))
                    .setScale(2, RoundingMode.HALF_UP);
            BigDecimal total = totalConDescuento.add(iva);

            System.out.println("\nSubtotal:             $" + subtotal);
            System.out.println("Descuento (" + porcentajeDescuento + "%):       $" + descuentoAplicado);
            System.out.println("Total con descuento:  $" + totalConDescuento);
            System.out.println("IVA (16%):            $" + iva);
            System.out.println("TOTAL A PAGAR:        $" + total);

            // ── METODO DE PAGO PRIMERO ─────────────────────────────────
            System.out.println("\nMetodo de pago:");
            System.out.println("1. Efectivo");
            System.out.println("2. Tarjeta");
            System.out.println("3. Transferencia");
            System.out.print("Opcion: ");
            String metodoPago;
            try {
                int mp = Integer.parseInt(scanner.nextLine().trim());
                if (mp == 1) {
                    metodoPago = "Efectivo"; 
                }else if (mp == 2) {
                    metodoPago = "Tarjeta"; 
                }else if (mp == 3) {
                    metodoPago = "Transferencia"; 
                }else {
                    System.out.println("Opcion invalida. Venta cancelada.");
                    return;
                }
            } catch (NumberFormatException e) {
                System.out.println("Opcion invalida. Venta cancelada.");
                return;
            }

            // ── CONFIRMACION FINAL ─────────────────────────────────────
            System.out.println("\n1. Finalizar venta");
            System.out.println("2. Cancelar");
            System.out.print("Opcion: ");
            String opFinal = scanner.nextLine().trim();
            if (!opFinal.equals("1")) {
                System.out.println("Venta cancelada.");
                return;
            }

            // ── REGISTRAR ──────────────────────────────────────────────
            Venta venta = new Venta();
            venta.setFechaHora(new Timestamp(System.currentTimeMillis()));
            venta.setIdUsuario(usuarioActual.getIdUsuario());
            venta.setSubtotal(subtotal);
            venta.setDescuento(descuentoAplicado);
            venta.setTotalConDescuento(totalConDescuento);
            venta.setIva(iva);
            venta.setTotal(total);
            venta.setMetodoPago(metodoPago);
            venta.setEstado("Activa");

            VentaService ventaService = new VentaService(conn);
            int idVenta = ventaService.registrarVenta(venta, carrito);

            if (idVenta > 0) {
                System.out.println("\n========================================");
                System.out.println("     VENTA REGISTRADA EXITOSAMENTE");
                System.out.println("========================================");
                System.out.println("ID de venta:    " + idVenta);
                System.out.println("Total:          $" + total);
                System.out.println("Metodo de pago: " + metodoPago);
                System.out.println("Gracias por su compra");
            } else {
                System.out.println("Error al registrar la venta");
            }

        } catch (SQLException e) {
            System.out.println("Error en la base de datos: " + e.getMessage());
        }
    }

    // ==================== MIS VENTAS ====================
    private static void misVentas() {
        System.out.println("\n--- MIS VENTAS ---");
        try {
            VentaService service = new VentaService(conn);
            List<Venta> ventas = service.listarVentasPorUsuario(usuarioActual.getIdUsuario());

            if (ventas.isEmpty()) {
                System.out.println("No has realizado ninguna venta");
                return;
            }

            System.out.println("\n" + String.format("%-6s | %-21s | %-10s | %-13s | %-12s",
                    "ID", "Fecha", "Total", "Metodo", "Estado"));
            System.out.println("-".repeat(72));
            for (Venta v : ventas) {
                System.out.println(String.format("%-6s | %-21s | %-10s | %-13s | %-12s",
                        v.getIdVenta(),
                        truncar(v.getFechaHora() != null ? v.getFechaHora().toString() : "...", 21),
                        "$" + v.getTotal(),
                        truncar(v.getMetodoPago(), 13),
                        truncar(v.getEstado(), 12)));
            }
            System.out.println("-".repeat(72));

            System.out.println("\nOpciones:");
            System.out.println("1. Ver detalle de una venta");
            System.out.println("2. Cancelar una venta del dia");
            System.out.println("0. Regresar");
            System.out.print("Opcion: ");

            try {
                int opcion = Integer.parseInt(scanner.nextLine().trim());
                if (opcion == 1) {
                    System.out.print("ID de la venta: ");
                    int id = Integer.parseInt(scanner.nextLine().trim());
                    if (id > 0) {
                        verDetalleVenta(id);
                    }
                } else if (opcion == 2) {
                    cancelarMiVenta(service);
                }
            } catch (NumberFormatException e) {
                System.out.println("ID invalido");
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void verDetalleVenta(int idVenta) {
        try {
            VentaService service = new VentaService(conn);
            Venta venta = service.buscarVentaPorId(idVenta);
            if (venta == null) {
                System.out.println("Venta no encontrada");
                return;
            }

            // Verificar que la venta sea del vendedor actual
            if (venta.getIdUsuario() != usuarioActual.getIdUsuario()) {
                System.out.println("No tienes permiso para ver esa venta");
                return;
            }

            System.out.println("\n========== DETALLE DE VENTA ==========");
            System.out.println("ID Venta:          " + venta.getIdVenta());
            System.out.println("Fecha:             " + venta.getFechaHora());
            System.out.println("Subtotal:          $" + venta.getSubtotal());
            System.out.println("Descuento:         $" + venta.getDescuento());
            System.out.println("Total c/descuento: $" + venta.getTotalConDescuento());
            System.out.println("IVA (16%):         $" + venta.getIva());
            System.out.println("TOTAL:             $" + venta.getTotal());
            System.out.println("Metodo de pago:    " + venta.getMetodoPago());
            System.out.println("Estado:            " + venta.getEstado());
            System.out.println("==========================================");

            List<DetalleVenta> detalles = service.buscarDetallesPorVenta(idVenta);
            if (!detalles.isEmpty()) {
                System.out.println("\n--- PRODUCTOS ---");
                System.out.println(String.format("%-25s | %-12s | %-8s | %-12s | %-10s",
                        "Producto", "Lote", "Cant.", "Precio Unit.", "Subtotal"));
                System.out.println("-".repeat(75));
                for (DetalleVenta d : detalles) {
                    System.out.println(String.format("%-25s | %-12s | %-8s | %-12s | %-10s",
                            truncar(d.getNombreProducto(), 25),
                            truncar(d.getLote(), 12),
                            d.getCantidad(),
                            "$" + d.getPrecioUnitario(),
                            "$" + d.getSubtotal()));
                }
                System.out.println("-".repeat(75));
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void cancelarMiVenta(VentaService service) {
        System.out.println("\n--- CANCELAR VENTA ---");
        System.out.print("ID de la venta a cancelar: ");
        try {
            int id = Integer.parseInt(scanner.nextLine().trim());
            Venta venta = service.buscarVentaPorId(id);

            if (venta == null) {
                System.out.println("Venta no encontrada");
                return;
            }

            if (venta.getIdUsuario() != usuarioActual.getIdUsuario()) {
                System.out.println("No puedes cancelar ventas de otro vendedor");
                return;
            }

            // Solo ventas del dia
            java.sql.Date hoy = new java.sql.Date(System.currentTimeMillis());
            java.sql.Date fechaVenta = new java.sql.Date(venta.getFechaHora().getTime());
            if (!fechaVenta.toString().equals(hoy.toString())) {
                System.out.println("Solo puedes cancelar ventas realizadas hoy");
                return;
            }

            if (!"Activa".equals(venta.getEstado())) {
                System.out.println("Solo se pueden cancelar ventas en estado Activa. Estado: " + venta.getEstado());
                return;
            }

            System.out.println("\nVenta a cancelar:");
            System.out.println("  ID:    " + venta.getIdVenta());
            System.out.println("  Fecha: " + venta.getFechaHora());
            System.out.println("  Total: $" + venta.getTotal());

            if (!confirmar("Confirmar cancelacion")) {
                System.out.println("Operacion cancelada");
                return;
            }

            // Vendedor cancela sin devolver stock (solo cambia estado)
            System.out.println(service.cancelarVenta(id)
                    ? "Venta cancelada exitosamente"
                    : "No se pudo cancelar la venta");

        } catch (NumberFormatException e) {
            System.out.println("ID invalido");
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
