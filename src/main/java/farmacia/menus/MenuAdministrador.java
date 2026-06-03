package farmacia.menus;

import farmacia.db.Conexion;
import farmacia.models.DetalleVenta;
import farmacia.models.Inventario;
import farmacia.models.Producto;
import farmacia.models.Usuario;
import farmacia.models.Venta;
import farmacia.services.InventarioService;
import farmacia.services.ProductoService;
import farmacia.services.UsuarioService;
import farmacia.services.VentaService;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class MenuAdministrador {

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
            System.out.println("\n========================================");
            System.out.println("         MENU ADMINISTRADOR");
            System.out.println("========================================");
            System.out.println("Administrador: " + usuarioActual.getNombre());
            System.out.println("----------------------------------------");
            System.out.println("1. Usuarios");
            System.out.println("2. Productos");
            System.out.println("3. Ventas");
            System.out.println("0. Cerrar sesion");
            System.out.print("Opcion: ");
            try {
                int opcion = Integer.parseInt(scanner.nextLine().trim());
                switch (opcion) {
                    case 1:
                        menuUsuarios();
                        break;
                    case 2:
                        menuProductos();
                        break;
                    case 3:
                        menuVentas();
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

    // ==================== USUARIOS ====================
    private static void menuUsuarios() {
        boolean regresar = false;
        while (!regresar) {
            System.out.println("\n----------------------------------------");
            System.out.println("           MENU USUARIOS");
            System.out.println("----------------------------------------");
            System.out.println("1. Agregar usuario");
            System.out.println("2. Editar usuario");
            System.out.println("3. Eliminar usuario");
            System.out.println("4. Ver todos los usuarios");
            System.out.println("5. Buscar usuario");
            System.out.println("6. Regresar");
            System.out.print("Opcion: ");
            try {
                int opcion = Integer.parseInt(scanner.nextLine().trim());
                switch (opcion) {
                    case 1:
                        agregarUsuario();
                        break;
                    case 2:
                        editarUsuario();
                        break;
                    case 3:
                        eliminarUsuario();
                        break;
                    case 4:
                        consultarUsuarios();
                        break;
                    case 5:
                        buscarUsuario();
                        break;
                    case 6:
                        regresar = true;
                        break;
                    default:
                        System.out.println("Opcion no valida");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Ingrese un numero");
            }
        }
    }

    private static void agregarUsuario() {
        System.out.println("\n--- AGREGAR USUARIO ---");
        System.out.print("Nombre: ");
        String nombre = scanner.nextLine().trim();
        if (nombre.isEmpty()) {
            System.out.println("Campo obligatorio");
            return;
        }

        System.out.print("Usuario (login): ");
        String user = scanner.nextLine().trim();
        if (user.isEmpty()) {
            System.out.println("Campo obligatorio");
            return;
        }

        System.out.print("Correo: ");
        String correo = scanner.nextLine().trim();
        if (correo.isEmpty()) {
            System.out.println("Campo obligatorio");
            return;
        }

        System.out.print("Contrasena: ");
        String contrasena = scanner.nextLine().trim();
        if (contrasena.isEmpty()) {
            System.out.println("Campo obligatorio");
            return;
        }

        System.out.print("Rol (1=Administrador, 2=Vendedor): ");
        int idRol;
        try {
            idRol = Integer.parseInt(scanner.nextLine().trim());
            if (idRol != 1 && idRol != 2) {
                System.out.println("Rol invalido");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Rol invalido");
            return;
        }

        try {
            UsuarioService service = new UsuarioService(conn);
            List<Usuario> existentes = service.listarTodos();
            for (Usuario u : existentes) {
                if (u.getUser().equalsIgnoreCase(user)) {
                    System.out.println("Error: Ya existe un usuario con ese login: " + user);
                    return;
                }
                if (u.getCorreo().equalsIgnoreCase(correo)) {
                    System.out.println("Error: Ya existe un usuario con ese correo: " + correo);
                    return;
                }
            }

            System.out.println("\nResumen:");
            System.out.println("  Nombre:  " + nombre);
            System.out.println("  Usuario: " + user);
            System.out.println("  Correo:  " + correo);
            System.out.println("  Rol:     " + (idRol == 1 ? "Administrador" : "Vendedor"));

            if (!confirmar("Confirmar agregar usuario")) {
                System.out.println("Operacion cancelada");
                return;
            }

            Usuario nuevo = new Usuario();
            nuevo.setNombre(nombre);
            nuevo.setUser(user);
            nuevo.setCorreo(correo);
            nuevo.setContrasena(contrasena);
            nuevo.setIdRol(idRol);
            nuevo.setActivo(true);

            System.out.println(service.crearUsuario(nuevo)
                    ? "Usuario creado exitosamente"
                    : "Error al crear usuario");

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void buscarUsuario() {
        System.out.println("\n--- BUSCAR USUARIO ---");
        System.out.println("Busca por nombre o nombre de usuario (login)");
        System.out.print("Criterio: ");
        String criterio = scanner.nextLine().trim().toLowerCase();
        if (criterio.isEmpty()) {
            System.out.println("Ingrese un criterio");
            return;
        }

        try {
            UsuarioService service = new UsuarioService(conn);
            List<Usuario> todos = service.listarTodos();
            List<Usuario> resultados = new ArrayList<>();
            for (Usuario u : todos) {
                if (u.getNombre().toLowerCase().contains(criterio)
                        || u.getUser().toLowerCase().contains(criterio)) {
                    resultados.add(u);
                }
            }
            if (resultados.isEmpty()) {
                System.out.println("No se encontraron usuarios con: " + criterio);
                return;
            }
            System.out.println(resultados.size() + " resultado(s):");
            imprimirTablaUsuarios(resultados);
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void imprimirTablaUsuarios(List<Usuario> usuarios) {
        System.out.println("\n" + String.format("%-6s | %-20s | %-15s | %-25s | %-15s | %-6s",
                "ID", "Nombre", "Usuario", "Correo", "Rol", "Activo"));
        System.out.println("-".repeat(95));
        for (Usuario u : usuarios) {
            System.out.println(String.format("%-6s | %-20s | %-15s | %-25s | %-15s | %-6s",
                    u.getIdUsuario(),
                    truncar(u.getNombre(), 20),
                    truncar(u.getUser(), 15),
                    truncar(u.getCorreo(), 25),
                    truncar(u.getNombreRol(), 15),
                    u.isActivo() ? "Si" : "No"));
        }
        System.out.println("-".repeat(95));
        System.out.println("Total: " + usuarios.size());
    }

    private static void editarUsuario() {
        System.out.println("\n--- EDITAR USUARIO ---");
        System.out.print("Usuario (login) a editar: ");
        String userBuscar = scanner.nextLine().trim();
        if (userBuscar.isEmpty()) {
            System.out.println("Ingrese un usuario");
            return;
        }

        try {
            UsuarioService service = new UsuarioService(conn);
            Usuario u = service.buscarPorUser(userBuscar);
            if (u == null) {
                System.out.println("Usuario no encontrado: " + userBuscar);
                return;
            }

            // Mostrar datos actuales para validar
            System.out.println("\nUsuario encontrado:");
            System.out.println("  Nombre:  " + u.getNombre());
            System.out.println("  Usuario: " + u.getUser());
            System.out.println("  Correo:  " + u.getCorreo());
            System.out.println("  Rol:     " + u.getNombreRol());
            System.out.println("  Activo:  " + (u.isActivo() ? "Si" : "No (cuenta desactivada)"));

            if (!confirmar("Es este el usuario que desea editar")) {
                System.out.println("Operacion cancelada");
                return;
            }

            int id = u.getIdUsuario();

            System.out.print("Nuevo nombre (Enter=mantener: " + u.getNombre() + "): ");
            String nombre = scanner.nextLine().trim();
            if (!nombre.isEmpty()) {
                u.setNombre(nombre);
            }

            System.out.print("Nuevo correo (Enter=mantener: " + u.getCorreo() + "): ");
            String correo = scanner.nextLine().trim();
            if (!correo.isEmpty()) {
                List<Usuario> todos = service.listarTodos();
                for (Usuario otro : todos) {
                    if (otro.getIdUsuario() != id && otro.getCorreo().equalsIgnoreCase(correo)) {
                        System.out.println("Error: Ya existe un usuario con ese correo");
                        return;
                    }
                }
                u.setCorreo(correo);
            }

            System.out.print("Nueva contrasena (Enter=mantener): ");
            String contrasena = scanner.nextLine().trim();
            if (!contrasena.isEmpty()) {
                u.setContrasena(contrasena);
            }

            System.out.print("Activo s/n (Enter=mantener: " + (u.isActivo() ? "s" : "n") + "): ");
            String activo = scanner.nextLine().trim();
            if (!activo.isEmpty()) {
                u.setActivo(activo.equalsIgnoreCase("s"));
            }

            System.out.print("Rol 1=Admin 2=Vendedor (Enter=mantener): ");
            String rol = scanner.nextLine().trim();
            if (!rol.isEmpty()) {
                try {
                    int nuevoRol = Integer.parseInt(rol);
                    if (nuevoRol != 1 && nuevoRol != 2) {
                        System.out.println("Rol invalido");
                        return;
                    }
                    u.setIdRol(nuevoRol);
                } catch (NumberFormatException e) {
                    System.out.println("Rol invalido");
                    return;
                }
            }

            if (!confirmar("Confirmar edicion")) {
                System.out.println("Operacion cancelada");
                return;
            }

            System.out.println(service.actualizarUsuario(u)
                    ? "Usuario actualizado exitosamente"
                    : "Error al actualizar");

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void eliminarUsuario() {
        System.out.println("\n--- ELIMINAR USUARIO ---");
        System.out.print("Usuario (login) a eliminar: ");
        String userBuscar = scanner.nextLine().trim();
        if (userBuscar.isEmpty()) {
            System.out.println("Ingrese un usuario");
            return;
        }

        try {
            UsuarioService service = new UsuarioService(conn);
            Usuario u = service.buscarPorUser(userBuscar);
            if (u == null) {
                System.out.println("Usuario no encontrado: " + userBuscar);
                return;
            }

            // Mostrar datos para validar
            System.out.println("\nUsuario encontrado:");
            System.out.println("  Nombre:  " + u.getNombre());
            System.out.println("  Usuario: " + u.getUser());
            System.out.println("  Correo:  " + u.getCorreo());
            System.out.println("  Rol:     " + u.getNombreRol());
            System.out.println("  Activo:  " + (u.isActivo() ? "Si" : "No (cuenta desactivada)"));

            if (!confirmar("Confirmar eliminacion de este usuario")) {
                System.out.println("Operacion cancelada");
                return;
            }

            System.out.println(service.eliminarUsuario(u.getIdUsuario())
                    ? "Usuario eliminado exitosamente"
                    : "No se pudo eliminar el usuario");

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void consultarUsuarios() {
        System.out.println("\n--- TODOS LOS USUARIOS ---");
        try {
            UsuarioService service = new UsuarioService(conn);
            List<Usuario> usuarios = service.listarTodos();
            if (usuarios.isEmpty()) {
                System.out.println("No hay usuarios registrados");
                return;
            }
            imprimirTablaUsuarios(usuarios);
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ==================== PRODUCTOS ====================
    private static void menuProductos() {
        boolean regresar = false;
        while (!regresar) {
            System.out.println("\n----------------------------------------");
            System.out.println("          MENU PRODUCTOS");
            System.out.println("----------------------------------------");
            System.out.println("1. Agregar producto");
            System.out.println("2. Agregar lote al producto");
            System.out.println("3. Editar producto");
            System.out.println("4. Eliminar producto");
            System.out.println("5. Consultar todos los productos");
            System.out.println("6. Buscar producto por nombre");
            System.out.println("7. Regresar");
            System.out.print("Opcion: ");
            try {
                int opcion = Integer.parseInt(scanner.nextLine().trim());
                switch (opcion) {
                    case 1:
                        agregarProducto();
                        break;
                    case 2:
                        agregarLote();
                        break;
                    case 3:
                        editarProducto();
                        break;
                    case 4:
                        eliminarProducto();
                        break;
                    case 5:
                        consultarTodosProductos();
                        break;
                    case 6:
                        buscarProductoPorNombre();
                        break;
                    case 7:
                        regresar = true;
                        break;
                    default:
                        System.out.println("Opcion no valida");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Ingrese un numero");
            }
        }
    }

    private static void agregarProducto() {
        System.out.println("\n--- AGREGAR PRODUCTO ---");
        System.out.print("Nombre comercial: ");
        String nombreComercial = scanner.nextLine().trim();
        if (nombreComercial.isEmpty()) {
            System.out.println("Campo obligatorio");
            return;
        }

        System.out.print("Sustancia activa: ");
        String sustanciaActiva = scanner.nextLine().trim();
        if (sustanciaActiva.isEmpty()) {
            System.out.println("Campo obligatorio");
            return;
        }

        System.out.print("Concentracion (ej: 500mg): ");
        String concentracion = scanner.nextLine().trim();
        if (concentracion.isEmpty()) {
            System.out.println("Campo obligatorio");
            return;
        }

        System.out.print("Contenido total (ej: 30 tabletas): ");
        String contenidoTotal = scanner.nextLine().trim();
        if (contenidoTotal.isEmpty()) {
            System.out.println("Campo obligatorio");
            return;
        }

        System.out.print("Descripcion: ");
        String descripcion = scanner.nextLine().trim();

        System.out.print("Marca / Laboratorio: ");
        String marcaLaboratorio = scanner.nextLine().trim();
        if (marcaLaboratorio.isEmpty()) {
            System.out.println("Campo obligatorio");
            return;
        }

        System.out.print("Forma farmaceutica (Tableta, Jarabe, Gotas, Crema): ");
        String formaFarmaceutica = scanner.nextLine().trim();
        if (formaFarmaceutica.isEmpty()) {
            System.out.println("Campo obligatorio");
            return;
        }

        System.out.print("Via de administracion (Oral, Topica, Intravenosa): ");
        String viaAdministracion = scanner.nextLine().trim();
        if (viaAdministracion.isEmpty()) {
            System.out.println("Campo obligatorio");
            return;
        }

        System.out.print("Presentacion (Caja, Frasco, Tubo): ");
        String presentacion = scanner.nextLine().trim();
        if (presentacion.isEmpty()) {
            System.out.println("Campo obligatorio");
            return;
        }

        System.out.print("Es patente? (s/n): ");
        boolean esPatente = scanner.nextLine().trim().equalsIgnoreCase("s");

        System.out.print("Requiere receta medica? (s/n): ");
        boolean requiereReceta = scanner.nextLine().trim().equalsIgnoreCase("s");

        System.out.print("Requiere refrigeracion? (s/n): ");
        boolean requiereRefrigeracion = scanner.nextLine().trim().equalsIgnoreCase("s");

        System.out.print("Ubicacion en anaquel (ej: A-12): ");
        String ubicacion = scanner.nextLine().trim();

        try {
            ProductoService service = new ProductoService(conn);
            List<Producto> existentes = service.buscarPorNombre(nombreComercial);
            for (Producto p : existentes) {
                if (p.getNombreComercial().equalsIgnoreCase(nombreComercial)) {
                    System.out.println("Error: Ya existe un producto con ese nombre comercial");
                    return;
                }
            }

            System.out.println("\nResumen:");
            System.out.println("  Nombre comercial: " + nombreComercial);
            System.out.println("  Sustancia activa: " + sustanciaActiva);
            System.out.println("  Laboratorio:      " + marcaLaboratorio);
            System.out.println("  Receta:           " + (requiereReceta ? "Si" : "No"));

            if (!confirmar("Confirmar agregar producto")) {
                System.out.println("Operacion cancelada");
                return;
            }

            Producto nuevo = new Producto();
            nuevo.setNombreComercial(nombreComercial);
            nuevo.setSustanciaActiva(sustanciaActiva);
            nuevo.setConcentracion(concentracion);
            nuevo.setContenidoTotal(contenidoTotal);
            nuevo.setDescripcion(descripcion);
            nuevo.setMarcaLaboratorio(marcaLaboratorio);
            nuevo.setFormaFarmaceutica(formaFarmaceutica);
            nuevo.setViaAdministracion(viaAdministracion);
            nuevo.setPresentacion(presentacion);
            nuevo.setEsPatente(esPatente);
            nuevo.setRequiereReceta(requiereReceta);
            nuevo.setRequiereRefrigeracion(requiereRefrigeracion);
            nuevo.setUbicacionAnaquel(ubicacion);

            if (service.crearProducto(nuevo)) {
                System.out.println("Producto creado exitosamente (ID: " + nuevo.getIdProducto() + ")");
                if (confirmar("Desea agregar un lote ahora")) {
                    agregarLoteAProducto(nuevo.getIdProducto(), nuevo.getNombreComercial());
                }
            } else {
                System.out.println("Error al crear producto");
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void agregarLote() {
        System.out.println("\n--- AGREGAR LOTE AL PRODUCTO ---");
        System.out.print("Nombre comercial del producto: ");
        String criterio = scanner.nextLine().trim();
        if (criterio.isEmpty()) {
            System.out.println("Ingrese un nombre");
            return;
        }

        try {
            ProductoService productoService = new ProductoService(conn);
            List<Producto> encontrados = productoService.buscarPorNombre(criterio);

            if (encontrados.isEmpty()) {
                System.out.println("No se encontraron productos con: " + criterio);
                return;
            }

            // Si hay varios, mostrar tabla para que elija
            if (encontrados.size() > 1) {
                System.out.println("\n" + encontrados.size() + " resultado(s):");
                System.out.println(String.format("%-6s | %-25s | %-15s", "ID", "Nombre Comercial", "Laboratorio"));
                System.out.println("-".repeat(52));
                for (Producto p : encontrados) {
                    System.out.println(String.format("%-6s | %-25s | %-15s",
                            p.getIdProducto(),
                            truncar(p.getNombreComercial(), 25),
                            truncar(p.getMarcaLaboratorio(), 15)));
                }
                System.out.println("-".repeat(52));
                System.out.print("ID del producto al que desea agregar el lote: ");
                try {
                    int idElegido = Integer.parseInt(scanner.nextLine().trim());
                    Producto elegido = productoService.buscarPorId(idElegido);
                    if (elegido == null) {
                        System.out.println("Producto no encontrado");
                        return;
                    }
                    agregarLoteAProducto(elegido.getIdProducto(), elegido.getNombreComercial());
                } catch (NumberFormatException e) {
                    System.out.println("ID invalido");
                }
            } else {
                // Solo uno — mostrar para validar
                Producto p = encontrados.get(0);
                System.out.println("\nProducto encontrado:");
                System.out.println("  Nombre comercial: " + p.getNombreComercial());
                System.out.println("  Sustancia activa: " + p.getSustanciaActiva());
                System.out.println("  Laboratorio:      " + p.getMarcaLaboratorio());
                System.out.println("  Presentacion:     " + p.getPresentacion());

                if (!confirmar("Agregar lote a este producto")) {
                    System.out.println("Operacion cancelada");
                    return;
                }
                agregarLoteAProducto(p.getIdProducto(), p.getNombreComercial());
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void agregarLoteAProducto(int idProducto, String nombreProducto) {
        System.out.println("\nAgregando lote para: " + nombreProducto);

        System.out.print("Numero de lote: ");
        String lote = scanner.nextLine().trim();
        if (lote.isEmpty()) {
            System.out.println("Campo obligatorio");
            return;
        }

        System.out.print("Fecha de caducidad (YYYY-MM-DD): ");
        String fechaStr = scanner.nextLine().trim();
        if (fechaStr.isEmpty()) {
            System.out.println("Campo obligatorio");
            return;
        }

        try {
            Date fechaCaducidad = Date.valueOf(fechaStr);

            // Validar que la fecha no sea anterior al año en curso
            int anioActual = LocalDate.now().getYear();
            if (fechaCaducidad.toLocalDate().getYear() < anioActual) {
                System.out.println("Error: La fecha de caducidad no puede ser de un año anterior a " + anioActual);
                return;
            }

            System.out.print("Stock inicial: ");
            int stockActual = Integer.parseInt(scanner.nextLine().trim());
            if (stockActual < 0) {
                System.out.println("El stock no puede ser negativo");
                return;
            }

            System.out.print("Precio de compra: $");
            BigDecimal precioCompra = new BigDecimal(scanner.nextLine().trim());

            System.out.print("Precio de venta: $");
            BigDecimal precioVenta = new BigDecimal(scanner.nextLine().trim());
            if (precioVenta.compareTo(BigDecimal.ZERO) <= 0) {
                System.out.println("El precio de venta debe ser mayor a 0");
                return;
            }

            InventarioService invService = new InventarioService(conn);
            List<Inventario> lotesExistentes = invService.buscarPorIdProducto(idProducto);
            for (Inventario inv : lotesExistentes) {
                if (inv.getLote().equalsIgnoreCase(lote)) {
                    System.out.println("Error: Ya existe el lote '" + lote + "' para este producto");
                    return;
                }
            }

            System.out.println("\nResumen del lote:");
            System.out.println("  Producto:      " + nombreProducto);
            System.out.println("  Lote:          " + lote);
            System.out.println("  Caducidad:     " + fechaCaducidad);
            System.out.println("  Stock:         " + stockActual);
            System.out.println("  Precio compra: $" + precioCompra);
            System.out.println("  Precio venta:  $" + precioVenta);

            if (!confirmar("Confirmar agregar lote")) {
                System.out.println("Operacion cancelada");
                return;
            }

            Inventario nuevo = new Inventario();
            nuevo.setIdProducto(idProducto);
            nuevo.setLote(lote);
            nuevo.setFechaCaducidad(fechaCaducidad);
            nuevo.setStockActual(stockActual);
            nuevo.setPrecioCompra(precioCompra);
            nuevo.setPrecioVenta(precioVenta);

            System.out.println(invService.agregarLote(nuevo)
                    ? "Lote agregado exitosamente"
                    : "Error al agregar lote");

        } catch (NumberFormatException e) {
            System.out.println("Error: Formato de numero invalido");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: Formato de fecha invalido. Use YYYY-MM-DD");
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void editarProducto() {
        System.out.println("\n--- EDITAR PRODUCTO ---");
        System.out.print("Nombre comercial del producto: ");
        String criterio = scanner.nextLine().trim();
        if (criterio.isEmpty()) {
            System.out.println("Ingrese un nombre");
            return;
        }

        try {
            ProductoService service = new ProductoService(conn);
            List<Producto> encontrados = service.buscarPorNombre(criterio);

            if (encontrados.isEmpty()) {
                System.out.println("No se encontraron productos con: " + criterio);
                return;
            }

            Producto p;
            if (encontrados.size() > 1) {
                System.out.println("\n" + encontrados.size() + " resultado(s):");
                System.out.println(String.format("%-6s | %-25s | %-20s | %-15s",
                        "ID", "Nombre Comercial", "Sustancia Activa", "Laboratorio"));
                System.out.println("-".repeat(73));
                for (Producto prod : encontrados) {
                    System.out.println(String.format("%-6s | %-25s | %-20s | %-15s",
                            prod.getIdProducto(),
                            truncar(prod.getNombreComercial(), 25),
                            truncar(prod.getSustanciaActiva(), 20),
                            truncar(prod.getMarcaLaboratorio(), 15)));
                }
                System.out.println("-".repeat(73));
                System.out.print("ID del producto a editar: ");
                try {
                    int idElegido = Integer.parseInt(scanner.nextLine().trim());
                    p = service.buscarPorId(idElegido);
                    if (p == null) {
                        System.out.println("Producto no encontrado");
                        return;
                    }
                } catch (NumberFormatException e) {
                    System.out.println("ID invalido");
                    return;
                }
            } else {
                p = encontrados.get(0);
            }

            // Mostrar datos actuales para validar
            System.out.println("\nProducto encontrado:");
            System.out.println("  Nombre comercial: " + p.getNombreComercial());
            System.out.println("  Sustancia activa: " + p.getSustanciaActiva());
            System.out.println("  Laboratorio:      " + p.getMarcaLaboratorio());
            System.out.println("  Forma:            " + p.getFormaFarmaceutica());
            System.out.println("  Presentacion:     " + p.getPresentacion());
            System.out.println("  Receta:           " + (p.isRequiereReceta() ? "Si" : "No"));

            if (!confirmar("Es este el producto que desea editar")) {
                System.out.println("Operacion cancelada");
                return;
            }

            int id = p.getIdProducto();
            System.out.println("\n--- EDITANDO: " + p.getNombreComercial() + " ---");

            System.out.print("Nombre comercial (Enter=mantener: " + p.getNombreComercial() + "): ");
            String nombre = scanner.nextLine().trim();
            if (!nombre.isEmpty()) {
                List<Producto> existentes = service.buscarPorNombre(nombre);
                for (Producto otro : existentes) {
                    if (otro.getIdProducto() != id && otro.getNombreComercial().equalsIgnoreCase(nombre)) {
                        System.out.println("Error: Ya existe un producto con ese nombre");
                        return;
                    }
                }
                p.setNombreComercial(nombre);
            }

            System.out.print("Sustancia activa (Enter=mantener: " + p.getSustanciaActiva() + "): ");
            String s = scanner.nextLine().trim();
            if (!s.isEmpty()) {
                p.setSustanciaActiva(s);
            }

            System.out.print("Concentracion (Enter=mantener: " + p.getConcentracion() + "): ");
            s = scanner.nextLine().trim();
            if (!s.isEmpty()) {
                p.setConcentracion(s);
            }

            System.out.print("Contenido total (Enter=mantener: " + p.getContenidoTotal() + "): ");
            s = scanner.nextLine().trim();
            if (!s.isEmpty()) {
                p.setContenidoTotal(s);
            }

            System.out.print("Descripcion (Enter=mantener): ");
            s = scanner.nextLine().trim();
            if (!s.isEmpty()) {
                p.setDescripcion(s);
            }

            System.out.print("Laboratorio (Enter=mantener: " + p.getMarcaLaboratorio() + "): ");
            s = scanner.nextLine().trim();
            if (!s.isEmpty()) {
                p.setMarcaLaboratorio(s);
            }

            System.out.print("Forma farmaceutica (Enter=mantener: " + p.getFormaFarmaceutica() + "): ");
            s = scanner.nextLine().trim();
            if (!s.isEmpty()) {
                p.setFormaFarmaceutica(s);
            }

            System.out.print("Via administracion (Enter=mantener: " + p.getViaAdministracion() + "): ");
            s = scanner.nextLine().trim();
            if (!s.isEmpty()) {
                p.setViaAdministracion(s);
            }

            System.out.print("Presentacion (Enter=mantener: " + p.getPresentacion() + "): ");
            s = scanner.nextLine().trim();
            if (!s.isEmpty()) {
                p.setPresentacion(s);
            }

            System.out.print("Es patente s/n (Enter=mantener: " + (p.isEsPatente() ? "s" : "n") + "): ");
            s = scanner.nextLine().trim();
            if (!s.isEmpty()) {
                p.setEsPatente(s.equalsIgnoreCase("s"));
            }

            System.out.print("Requiere receta s/n (Enter=mantener: " + (p.isRequiereReceta() ? "s" : "n") + "): ");
            s = scanner.nextLine().trim();
            if (!s.isEmpty()) {
                p.setRequiereReceta(s.equalsIgnoreCase("s"));
            }

            System.out.print("Requiere refrigeracion s/n (Enter=mantener: " + (p.isRequiereRefrigeracion() ? "s" : "n") + "): ");
            s = scanner.nextLine().trim();
            if (!s.isEmpty()) {
                p.setRequiereRefrigeracion(s.equalsIgnoreCase("s"));
            }

            System.out.print("Ubicacion anaquel (Enter=mantener: " + (p.getUbicacionAnaquel() != null ? p.getUbicacionAnaquel() : "N/A") + "): ");
            s = scanner.nextLine().trim();
            if (!s.isEmpty()) {
                p.setUbicacionAnaquel(s);
            }

            if (!confirmar("Confirmar edicion")) {
                System.out.println("Operacion cancelada");
                return;
            }

            System.out.println(service.actualizarProducto(p)
                    ? "Producto actualizado exitosamente"
                    : "Error al actualizar producto");

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void eliminarProducto() {
        System.out.println("\n--- ELIMINAR PRODUCTO ---");
        System.out.print("Nombre comercial del producto: ");
        String criterio = scanner.nextLine().trim();
        if (criterio.isEmpty()) {
            System.out.println("Ingrese un nombre");
            return;
        }

        try {
            ProductoService service = new ProductoService(conn);
            List<Producto> encontrados = service.buscarPorNombre(criterio);

            if (encontrados.isEmpty()) {
                System.out.println("No se encontraron productos con: " + criterio);
                return;
            }

            Producto p;
            if (encontrados.size() > 1) {
                System.out.println("\n" + encontrados.size() + " resultado(s):");
                System.out.println(String.format("%-6s | %-25s | %-20s | %-15s",
                        "ID", "Nombre Comercial", "Sustancia Activa", "Laboratorio"));
                System.out.println("-".repeat(73));
                for (Producto prod : encontrados) {
                    System.out.println(String.format("%-6s | %-25s | %-20s | %-15s",
                            prod.getIdProducto(),
                            truncar(prod.getNombreComercial(), 25),
                            truncar(prod.getSustanciaActiva(), 20),
                            truncar(prod.getMarcaLaboratorio(), 15)));
                }
                System.out.println("-".repeat(73));
                System.out.print("ID del producto a eliminar: ");
                try {
                    int idElegido = Integer.parseInt(scanner.nextLine().trim());
                    p = service.buscarPorId(idElegido);
                    if (p == null) {
                        System.out.println("Producto no encontrado");
                        return;
                    }
                } catch (NumberFormatException e) {
                    System.out.println("ID invalido");
                    return;
                }
            } else {
                p = encontrados.get(0);
            }

            // Mostrar datos para validar
            System.out.println("\nProducto encontrado:");
            System.out.println("  Nombre comercial: " + p.getNombreComercial());
            System.out.println("  Sustancia activa: " + p.getSustanciaActiva());
            System.out.println("  Laboratorio:      " + p.getMarcaLaboratorio());
            System.out.println("  Presentacion:     " + p.getPresentacion());

            if (!confirmar("Confirmar eliminacion de este producto")) {
                System.out.println("Operacion cancelada");
                return;
            }

            System.out.println(service.eliminarProducto(p.getIdProducto())
                    ? "Producto eliminado exitosamente"
                    : "No se pudo eliminar (puede tener lotes o ventas asociadas)");

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void consultarTodosProductos() {
        System.out.println("\n--- TODOS LOS PRODUCTOS ---");
        try {
            ProductoService productoService = new ProductoService(conn);
            InventarioService inventarioService = new InventarioService(conn);
            List<Producto> productos = productoService.listarTodos();
            if (productos.isEmpty()) {
                System.out.println("No hay productos registrados");
                return;
            }

            LocalDate hoy = LocalDate.now();

            System.out.println("\n" + String.format("%-6s | %-25s | %-20s | %-15s | %-12s | %-8s | %-13s | %-7s",
                    "ID", "Nombre Comercial", "Sustancia Activa", "Laboratorio",
                    "Lote", "Stock", "Caducidad", "Receta"));
            System.out.println("-".repeat(115));

            for (Producto p : productos) {
                List<Inventario> lotes = inventarioService.buscarPorIdProducto(p.getIdProducto());

                if (lotes.isEmpty()) {
                    System.out.println(String.format("%-6s | %-25s | %-20s | %-15s | %-12s | %-8s | %-13s | %-7s",
                            p.getIdProducto(),
                            truncar(p.getNombreComercial(), 25),
                            truncar(p.getSustanciaActiva(), 20),
                            truncar(p.getMarcaLaboratorio(), 15),
                            "(sin lotes)",
                            0,
                            "...",
                            p.isRequiereReceta() ? "Si" : "No"));
                } else {
                    boolean primero = true;
                    for (Inventario inv : lotes) {
                        boolean expirado = inv.getFechaCaducidad() != null
                                && inv.getFechaCaducidad().toLocalDate().isBefore(hoy);
                        String fechaStr = inv.getFechaCaducidad() != null
                                ? inv.getFechaCaducidad().toString() + (expirado ? "[X]" : "") : "...";

                        System.out.println(String.format("%-6s | %-25s | %-20s | %-15s | %-12s | %-8s | %-13s | %-7s",
                                primero ? p.getIdProducto() : "",
                                primero ? truncar(p.getNombreComercial(), 25) : "",
                                primero ? truncar(p.getSustanciaActiva(), 20) : "",
                                primero ? truncar(p.getMarcaLaboratorio(), 15) : "",
                                truncar(inv.getLote(), 12),
                                inv.getStockActual(),
                                fechaStr,
                                primero ? (p.isRequiereReceta() ? "Si" : "No") : ""));
                        primero = false;
                    }
                }
            }
            System.out.println("-".repeat(115));
            System.out.println("Total productos: " + productos.size());
            System.out.println("Nota: [X] = lote caducado");

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void buscarProductoPorNombre() {
        System.out.println("\n--- BUSCAR PRODUCTO ---");
        System.out.println("Busca por nombre comercial o sustancia activa");
        System.out.print("Criterio: ");
        String criterio = scanner.nextLine().trim();
        if (criterio.isEmpty()) {
            System.out.println("Ingrese un criterio");
            return;
        }

        try {
            ProductoService service = new ProductoService(conn);
            InventarioService inventarioService = new InventarioService(conn);
            List<Producto> productos = service.buscarPorNombre(criterio);

            if (productos.isEmpty()) {
                System.out.println("No se encontraron productos con: " + criterio);
                return;
            }

            LocalDate hoy = LocalDate.now();
            System.out.println("\n" + productos.size() + " resultado(s):\n");

            System.out.println(String.format("%-6s | %-25s | %-20s | %-15s | %-8s | %-6s",
                    "ID", "Nombre Comercial", "Sustancia Activa", "Laboratorio", "Stock", "Receta"));
            System.out.println("-".repeat(88));

            for (Producto p : productos) {
                List<Inventario> lotes = inventarioService.buscarPorIdProducto(p.getIdProducto());
                int stockTotal = lotes.stream().mapToInt(Inventario::getStockActual).sum();
                System.out.println(String.format("%-6s | %-25s | %-20s | %-15s | %-8s | %-6s",
                        p.getIdProducto(),
                        truncar(p.getNombreComercial(), 25),
                        truncar(p.getSustanciaActiva(), 20),
                        truncar(p.getMarcaLaboratorio(), 15),
                        stockTotal,
                        p.isRequiereReceta() ? "Si" : "No"));
            }
            System.out.println("-".repeat(88));

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void bajoStock() {
        System.out.println("\n--- BAJO STOCK (< 10 unidades) ---");
        try {
            InventarioService service = new InventarioService(conn);
            List<Inventario> inventarios = service.buscarBajoStock(10);
            if (inventarios.isEmpty()) {
                System.out.println("No hay productos con bajo stock");
                return;
            }

            System.out.println("\n" + String.format("%-6s | %-25s | %-12s | %-7s | %-12s",
                    "ID", "Producto", "Lote", "Stock", "Caducidad"));
            System.out.println("-".repeat(70));
            for (Inventario i : inventarios) {
                System.out.println(String.format("%-6s | %-25s | %-12s | %-7s | %-12s",
                        i.getIdInventario(),
                        truncar(i.getNombreProducto(), 25),
                        truncar(i.getLote(), 12),
                        i.getStockActual(),
                        i.getFechaCaducidad() != null ? i.getFechaCaducidad().toString() : "..."));
            }
            System.out.println("-".repeat(70));
            System.out.println("Total: " + inventarios.size());
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void productosPorCaducar() {
        System.out.println("\n--- PRODUCTOS POR CADUCAR (< 90 dias) ---");
        try {
            InventarioService service = new InventarioService(conn);
            List<Inventario> inventarios = service.buscarPorCaducar(90);
            if (inventarios.isEmpty()) {
                System.out.println("No hay productos por caducar en los proximos 90 dias");
                return;
            }

            System.out.println("\n" + String.format("%-6s | %-25s | %-12s | %-7s | %-12s | %-10s | %-8s",
                    "ID", "Producto", "Lote", "Stock", "Caducidad", "Dias rest.", "Alerta"));
            System.out.println("-".repeat(90));
            java.util.Date hoyDate = new java.util.Date();
            for (Inventario i : inventarios) {
                long diff = i.getFechaCaducidad().getTime() - hoyDate.getTime();
                long dias = diff / (1000 * 60 * 60 * 24);
                String alerta = dias <= 30 ? "URGENTE" : dias <= 60 ? "PRONTO" : "";
                System.out.println(String.format("%-6s | %-25s | %-12s | %-7s | %-12s | %-10s | %-8s",
                        i.getIdInventario(),
                        truncar(i.getNombreProducto(), 25),
                        truncar(i.getLote(), 12),
                        i.getStockActual(),
                        i.getFechaCaducidad().toString(),
                        dias,
                        alerta));
            }
            System.out.println("-".repeat(90));
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ==================== VENTAS ====================
    private static void menuVentas() {
        boolean regresar = false;
        while (!regresar) {
            System.out.println("\n----------------------------------------");
            System.out.println("      MENU VENTAS (ADMINISTRADOR)");
            System.out.println("----------------------------------------");
            System.out.println("1. Ver todas las ventas");
            System.out.println("2. Ver ventas del mes");
            System.out.println("3. Productos mas vendidos");
            System.out.println("4. Buscar venta por vendedor");
            System.out.println("5. Regresar");
            System.out.print("Opcion: ");
            try {
                int opcion = Integer.parseInt(scanner.nextLine().trim());
                switch (opcion) {
                    case 1:
                        verTodasVentas();
                        break;
                    case 2:
                        verVentasDelMes();
                        break;
                    case 3:
                        productosMasVendidos();
                        break;
                    case 4:
                        buscarVentaPorVendedor();
                        break;
                    case 5:
                        regresar = true;
                        break;
                    default:
                        System.out.println("Opcion no valida");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Ingrese un numero");
            }
        }
    }

    private static void imprimirTablaVentas(List<Venta> ventas) {
        System.out.println("\n" + String.format("%-6s | %-21s | %-15s | %-10s | %-10s | %-8s | %-10s | %-13s | %-12s",
                "ID", "Fecha", "Vendedor", "Subtotal", "Descuento", "IVA", "Total", "Metodo", "Estado"));
        System.out.println("-".repeat(115));
        for (Venta v : ventas) {
            System.out.println(String.format("%-6s | %-21s | %-15s | %-10s | %-10s | %-8s | %-10s | %-13s | %-12s",
                    v.getIdVenta(),
                    truncar(v.getFechaHora() != null ? v.getFechaHora().toString() : "...", 21),
                    truncar(v.getNombreVendedor(), 15),
                    "$" + v.getSubtotal(),
                    "$" + v.getDescuento(),
                    "$" + v.getIva(),
                    "$" + v.getTotal(),
                    truncar(v.getMetodoPago(), 13),
                    truncar(v.getEstado(), 12)));
        }
        System.out.println("-".repeat(115));
        System.out.println("Total registros: " + ventas.size());
    }

    private static void verTodasVentas() {
        System.out.println("\n--- TODAS LAS VENTAS ---");
        try {
            VentaService service = new VentaService(conn);
            List<Venta> ventas = service.listarTodasVentas();
            if (ventas.isEmpty()) {
                System.out.println("No hay ventas registradas");
                return;
            }
            imprimirTablaVentas(ventas);
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void verVentasDelMes() {
        System.out.println("\n--- VENTAS DEL MES ---");
        try {
            VentaService service = new VentaService(conn);
            List<Venta> ventas = service.listarVentasDelMes();
            if (ventas.isEmpty()) {
                System.out.println("No hay ventas este mes");
                return;
            }
            imprimirTablaVentas(ventas);

            BigDecimal totalMes = BigDecimal.ZERO;
            for (Venta v : ventas) {
                if ("Activa".equals(v.getEstado())) {
                    totalMes = totalMes.add(v.getTotal());
                }
            }
            System.out.println("Total ingresos del mes (ventas activas): $" + totalMes);
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void productosMasVendidos() {
        System.out.println("\n--- PRODUCTOS MAS VENDIDOS ---");
        try {
            VentaService service = new VentaService(conn);
            List<Object[]> resultados = service.productosMasVendidos();
            if (resultados.isEmpty()) {
                System.out.println("No hay datos de ventas");
                return;
            }

            System.out.println("\n" + String.format("%-4s | %-30s | %-14s | %-14s",
                    "#", "Producto", "Uds. vendidas", "Ingreso total"));
            System.out.println("-".repeat(68));
            int pos = 1;
            for (Object[] fila : resultados) {
                System.out.println(String.format("%-4s | %-30s | %-14s | %-14s",
                        pos++,
                        truncar((String) fila[0], 30),
                        fila[1],
                        "$" + fila[2]));
            }
            System.out.println("-".repeat(68));
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void buscarVentaPorVendedor() {
        System.out.println("\n--- BUSCAR VENTA POR VENDEDOR ---");
        System.out.print("Usuario del vendedor (login): ");
        String userVendedor = scanner.nextLine().trim();
        if (userVendedor.isEmpty()) {
            System.out.println("Ingrese un usuario");
            return;
        }

        try {
            VentaService service = new VentaService(conn);
            List<Venta> ventas = service.listarVentasPorUserVendedor(userVendedor);

            if (ventas.isEmpty()) {
                System.out.println("No se encontraron ventas para el usuario: " + userVendedor);
                return;
            }
            System.out.println(ventas.size() + " venta(s) encontrada(s) para: " + userVendedor);
            imprimirTablaVentas(ventas);

            BigDecimal total = BigDecimal.ZERO;
            for (Venta v : ventas) {
                if ("Activa".equals(v.getEstado())) {
                    total = total.add(v.getTotal());
                }
            }
            System.out.println("Total ingresos (ventas activas): $" + total);

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
