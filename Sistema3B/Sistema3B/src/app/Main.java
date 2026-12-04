package app;

import estructuras.ListaEnlazada;
import modelo.DetalleVenta;
import modelo.Producto;
import modelo.Venta;
import servicio.Inventario;
import servicio.PuntoVenta;
import servicio.RepositorioCsv;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.Locale;
import javax.swing.JOptionPane;

/**
 Un sistema de inventario inspirando en las tiendas 3B
 */
public class Main {

    private static final Inventario inventario = new Inventario();
    private static final PuntoVenta caja= new PuntoVenta(inventario);
    private static final RepositorioCsv repositorio =new RepositorioCsv(Paths.get("datos", "inventario.csv"));

    public static void main(String[] Lilith ) {
        Locale.setDefault(Locale.US);
        cargarDatos();
        int opcion;
        do {
            String texto = JOptionPane.showInputDialog(
                    " SISTEMA 3B (3 Bellacas)\n" + "1. Registrar producto\n" + "2. Buscar producto por código de barras\n"
                    + "3. Ver catálogo (orden alfabético)\n"+ "4. Reabastecer producto\n" + "5. Eliminar producto\n"
                    + "6. Alertas de mercancía baja\n" + "7. Realizar venta\n"+ "8. Historial de ventas\n"
                    + "9. Fila de clientes en espera\n" + "10. Reporte de inventario\n" + "0. Guardar y salir\n\n"
                    + "Elija una opción:");

            if (texto == null) {          //el usuario presiona cancel o cerro la ventana
                opcion = 0;
            } else {
                try {
                    opcion = Integer.parseInt(texto.trim());
                } catch (NumberFormatException e) {
                    opcion = -1;
                }
            }

            try {
                switch (opcion) {
                    case 1:  registrarProducto(); break;
                    case 2:  buscarProducto(); break;
                    case 3:  verCatalogo(); break;
                    case 4:  reabastecer(); break;
                    case 5:  eliminarProducto(); break;
                    case 6:  mostrarAlertas(true); break;
                    case 7:  realizarVenta(); break;
                    case 8:  verHistorial(); break;
                    case 9:  menuClientes(); break;
                    case 10: verReporte(); break;
                    case 0:  break;
                    default: JOptionPane.showMessageDialog(null, "Opción no válida");
                }
            } catch (RuntimeException e) {
                // errores que se pueden controlar de código repetido, stock insuficiente y demas
                JOptionPane.showMessageDialog(null, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        } while (opcion != 0);

        guardarDatos();
        JOptionPane.showMessageDialog(null, "Inventario guardado. Hasta pronto.");
    }

    //ESTE VENDRIA SIENDO EL SECTOR DE INVENTARIO
    private static void registrarProducto() {
        String codigo = JOptionPane.showInputDialog("Ingrese el codigo de barras");
        if (codigo == null) return;
        String nombre = JOptionPane.showInputDialog("Ingrese el nombre del producto");
        if (nombre == null) return;
        String categoria = JOptionPane.showInputDialog("Ingrese la categoria");
        if (categoria == null) return;
        Double precio = leerDecimal("Ingrese el precio");
        if (precio == null) return;
        Integer stock = leerEntero("Ingrese las existencias");
        if (stock == null) return;
        Integer minimo = leerEntero("Ingrese el stock minimo");
        if (minimo == null) return;

        inventario.registrar(new Producto(codigo, nombre, categoria, precio, stock, minimo));
        JOptionPane.showMessageDialog(null, "Registrado correctamente");
    }
    private static void buscarProducto() {
        String codigo = JOptionPane.showInputDialog("Ingrese el codigo de barras a buscar");
        if (codigo == null) return;
        Producto p = inventario.buscarPorCodigo(codigo);
        if (p == null) {
            JOptionPane.showMessageDialog(null, "Producto no encontrado");
        } else {
            String aviso = p.tieneStockBajo() ? "\nMERCANCIA AGOTANDOSE" : "";
            JOptionPane.showMessageDialog(null, "Producto encontrado:\n" + "Codigo: "
                    + p.getCodigoBarras() + "\n" + "Nombre: " + p.getNombre() + "\n" + "Categoria: " + p.getCategoria() + "\n" + "Precio: $"
                    + String.format("%.2f", p.getPrecio()) + "\n" + "Existencias: " + p.getStock() + " (minimo " + p.getStockMinimo() + ")" + aviso);
        }
    }

    private static void verCatalogo() {
        Producto[] lista = inventario.listarPorNombre();
        if (lista.length == 0) { JOptionPane.showMessageDialog(null, "El catalogo esta vacio");
            return;
        }
        StringBuilder sb = new StringBuilder("CATALOGO (" + lista.length + " productos)\n\n");
        for (Producto p : lista) {
            sb.append(p.getCodigoBarras()).append(" | ").append(p.getNombre()).append(" | $").append(String.format("%.2f", p.getPrecio())).append(" | stock: ").append(p.getStock()).append('\n');
        }
        JOptionPane.showMessageDialog(null, sb.toString());
    }

    private static void reabastecer() {
        String codigo = JOptionPane.showInputDialog("Ingrese el codigo de barras de su producto");
        if (codigo == null) return;
        Integer cantidad = leerEntero("Ingrese la cantidad que entrara");
        if (cantidad == null) return;
        inventario.reabastecer(codigo, cantidad);
        Producto p = inventario.buscarPorCodigo(codigo);
        JOptionPane.showMessageDialog(null, p.getNombre() + " ahora tiene " + p.getStock() + " existencias");
    }

    private static void eliminarProducto() {
        String codigo = JOptionPane.showInputDialog("Ingrese el codigo de barras que se eliminara");
        if (codigo == null) return;
        Producto p = inventario.buscarPorCodigo(codigo);
        if (p == null) {
            JOptionPane.showMessageDialog(null, "El producto no c encontrado");
            return;
        }
        int r = JOptionPane.showConfirmDialog(null, "Eliminar '" + p.getNombre() + "'?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (r == JOptionPane.YES_OPTION) {
            inventario.eliminar(codigo);
            JOptionPane.showMessageDialog(null, "Producto eliminado");
        }
    }

    /** Si avisarSiNoHay es false, no muestra nada cuando no hay alertas */
    private static void mostrarAlertas(boolean avisarSiNoHay) {
        ListaEnlazada<Producto> bajos = inventario.productosConStockBajo();
        if (bajos.estaVacia()) {
            if (avisarSiNoHay) JOptionPane.showMessageDialog(null, "Sin alertas: todo esta sobre el minimo");
            return;
        }
        StringBuilder sb = new StringBuilder("MERCANCIA BAJA (" + bajos.tamano() + ")\n\n");
        for (Producto p : bajos) {
            sb.append(p.getNombre()).append(": ").append(p.getStock())
              .append(" (minimo ").append(p.getStockMinimo()).append(")\n");
        }
        JOptionPane.showMessageDialog(null, sb.toString(), "Alerta", JOptionPane.WARNING_MESSAGE);
    }

    // LA SECCION DE PUNTO DE VENTA
    private static void realizarVenta() {
        String op;
        do {
            String codigo = JOptionPane.showInputDialog("Ingrese el codigo de barras del producto");
            if (codigo == null) break;
            Integer cantidad = leerEntero("Ingrese la cantidad");
            if (cantidad == null) break;

            try {
                caja.agregarAlCarrito(codigo, cantidad);
                JOptionPane.showMessageDialog(null, "CARRITO\n\n" + resumenCarrito());
            } catch (RuntimeException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }

            op = JOptionPane.showInputDialog("Quiere agregar otro producto S/N\n" + "escriba D para deshacer el ultimo");
            if (op == null) op = "n";
            if (op.trim().equalsIgnoreCase("d")) {
                try {
                    DetalleVenta quitado = caja.quitarUltimoDelCarrito();
                    JOptionPane.showMessageDialog(null, "Se quito: " + quitado.getNombre());
                } catch (RuntimeException e) {
                    JOptionPane.showMessageDialog(null, e.getMessage());
                }
                op = "s";
            }
        } while (op.trim().equalsIgnoreCase("s"));
        if (caja.getCarrito().estaVacia()) {
            JOptionPane.showMessageDialog(null, "Venta sin productos");
            return;
        }

        int r = JOptionPane.showConfirmDialog(null, resumenCarrito() + "\nConfirmar la venta?",
                "Confirmar venta", JOptionPane.YES_NO_OPTION);
        if (r == JOptionPane.YES_OPTION) {
            Venta venta = caja.confirmarVenta();
            JOptionPane.showMessageDialog(null, venta.generarTicket(), "Ticket", JOptionPane.PLAIN_MESSAGE);
            mostrarAlertas(false);
        } else {
            caja.cancelarVenta();
            JOptionPane.showMessageDialog(null, "Venta cancelada");
        }
    }

    private static String resumenCarrito() {
        if (caja.getCarrito().estaVacia()) return "(carrito vacio)\n";
        StringBuilder sb = new StringBuilder();
        for (DetalleVenta d : caja.getCarrito()) {
            sb.append(d.getNombre()).append("  ").append(d.getCantidad()).append(" x $").append(String.format("%.2f", d.getPrecioUnitario())).append(" = $").append(String.format("%.2f", d.getSubtotal())).append('\n');
        }
        sb.append("TOTAL: $").append(String.format("%.2f", caja.totalCarrito())).append('\n');
        return sb.toString();
    }

    private static void verHistorial() {
        if (caja.getHistorial().estaVacia()) {
            JOptionPane.showMessageDialog(null, "N hay ventas");
            return;
        }
        StringBuilder sb = new StringBuilder("HISTORIAL - la mas reciente primero\n\n");
        for (Venta v : caja.getHistorial()) {    // recorre la Pila desde el tope
            sb.append("Folio ").append(v.getFolio()).append(" | ")
              .append(v.getTotalArticulos()).append(" articulos | $")
              .append(String.format("%.2f", v.getTotal())).append('\n');
        }
        sb.append("\nTotal vendido: $").append(String.format("%.2f", caja.totalVendido()));
        JOptionPane.showMessageDialog(null, sb.toString());
    }

    private static void menuClientes() {
        String texto = JOptionPane.showInputDialog("Clientes en espera: " + caja.getClientesEnEspera().tamano() +"\n\n" + "1. Agregar cliente a la fila\n2. Atender siguiente\n3. Ver fila");
        if (texto == null) return;
        if (texto.trim().equals("1")) {
            String nombre = JOptionPane.showInputDialog("Ingrese el nombre del cliente");
            if (nombre== null) return;
            caja.ponerClienteEnEspera(nombre);
            JOptionPane.showMessageDialog(null, "Cliente en espera");
        } else if (texto.trim().equals("2")) {
            JOptionPane.showMessageDialog(null, "Atendiendo a: " +caja.atenderSiguienteCliente());
        } else if (texto.trim().equals("3")) {
            if (caja.getClientesEnEspera().estaVacia()) {
                JOptionPane.showMessageDialog(null, "No hay clientes en espera");
                return;
            }
            StringBuilder sb = new StringBuilder("FILA DE CLIENTES\n\n");
            int turno = 1;
            for (String c : caja.getClientesEnEspera()) sb.append(turno++).append(". ").append(c).append('\n');
            JOptionPane.showMessageDialog(null, sb.toString());
        } else {
            JOptionPane.showMessageDialog(null, "Opción no válida");
        }
    }
    private static void verReporte() {
        JOptionPane.showMessageDialog(null,
                "REPORTE DE INVENTARIO\n\n"
                + "Productos registrados: " + inventario.totalProductos() + "\n"
                + "Valor del inventario: $" + String.format("%.2f", inventario.valorTotal()) + "\n"
                + "Productos con alerta: " + inventario.productosConStockBajo().tamano() + "\n"
                + "Ventas de esta sesión: $" + String.format("%.2f", caja.totalVendido()));
    }

    /*ESTA SECCION VENDRIA SIENDO LA LECTURA SEGURA
     Pide un entero y repite hasta que sea valido y deevuelve null si el usuario cancela */
    private static Integer leerEntero(String mensaje) {
        while (true) {
            String texto = JOptionPane.showInputDialog(mensaje);
            if (texto == null) return null;
            try {
                return Integer.parseInt(texto.trim());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "Escriba un numero entero");
            }
        }
    }

    /*Pide un decimal y repite hasta que sea valido y devuelve null si el usuario cancela*/
    private static Double leerDecimal(String mensaje) {
        while (true) {
            String texto = JOptionPane.showInputDialog(mensaje);
            if (texto == null) return null;
            try {
                return Double.parseDouble(texto.trim());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "Escriba un numero valido-ejemplo: 18.50");
            }
        }
    }

    // SECCION DE PERSISTENCIA
    private static void cargarDatos() {
        try {
            if (repositorio.cargar(inventario) == 0) {
                inventario.registrar(new Producto("7501000111111", "Refresco 600ml", "Bebidas", 18.50, 40, 10));
                inventario.registrar(new Producto("7501000222222", "Galletas Marías", "Abarrotes", 15.00, 8, 10));
                inventario.registrar(new Producto("7501000333333", "Leche entera 1L", "Lácteos", 27.00, 25, 12));
                inventario.registrar(new Producto("7501000444444", "Pan de caja", "Panadería", 42.00, 5, 6));
                inventario.registrar(new Producto("7501000555555", "Jabón de tocador", "Limpieza", 12.00, 30, 8));
                JOptionPane.showMessageDialog(null, "Se cargaron productos de ejemplo.\nCodigo para probar: 7501000111111");
            }
        } catch (IOException | RuntimeException e) {
            JOptionPane.showMessageDialog(null, "No se pudo leer el inventario guardado: " + e.getMessage());
        }
    }

    private static void guardarDatos() {
        try {
            repositorio.guardar(inventario);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "No se pudo guardar el inventario: " + e.getMessage());
        }
    }
}
