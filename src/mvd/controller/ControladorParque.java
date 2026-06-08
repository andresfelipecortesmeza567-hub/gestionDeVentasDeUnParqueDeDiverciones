package mvd.controller;

import mvd.vista.vistaPrincipal;
import mvd.modelo.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.io.*;

public class ControladorParque implements ActionListener {
    private vistaPrincipal vista;
    private ArchivoManager archivoManager;
    private ArrayList<DetalleBoleta> listaBoletas;
    private ArrayList<Atraccion> listaAtracciones;
    private DefaultTableModel modeloTabla;

    public ControladorParque(vistaPrincipal vista) {
        this.vista = vista;
        this.archivoManager = new ArchivoManager();
        this.listaBoletas = new ArrayList<>();
        this.listaAtracciones = inicializarAtracciones();

        // Configurar el modelo de la tabla
        modeloTabla = new DefaultTableModel(
                new String[]{"Atracción", "Cantidad", "Foto", "Comida", "Subtotal"}, 0
        );
        this.vista.setTableModel(modeloTabla);

        // Llenar el comboBox y configurar listener para mostrar detalles
        this.vista.llenarComboAtracciones(listaAtracciones);
        this.vista.setControlador(this);
    }

    private ArrayList<Atraccion> inicializarAtracciones() {
        ArrayList<Atraccion> lista = new ArrayList<>();
        lista.add(new Atraccion("Montaña Rusa", "Extrema", 8, 12000, 12));
        lista.add(new Atraccion("Casa del Terror", "Suspenso", 5, 8000, 14));
        lista.add(new Atraccion("Rueda de la Fortuna", "Familiar", 15, 6000, 3));
        lista.add(new Atraccion("Carros Chocones", "Familiar", 6, 7000, 6));
        lista.add(new Atraccion("Simulador 4D", "Tecnología", 10, 10000, 8));
        lista.add(new Atraccion("Barco Pirata", "Extrema", 4, 9000, 10));
        return lista;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        switch (e.getActionCommand()) {
            case "MOSTRAR_DETALLES":
                mostrarDetallesAtraccion();
                break;
            case "AGREGAR":
                agregarBoleta();
                break;
            case "CONFIRMAR":
                confirmarCompra();
                break;
            case "BUSCAR":
                buscarCliente();
                break;
            case "ELIMINAR":
                eliminarBoleta();
                break;
            case "HISTORIAL":
                mostrarHistorial();
                break;
        }
    }

    private void mostrarDetallesAtraccion() {
        // CORREGIDO: Obtener directamente el objeto Atraccion del JComboBox
        Atraccion atraccion = (Atraccion) vista.getComboBoxAtracciones().getSelectedItem();

        if (atraccion != null) {
            String detalles = String.format(
                    "Categoría: %s\nDuración: %d minutos\nPrecio base: $%.0f\nEdad mínima: %d años",
                    atraccion.getCategoria(),
                    atraccion.getDuracionMinutos(),
                    atraccion.getPrecioBase(),
                    atraccion.getEdadMinima()
            );
            vista.mostrarDetallesAtraccion(detalles);
        }
    }

    private void agregarBoleta() {
        try {
            // CORREGIDO: Obtener directamente el objeto Atraccion
            Atraccion atraccion = (Atraccion) vista.getComboBoxAtracciones().getSelectedItem();
            int cantidad = vista.getCantidad();

            // Validar cantidad
            if (cantidad <= 0) {
                JOptionPane.showMessageDialog(null, "La cantidad debe ser mayor a 0.");
                return;
            }

            // Validar edad mínima (si tienes spinner de edad)
            int edadCliente = vista.getEdadCliente();
            if (edadCliente < atraccion.getEdadMinima()) {
                JOptionPane.showMessageDialog(null,
                        "No cumple con la edad mínima requerida para " + atraccion.getNombre() +
                                ".\nEdad mínima: " + atraccion.getEdadMinima() + " años");
                return;
            }

            DetalleBoleta boleta = new DetalleBoleta(atraccion, cantidad,
                    vista.isFotoSelected(), vista.isComidaSelected());
            listaBoletas.add(boleta);

            // Agregar a la tabla
            modeloTabla.addRow(boleta.toTableRow());

            // Actualizar total parcial
            actualizarTotalParcial();

            JOptionPane.showMessageDialog(null, "Boleta agregada correctamente");

            // Limpiar selección de extras
            vista.limpiarExtras();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Error: Ingrese valores numéricos válidos.");
        } catch (ClassCastException e) {
            JOptionPane.showMessageDialog(null, "Error al seleccionar la atracción.");
        }
    }

    private void actualizarTotalParcial() {
        double total = 0;
        for (DetalleBoleta b : listaBoletas) {
            total += b.getSubtotal();
        }
        vista.actualizarTotalParcial(total);
    }

