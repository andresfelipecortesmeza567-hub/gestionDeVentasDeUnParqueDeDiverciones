package mvd.vista;

import mvd.controller.ControladorParque;
import mvd.modelo.Atraccion;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

public class vistaPrincipal {
    private JPanel mainPanel;
    private JTabbedPane tabbedPane1;
    private JTabbedPane tabbedPane2;
    private JComboBox<Atraccion> comboBoxAtracciones;
    private JSpinner spinnerCantidad;
    private JCheckBox fotoDelRecuerdoCheckBox;
    private JCheckBox comboDeComidaCheckBox;
    private JButton agregarBoletaButton;
    private JButton confirmarBoletaButton;
    private JButton eliminarButton;
    private JTable tableBoletas;
    private JButton mostrarHistorialButton;
    private JTextField textField1;;
    private JButton buscarClienteButton;
    private JLabel labelDetallesAtraccion;
    private JLabel labelTotalParcial;
    private JSpinner spinnerEdad;

    public vistaPrincipal() {
        // Configurar spinner para cantidad (1-20)
        spinnerCantidad.setModel(new SpinnerNumberModel(1, 1, 20, 1));

        // Configurar spinner de edad si existe
        if (spinnerEdad != null) {
            spinnerEdad.setModel(new SpinnerNumberModel(1, 1, 100, 1));
        }

        // Configurar selección del comboBox para mostrar detalles
        comboBoxAtracciones.addActionListener(e -> {
            if (agregarBoletaButton.getActionListeners().length > 0) {
                ActionEvent event = new ActionEvent(this, ActionEvent.ACTION_PERFORMED, "MOSTRAR_DETALLES");
                for (ActionListener listener : agregarBoletaButton.getActionListeners()) {
                    listener.actionPerformed(event);
                }
            }
        });
    }

    public void llenarComboAtracciones(ArrayList<Atraccion> atracciones) {
        comboBoxAtracciones.removeAllItems();
        for (Atraccion a : atracciones) {
            comboBoxAtracciones.addItem(a);
        }
    }

    public void setControlador(ActionListener listener) {
        agregarBoletaButton.addActionListener(listener);
        agregarBoletaButton.setActionCommand("AGREGAR");

        eliminarButton.addActionListener(listener);
        eliminarButton.setActionCommand("ELIMINAR");

        confirmarBoletaButton.addActionListener(listener);
        confirmarBoletaButton.setActionCommand("CONFIRMAR");

        mostrarHistorialButton.addActionListener(listener);
        mostrarHistorialButton.setActionCommand("HISTORIAL");

        buscarClienteButton.addActionListener(listener);
        buscarClienteButton.setActionCommand("BUSCAR");
    }

    public void setTableModel(DefaultTableModel model) {
        tableBoletas.setModel(model);
    }

    public void mostrarDetallesAtraccion(String detalles) {

        labelDetallesAtraccion.setText("<html>" + detalles.replaceAll("\n", "<br>") + "</html>");
    }

    public void actualizarTotalParcial(double total) {
        labelTotalParcial.setText(String.format("Total parcial: $%.0f", total));
    }

    public void limpiarExtras() {
        fotoDelRecuerdoCheckBox.setSelected(false);
        comboDeComidaCheckBox.setSelected(false);
        spinnerCantidad.setValue(1);
    }

    // Getters
    public JComboBox<Atraccion> getComboBoxAtracciones() { return comboBoxAtracciones; }
    public int getCantidad() { return (int) spinnerCantidad.getValue(); }
    public int getEdadCliente() {
        if (spinnerEdad != null) {
            return (int) spinnerEdad.getValue();
        }
        return 18;
    }
    public boolean isFotoSelected() { return fotoDelRecuerdoCheckBox.isSelected(); }
    public boolean isComidaSelected() { return comboDeComidaCheckBox.isSelected(); }
    public String getNombreCliente() { return textField1.getText(); }
    public JTable getTablaBoletas() { return tableBoletas; }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            vistaPrincipal vista = new vistaPrincipal();
            ControladorParque controlador = new ControladorParque(vista);

            JFrame frame = new JFrame("Gestión de Parque de Diversiones");
            frame.setContentPane(vista.mainPanel);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.pack();
            frame.setSize(700, 600);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}