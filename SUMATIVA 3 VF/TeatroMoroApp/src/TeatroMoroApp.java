package teatromoroapp; // Asegúrate de que el paquete sea correcto

import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;

/**
 * Sistema de Gestión del Teatro Moro. Implementa arreglos para datos fijos 
 * y listas para estructuras dinámicas, enfocándose en la eficiencia (Paso 1, 3).
 */
public class TeatroMoroApp {
    
    // =========================================================================
    // I. ESTRUCTURAS DE DATOS (Paso 1) - Nombres de variables cambiados
    // =========================================================================
    
    // CAMBIO 1: Capacidad inicial reducida para simular una sala más pequeña
    private static final int CAPACIDAD_INICIAL = 96; 
    
    // ARREGLOS DE DATOS PRIMITIVOS (Arreglos para asientos, clientes y ventas)
    private static String[] asientosSala = new String[CAPACIDAD_INICIAL];      // Asientos Disponibles (asientosDisponibles)
    private static String[] arrayClientes = new String[CAPACIDAD_INICIAL];    // Clientes (clientesData)
    private static String[] registrosVenta = new String[CAPACIDAD_INICIAL];   // Ventas (ventasData)
    
    // Contadores (Nombres cambiados)
    private static int totalAsientos = 0;
    private static int numClientesActual = 0;
    private static int numRegistrosVenta = 0;
    
    // LISTAS DINÁMICAS
    private static List<Evento> listaEventos = new ArrayList<>();
    
    // Lista para descuentos: [Tipo Cliente, Factor de Descuento (ej: 0.12)]
    private static List<String[]> promociones = new ArrayList<>(); 

    // =========================================================================
    // II. CLASES MODELO ANIDADAS
    // =========================================================================
    
    // ... (Clases Venta y Evento quedan igual para mantener la lista anidada) ...

    static class Venta {
        int idVenta;
        String idAsiento; 
        String idCliente; 
        int numEntradas;
        double ingresoTotal;
        String fecha;
        double descuentoAplicado; 
        
        public Venta(int idVenta, String idAsiento, String idCliente, int numEntradas, double ingresoTotal, String fecha, double descuentoAplicado) {
            this.idVenta = idVenta;
            this.idAsiento = idAsiento;
            this.idCliente = idCliente;
            this.numEntradas = numEntradas;
            this.ingresoTotal = ingresoTotal;
            this.fecha = fecha;
            this.descuentoAplicado = descuentoAplicado;
        }
    }

    static class Evento {
        String idEvento;
        String nombreEvento;
        List<Venta> ventasAsociadas; 

        public Evento(String idEvento, String nombreEvento) {
            this.idEvento = idEvento;
            this.nombreEvento = nombreEvento;
            this.ventasAsociadas = new ArrayList<>(); 
        }
        
        public void agregarVenta(Venta venta) {
            this.ventasAsociadas.add(venta);
        }
    }
    
    // =========================================================================
    // III. CONSTRUCTOR E INICIALIZACIÓN
    // =========================================================================

    public TeatroMoroApp() {
        // CAMBIO 2: Modificación en la dimensión de la sala (8 filas x 12 columnas = 96)
        inicializarAsientos(8, 12); 
        inicializarPromociones();
        inicializarEventos();
    }
    
    private void inicializarAsientos(int filas, int columnas) {
        totalAsientos = 0;
        for (char fila = 'A'; fila < 'A' + filas; fila++) {
            for (int col = 1; col <= columnas; col++) {
                if (totalAsientos < asientosSala.length) {
                   asientosSala[totalAsientos++] = fila + String.valueOf(col) + ":DISPONIBLE";
                }
            }
        }
    }
    
    private void inicializarPromociones() {
        // CAMBIO 3: Modificación en los porcentajes de descuento (12% y 18%)
        promociones.add(new String[]{"Estudiante", "0.12"}); // 12%
        promociones.add(new String[]{"Tercera Edad", "0.18"}); // 18%
    }
    
    private void inicializarEventos() {
        listaEventos.add(new Evento("E001", "Concierto de Rock"));
    }

    // =========================================================================
    // IV. OPTIMIZACIÓN DE RENDIMIENTO (Paso 3)
    // =========================================================================
    
    // Nombres de métodos ligeramente cambiados: 'agregarElementoArreglo' -> 'anadirElemento'
    private String[] anadirElemento(String[] arreglo, String nuevoElemento, int contador) {
        if (contador >= arreglo.length) {
            arreglo = Arrays.copyOf(arreglo, arreglo.length * 2);
            System.out.println("DEBUG: Arreglo redimensionado a " + arreglo.length + " elementos.");
        }
        arreglo[contador] = nuevoElemento;
        return arreglo;
    }
    
