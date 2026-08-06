package com.gestion.academica.vista;

import com.gestion.academica.controlador.ProfesorService;
import com.gestion.academica.modelo.Profesor;
import com.gestion.academica.util.Utils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;


// Clase ProfesoresPanel

public class ProfesoresPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private ProfesorService service = new ProfesorService();
    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private JButton btnRefresh;

    // Constructor de la clase
    public ProfesoresPanel() {
        setLayout(new BorderLayout(5, 5));
        initComponents();
        cargarDatos();
    }

    // Metodo: initComponents
    private void initComponents() {
        JToolBar toolbar = new JToolBar();
        toolbar.setFloatable(false);
        JButton btnNuevo    = new JButton("Nuevo");
        JButton btnEditar   = new JButton("Editar");
        JButton btnEliminar = new JButton("Eliminar");
        btnRefresh = new JButton("Actualizar");
        toolbar.add(btnNuevo);
        toolbar.addSeparator();
        toolbar.add(btnEditar);
        toolbar.addSeparator();
        toolbar.add(btnEliminar);
        toolbar.addSeparator();
        toolbar.add(btnRefresh);
        add(toolbar, BorderLayout.NORTH);

        String[] cols = {"ID", "N.Empleado", "Nombre", "Apellido", "Departamento", "Especialidad", "Titulo", "Salario"};
        modeloTabla = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modeloTabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getColumnModel().getColumn(0).setMaxWidth(50);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        btnNuevo.addActionListener(e -> mostrarFormulario(null));
        btnEditar.addActionListener(e -> {
            int row = tabla.getSelectedRow();
            if (row < 0) { Utils.showError("Error", "Seleccione un profesor"); return; }
            int id = (int) modeloTabla.getValueAt(row, 0);
            mostrarFormulario(service.obtenerProfesor(id));
        });
        btnEliminar.addActionListener(e -> {
            int row = tabla.getSelectedRow();
            if (row < 0) { Utils.showError("Error", "Seleccione un profesor"); return; }
            if (Utils.showConfirm("Confirmar", "¿Desea eliminar el profesor seleccionado?")) {
                int id = (int) modeloTabla.getValueAt(row, 0);
                if (service.eliminarProfesor(id)) {
                    Utils.showInfo("Exito", "Profesor eliminado correctamente");
                    cargarDatos();
                } else {
                    Utils.showError("Error", "No se pudo eliminar el profesor.\nVerifique que no tenga cursos asignados.");
                }
            }
        });
        btnRefresh.addActionListener(e -> cargarDatos());
    }

    // Metodo: cargarDatos
    private void cargarDatos() {
        btnRefresh.setEnabled(false);
        modeloTabla.setRowCount(0);

        SwingWorker<List<Profesor>, Void> worker = new SwingWorker<List<Profesor>, Void>() {
            @Override
            // Metodo: doInBackground
            protected List<Profesor> doInBackground() {
                return service.obtenerTodos();
            }

            @Override
            // Metodo: done
            protected void done() {
                try {
                    for (Profesor p : get()) {
                        modeloTabla.addRow(new Object[]{
                            p.getId(), p.getNumeroEmpleado(), p.getNombre(), p.getApellido(),
                            p.getDepartamento(), p.getEspecialidad(), p.getTitulo(),
                            String.format("%.2f", p.getSalario())
                        });
                    }
                } catch (Exception ex) {
                    Utils.showError("Error", "No se pudo cargar la lista de profesores.");
                } finally {
                    btnRefresh.setEnabled(true);
                }
            }
        };
        worker.execute();
    }

    // Metodo: mostrarFormulario
    private void mostrarFormulario(Profesor profesor) {
        boolean esNuevo = (profesor == null);
        if (esNuevo) profesor = new Profesor();

        JTextField txtCedula      = new JTextField(orEmpty(profesor.getCedula()), 20);
        JTextField txtNombre      = new JTextField(orEmpty(profesor.getNombre()), 20);
        JTextField txtApellido    = new JTextField(orEmpty(profesor.getApellido()), 20);
        JTextField txtEmail       = new JTextField(orEmpty(profesor.getEmail()), 20);
        JTextField txtTelefono    = new JTextField(orEmpty(profesor.getTelefono()), 20);
        JTextField txtDireccion   = new JTextField(orEmpty(profesor.getDireccion()), 20);
        JTextField txtUsuario     = new JTextField(orEmpty(profesor.getUsuario()), 20);
        JPasswordField txtClave   = new JPasswordField(orEmpty(profesor.getContrasena()), 20);
        JTextField txtNumEmp      = new JTextField(orEmpty(profesor.getNumeroEmpleado()), 20);
        JTextField txtDepto       = new JTextField(orEmpty(profesor.getDepartamento()), 20);
        JTextField txtEspecialidad= new JTextField(orEmpty(profesor.getEspecialidad()), 20);
        String[] titulos = {"PhD", "Maestria", "Licenciatura"};
        JComboBox<String> cmbTitulo = new JComboBox<>(titulos);
        if (profesor.getTitulo() != null) cmbTitulo.setSelectedItem(profesor.getTitulo());
        double salarioActual = profesor.getSalario() > 0 ? profesor.getSalario() : 1000.0;
        JSpinner spnSalario = new JSpinner(new SpinnerNumberModel(salarioActual, 0.0, 999999999.0, 100.0));
        JTextField txtHoraConsulta = new JTextField(orEmpty(profesor.getHoraConsulta()), 20);

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        form.add(new JLabel("Cedula:"));          form.add(txtCedula);
        form.add(new JLabel("Nombre:"));          form.add(txtNombre);
        form.add(new JLabel("Apellido:"));        form.add(txtApellido);
        form.add(new JLabel("Email:"));           form.add(txtEmail);
        form.add(new JLabel("Telefono:"));        form.add(txtTelefono);
        form.add(new JLabel("Direccion:"));       form.add(txtDireccion);
        form.add(new JLabel("Usuario:"));         form.add(txtUsuario);
        form.add(new JLabel("Contrasena:"));      form.add(txtClave);
        form.add(new JLabel("N. Empleado:"));     form.add(txtNumEmp);
        form.add(new JLabel("Departamento:"));    form.add(txtDepto);
        form.add(new JLabel("Especialidad:"));    form.add(txtEspecialidad);
        form.add(new JLabel("Titulo:"));          form.add(cmbTitulo);
        form.add(new JLabel("Salario:"));         form.add(spnSalario);
        form.add(new JLabel("Hora Consulta:"));   form.add(txtHoraConsulta);

        int res = JOptionPane.showConfirmDialog(this, form,
            esNuevo ? "Nuevo Profesor" : "Editar Profesor",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (res != JOptionPane.OK_OPTION) return;

        String cedula  = txtCedula.getText().trim();
        String nombre  = txtNombre.getText().trim();
        String numEmp  = txtNumEmp.getText().trim();
        if (cedula.isEmpty() || nombre.isEmpty() || numEmp.isEmpty()) {
            Utils.showError("Validacion", "Cedula, nombre y numero de empleado son obligatorios");
            return;
        }

        profesor.setCedula(cedula);
        profesor.setNombre(nombre);
        profesor.setApellido(txtApellido.getText().trim());
        profesor.setEmail(txtEmail.getText().trim());
        profesor.setTelefono(txtTelefono.getText().trim());
        profesor.setDireccion(txtDireccion.getText().trim());
        profesor.setUsuario(txtUsuario.getText().trim());
        profesor.setContrasena(new String(txtClave.getPassword()).trim());
        profesor.setNumeroEmpleado(numEmp);
        profesor.setDepartamento(txtDepto.getText().trim());
        profesor.setEspecialidad(txtEspecialidad.getText().trim());
        profesor.setTitulo((String) cmbTitulo.getSelectedItem());
        profesor.setSalario((double) spnSalario.getValue());
        profesor.setHoraConsulta(txtHoraConsulta.getText().trim());
        profesor.setActivo(true);

        boolean ok = esNuevo
            ? service.registrarProfesor(profesor)
            : service.actualizarProfesor(profesor);

        if (ok) {
            Utils.showInfo("Exito", esNuevo ? "Profesor registrado exitosamente" : "Profesor actualizado");
            cargarDatos();
        } else {
            String detalle = service.getUltimoError();
            if (detalle == null || detalle.trim().isEmpty()) {
                detalle = "Verifique que la cedula, numero de empleado y usuario no esten duplicados.";
            }
            Utils.showError("Error", "No se pudo " + (esNuevo ? "registrar" : "actualizar") + " el profesor.\n" + detalle);
        }
    }

    private String orEmpty(String s) { return s != null ? s : ""; }
}