    private void eliminarBoleta() {
        int filaSeleccionada = vista.getTablaBoletas().getSelectedRow();

        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(null, "Por favor, seleccione una boleta para eliminar.",
                    "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Confirmar eliminación
        int confirm = JOptionPane.showConfirmDialog(null,
                "¿Está seguro de eliminar esta boleta?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            listaBoletas.remove(filaSeleccionada);
            modeloTabla.removeRow(filaSeleccionada);
            actualizarTotalParcial();
            JOptionPane.showMessageDialog(null, "Boleta eliminada correctamente.");
        }
    }

    private void confirmarCompra() {
        // Validar que haya boletas
        if (listaBoletas.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No hay boletas en el registro.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Solicitar nombre del cliente
        String nombreCliente = JOptionPane.showInputDialog(null,
                "Ingrese el nombre del cliente:",
                "Confirmar compra",
                JOptionPane.QUESTION_MESSAGE);

        if (nombreCliente == null || nombreCliente.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "El nombre del cliente no puede estar vacío.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        nombreCliente = nombreCliente.trim();

        // Mostrar resumen de compra
        StringBuilder resumen = new StringBuilder();
        resumen.append("=== RESUMEN DE COMPRA ===\n");
        resumen.append("Cliente: ").append(nombreCliente).append("\n\n");
        resumen.append("Detalle de compra:\n");

        int totalPersonas = 0;
        double totalPagar = 0;

        for (DetalleBoleta d : listaBoletas) {
            resumen.append("• ").append(d.getAtraccion().getNombre())
                    .append(" - ").append(d.getCantidadPersonas()).append(" personas")
                    .append(" - Foto: ").append(d.isIncluyeFoto() ? "Sí" : "No")
                    .append(" - Comida: ").append(d.isIncluyeComida() ? "Sí" : "No")
                    .append(" - Subtotal: $").append(String.format("%.0f", d.getSubtotal()))
                    .append("\n");
            totalPersonas += d.getCantidadPersonas();
            totalPagar += d.getSubtotal();
        }

        resumen.append("\nTotal personas: ").append(totalPersonas)
                .append("\nTotal a pagar: $").append(String.format("%.0f", totalPagar));

        int confirmar = JOptionPane.showConfirmDialog(null,
                resumen.toString(),
                "Confirmar compra",
                JOptionPane.YES_NO_OPTION);

        if (confirmar != JOptionPane.YES_OPTION) {
            return;
        }

        // Guardar en archivo
        String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        CompraParque compra = new CompraParque(nombreCliente, fecha, listaBoletas);

        FileWriter fw = null;
        try {
            fw = new FileWriter("compras_parque.txt", true);
            fw.write(compra.formatearParaArchivo() + "\n");
            JOptionPane.showMessageDialog(null, "¡Compra guardada con éxito!");

            // Limpiar registro actual
            listaBoletas.clear();
            modeloTabla.setRowCount(0);
            actualizarTotalParcial();

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "Error al guardar la compra: " + ex.getMessage());
        } finally {
            try {
                if (fw != null) {
                    fw.close();
                    System.out.println("Archivo guardado y cerrado correctamente.");
                }
            } catch (IOException ex) {
                System.err.println("Error al cerrar el archivo: " + ex.getMessage());
            }
        }
    }

    private void buscarCliente() {
        String nombre = vista.getNombreCliente();

        if (nombre == null || nombre.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Ingrese un nombre para buscar.",
                    "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String resultados = archivoManager.buscarPorCliente(nombre.trim());
        JTextArea textArea = new JTextArea(resultados);
        textArea.setEditable(false);
        textArea.setRows(10);
        textArea.setColumns(50);
        JScrollPane scrollPane = new JScrollPane(textArea);
        JOptionPane.showMessageDialog(null, scrollPane, "Resultados de búsqueda",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarHistorial() {
        BufferedReader br = null;
        try {
            File archivo = new File("compras_parque.txt");
            if (!archivo.exists()) {
                JOptionPane.showMessageDialog(null, "Aún no existen compras registradas.",
                        "Historial", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            br = new BufferedReader(new FileReader(archivo));
            String linea;
            StringBuilder historial = new StringBuilder();
            historial.append("=== HISTORIAL DE COMPRAS ===\n\n");

            while ((linea = br.readLine()) != null) {
                historial.append(linea).append("\n");
            }

            JTextArea textArea = new JTextArea(historial.toString());
            textArea.setEditable(false);
            textArea.setRows(15);
            textArea.setColumns(60);
            JScrollPane scrollPane = new JScrollPane(textArea);
            JOptionPane.showMessageDialog(null, scrollPane, "Historial de Compras",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (FileNotFoundException e) {
            JOptionPane.showMessageDialog(null, "Aún no existen compras registradas.");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error al leer el archivo: " + e.getMessage());
        } finally {
            try {
                if (br != null) {
                    br.close();
                    System.out.println("Historial mostrado, archivo cerrado.");
                }
            } catch (IOException e) {
                System.err.println("Error al cerrar el archivo: " + e.getMessage());
            }
        }
    }

    private Atraccion buscarAtraccion(String nombre) {
        for (Atraccion a : listaAtracciones) {
            if (a.getNombre().equals(nombre)) return a;
        }
        return null;
    }
}