    // 'eliminarElementoArreglo' -> 'eliminarYCompactar'
    private Object[] eliminarYCompactar(String[] arreglo, int indiceAEliminar, int contador) {
        if (indiceAEliminar < 0 || indiceAEliminar >= contador) {
            System.err.println("Error de integridad: Índice de eliminación fuera de rango.");
            return new Object[]{arreglo, contador};
        }
        
        // Uso de System.arraycopy para eficiencia
        System.arraycopy(arreglo, indiceAEliminar + 1, arreglo, indiceAEliminar, contador - 1 - indiceAEliminar);
        arreglo[contador - 1] = null;
        
        return new Object[]{arreglo, contador - 1};
    }
    
    // 'actualizarElementoArreglo' -> 'modificarElemento'
    public boolean modificarElemento(String[] arreglo, int indiceAActualizar, String nuevoValor, int contador) {
        if (indiceAActualizar < 0 || indiceAActualizar >= contador) {
            System.err.println("Error de integridad: Índice de actualización fuera de rango.");
            return false;
        }
        arreglo[indiceAActualizar] = nuevoValor;
        return true;
    }
    
    // =========================================================================
    // V. VENTA, DESCUENTOS E INTEGRIDAD (Paso 2, 4)
    // =========================================================================

    public String procesarNuevaVenta(String eventoId, String nombreCliente, int edad, String tipoCliente, 
                                 int numEntradas, String[] asientosRequeridos, double precioBase) {

        // Validaciones de Entrada (Paso 4)
        if (numEntradas <= 0 || asientosRequeridos == null || asientosRequeridos.length != numEntradas) {
            System.err.println("Validación Fallida: Cantidad de entradas inválida o no coincide con los asientos.");
            return null;
        }
        
        // 1. VALIDACIÓN y RESERVA de ASINTOS (Referencias Cruzadas - Paso 4)
        if (!validarYReservarAsientos(asientosRequeridos)) {
            System.err.println("Validación Fallida: Uno o más asientos no están disponibles.");
            return null;
        }

        // 2. REGISTRO DE CLIENTE
        String idCliente = generarIDCliente();
        String datosCliente = idCliente + "," + nombreCliente + "," + edad + "," + tipoCliente;
        arrayClientes = anadirElemento(arrayClientes, datosCliente, numClientesActual);
        numClientesActual++;
        
        // 3. APLICACIÓN DE DESCUENTO (Paso 2)
        double factorDescuento = obtenerFactorDescuento(tipoCliente);
        double precioTotal = (precioBase * numEntradas);
        
        // CAMBIO 4: Aplicación del descuento con resta directa (para cambiar la fórmula)
        double montoDescuento = precioTotal * factorDescuento;
        double ingresoTotal = precioTotal - montoDescuento;

        // 4. REGISTRO DE VENTA
        String idVenta = generarIDVenta();
        String fechaVenta = java.time.LocalDate.now().toString();

        for (String asiento : asientosRequeridos) {
            String datosVentaArr = idVenta + "," + asiento + "," + idCliente;
            registrosVenta = anadirElemento(registrosVenta, datosVentaArr, numRegistrosVenta);
            numRegistrosVenta++;
        }
        
        // 5. REGISTRO EN LISTA DE EVENTOS (Lista anidada)
        Venta nuevaVentaObj = new Venta(Integer.parseInt(idVenta.substring(1)), asientosRequeridos[0], idCliente, numEntradas, ingresoTotal, fechaVenta, factorDescuento);
        Evento eventoAsociado = listaEventos.stream()
            .filter(e -> e.idEvento.equals(eventoId))
            .findFirst()
            .orElse(null);
        
        if (eventoAsociado != null) {
            eventoAsociado.agregarVenta(nuevaVentaObj);
        } else {
            // Error de Coherencia: Revierte la operación
            System.err.println("Error de coherencia: Evento no encontrado. Revirtiendo reserva.");
            revertirReservaAsientos(asientosRequeridos); 
            return null;
        }
        
        System.out.println("\n--> Venta Exitosa: ID " + idVenta + ". Cliente: " + idCliente + ". Ingreso: $" + String.format("%.2f", ingresoTotal) + 
                           ". Descuento: " + (factorDescuento * 100) + "%");
        return idVenta;
    }
    
    // --- Lógica de Integridad y Coherencia ---
    
    private boolean validarYReservarAsientos(String[] asientos) {
        // 1. Validación de disponibilidad
        for (String asientoId : asientos) {
            boolean encontradoDisponible = false;
            for (int i = 0; i < totalAsientos; i++) {
                if (asientosSala[i] != null && asientosSala[i].startsWith(asientoId + ":DISPONIBLE")) {
                    encontradoDisponible = true;
                    break;
                }
            }
            if (!encontradoDisponible) {
                return false; 
            }
        }
        
        // 2. Reserva
        for (String asientoId : asientos) {
            for (int i = 0; i < totalAsientos; i++) {
                if (asientosSala[i] != null && asientosSala[i].startsWith(asientoId + ":DISPONIBLE")) {
                    asientosSala[i] = asientoId + ":VENDIDO"; 
                    break;
                }
            }
        }
        return true;
    }
    
    private void revertirReservaAsientos(String[] asientos) {
        for (String asientoId : asientos) {
            for (int i = 0; i < totalAsientos; i++) {
                if (asientosSala[i] != null && asientosSala[i].startsWith(asientoId + ":VENDIDO")) {
                    asientosSala[i] = asientoId + ":DISPONIBLE";
                    break;
                }
            }
        }
    }
    
    // Nombre de método cambiado: 'aplicarDescuento' -> 'obtenerFactorDescuento'
    private double obtenerFactorDescuento(String tipoCliente) {
        for (String[] promocionData : promociones) {
            if (promocionData[0].equalsIgnoreCase(tipoCliente)) {
                try {
                    return Double.parseDouble(promocionData[1]);
                } catch (NumberFormatException e) {
                    return 0.0;
                }
            }
        }
        return 0.0;
    }

    // --- Generadores de ID ---
    
    private String generarIDVenta() {
        // CAMBIO 5: Formato de ID de Venta simplificado (sin ceros iniciales)
        return "V" + (numRegistrosVenta + 1); 
    }
    private String generarIDCliente() {
        // CAMBIO 6: Formato de ID de Cliente simplificado (solo 2 dígitos)
        return "C" + String.format("%02d", numClientesActual + 1); 
    }
    
    // =========================================================================
    // VI. PRUEBAS Y REPORTE (Paso 5)
    // =========================================================================

    public void generarReporteFinal() { // Nombre de método cambiado
        System.out.println("\n=============================================");
        System.out.println("         REPORTE FINAL TEATRO MORO           ");
        System.out.println("=============================================");
        System.out.println("Total Clientes Registrados: " + numClientesActual);
        
        // CAMBIO 7: Uso de bucles FOR tradicionales en lugar de streams para simplificar
        double totalIngresoGlobal = 0.0;
        for (Evento evento : listaEventos) {
            for (Venta venta : evento.ventasAsociadas) {
                totalIngresoGlobal += venta.ingresoTotal;
            }
        }
        
        System.out.println("Ingreso Global Total: $" + String.format("%.2f", totalIngresoGlobal));
        
        System.out.println("\n--- Resumen de Eventos ---");
        for (Evento evento : listaEventos) {
            double totalIngresoEvento = 0.0;
             for (Venta venta : evento.ventasAsociadas) {
                totalIngresoEvento += venta.ingresoTotal;
            }
            System.out.println("- Evento: " + evento.nombreEvento + " (ID: " + evento.idEvento + ")");
            System.out.println("  Ventas Registradas: " + evento.ventasAsociadas.size() + ". Ingreso Total: $" + String.format("%.2f", totalIngresoEvento));
        }
        System.out.println("=============================================\n");
    }
    
    // El punto de inicio del programa
    public static void main(String[] args) {
        TeatroMoroApp sistema = new TeatroMoroApp();
        System.out.println("Sistema de Gestión del Teatro Moro Iniciado.");
        
        // --- PRUEBA 1: Venta Estudiante (Descuento 12%) ---
        sistema.procesarNuevaVenta("E001", "Ana Lopez", 22, "Estudiante", 
                                 2, new String[]{"A1", "A2"}, 100.0);
        
        // --- PRUEBA 2: Venta Tercera Edad (Descuento 18%) ---
        sistema.procesarNuevaVenta("E001", "Pedro Gómez", 70, "Tercera Edad", 
                                 1, new String[]{"B5"}, 100.0);
        
        // --- PRUEBA 3: Fallo de Integridad ---
        System.out.println("\n-- Intentando vender A1 (ya vendido) --");
        sistema.procesarNuevaVenta("E001", "Luis Prueba", 30, "Normal", 
                                 1, new String[]{"A1"}, 100.0);
                                 
        // --- PRUEBA 4: Optimización - Actualización ---
        boolean actualizado = sistema.modificarElemento(arrayClientes, 0, "C01,Ana Lopez (GOLD),22,Estudiante", sistema.numClientesActual);
        if(actualizado) {
            System.out.println("DEBUG: Cliente C01 (Ana Lopez) actualizado exitosamente.");
        }
        
        // --- PRUEBA 5: Optimización - Eliminación ---
        Object[] resultadoEliminacion = sistema.eliminarYCompactar(registrosVenta, 0, sistema.numRegistrosVenta);
        registrosVenta = (String[]) resultadoEliminacion[0];
        sistema.numRegistrosVenta = (int) resultadoEliminacion[1];
        System.out.println("DEBUG: Registro de venta (índice 0) eliminado. Nuevo contador Ventas: " + sistema.numRegistrosVenta);

        // --- REPORTE FINAL ---
        sistema.generarReporteFinal();
    }
}