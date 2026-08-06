package com.gestion.academica.vista;

import com.gestion.academica.controlador.EstudianteService;
import com.gestion.academica.modelo.Estudiante;
import com.gestion.academica.modelo.Usuario;
import com.gestion.academica.util.Utils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;


// Clase EstudiantesPanel

public class EstudiantesPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private EstudianteService service = new EstudianteService();
    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private JButton btnRefresh;
    private boolean soloLectura;

    // Constructor de la clase
    public EstudiantesPanel() {
        this(null);
    }

    // Constructor de la clase
    public EstudiantesPanel(Usuario usuarioActual) {
        this.soloLectura = usuarioActual != null && !"ADMIN".equalsIgnoreCase(usuarioActual.getRol());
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

        String[] cols = {"ID", "Cedula", "Nombre", "Apellido", "Carrera", "Semestre", "Promedio", "Estado Academico"};
        modeloTabla = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modeloTabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getColumnModel().getColumn(0).setMaxWidth(50);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        if (soloLectura) {
            btnNuevo.setEnabled(false);
            btnEditar.setEnabled(false);
            btnEliminar.setEnabled(false);
        }

        btnNuevo.addActionListener(e -> mostrarFormulario(null));
        btnEditar.addActionListener(e -> {
            int row = tabla.getSelectedRow();
            if (row < 0) { Utils.showError("Error", "Seleccione un estudiante"); return; }
            int id = (int) modeloTabla.getValueAt(row, 0);
            mostrarFormulario(service.obtenerEstudiante(id));
        });
        btnEliminar.addActionListener(e -> {
            int row = tabla.getSelectedRow();
            if (row < 0) { Utils.showError("Error", "Seleccione un estudiante"); return; }
            if (Utils.showConfirm("Confirmar", "¿Desea eliminar el estudiante seleccionado?")) {
                int id = (int) modeloTabla.getValueAt(row, 0);
                if (service.eliminarEstudiante(id)) {
                    Utils.showInfo("Exito", "Estudiante eliminado correctamente");
                    cargarDatos();
                } else {
                    Utils.showError("Error", "No se pudo eliminar el estudiante");
                }
            }
        });
        btnRefresh.addActionListener(e -> cargarDatos());
    }

    // Metodo: cargarDatos
    private void cargarDatos() {
        btnRefresh.setEnabled(false);
        modeloTabla.setRowCount(0);

        SwingWorker<List<Estudiante>, Void> worker = new SwingWorker<List<Estudiante>, Void>() {
            @Override
            // Metodo: doInBackground
            protected List<Estudiante> doInBackground() {
                return service.obtenerTodos();
            }

            @Override
            // Metodo: done
            protected void done() {
                try {
                    for (Estudiante est : get()) {
                        modeloTabla.addRow(new Object[]{
                            est.getId(), est.getCedula(), est.getNombre(), est.getApellido(),
                            est.getCarrera(), est.getSemestre(),
                            String.format("%.2f", est.getPromedio()),
                            est.getEstadoAcademico()
                        });
                    }
                } catch (Exception ex) {
                    Utils.showError("Error", "No se pudo cargar la lista de estudiantes.");
                } finally {
                    btnRefresh.setEnabled(true);
                }
            }
        };
        worker.execute();
    }

    // Metodo: mostrarFormulario
    private void mostrarFormulario(Estudiante estudiante) {
        boolean esNuevo = (estudiante == null);
        if (esNuevo) estudiante = new Estudiante();

        JTextField txtCedula    = new JTextField(orEmpty(estudiante.getCedula()), 20);
        JTextField txtNombre    = new JTextField(orEmpty(estudiante.getNombre()), 20);
        JTextField txtApellido  = new JTextField(orEmpty(estudiante.getApellido()), 20);
        JTextField txtEmail     = new JTextField(orEmpty(estudiante.getEmail()), 20);
        JTextField txtTelefono  = new JTextField(orEmpty(estudiante.getTelefono()), 20);
        JTextField txtDireccion = new JTextField(orEmpty(estudiante.getDireccion()), 20);
        JTextField txtUsuario   = new JTextField(orEmpty(estudiante.getUsuario()), 20);
        JPasswordField txtClave = new JPasswordField(orEmpty(estudiante.getContrasena()), 20);
        JTextField txtMatricula = new JTextField(orEmpty(estudiante.getMatricula()), 20);
        JTextField txtCarrera   = new JTextField(orEmpty(estudiante.getCarrera()), 20);
        int semestreActual = estudiante.getSemestre() > 0 ? estudiante.getSemestre() : 1;
        JSpinner spnSemestre = new JSpinner(new SpinnerNumberModel(semestreActual, 1, 8, 1));

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        form.add(new JLabel("Cedula:"));     form.add(txtCedula);
        form.add(new JLabel("Nombre:"));     form.add(txtNombre);
        form.add(new JLabel("Apellido:"));   form.add(txtApellido);
        form.add(new JLabel("Email:"));      form.add(txtEmail);
        form.add(new JLabel("Telefono:"));   form.add(txtTelefono);
        form.add(new JLabel("Direccion:"));  form.add(txtDireccion);
        form.add(new JLabel("Usuario:"));    form.add(txtUsuario);
        form.add(new JLabel("Contrasena:")); form.add(txtClave);
        form.add(new JLabel("Matricula:"));  form.add(txtMatricula);
        form.add(new JLabel("Carrera:"));    form.add(txtCarrera);
        form.add(new JLabel("Semestre:"));   form.add(spnSemestre);

        int res = JOptionPane.showConfirmDialog(this, form,
            esNuevo ? "Nuevo Estudiante" : "Editar Estudiante",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (res != JOptionPane.OK_OPTION) return;

        String cedula   = txtCedula.getText().trim();
        String nombre   = txtNombre.getText().trim();
        String matricula = txtMatricula.getText().trim();
        if (cedula.isEmpty() || nombre.isEmpty() || matricula.isEmpty()) {
            Utils.showError("Validacion", "Cedula, nombre y matricula son obligatorios");
            return;
        }

        estudiante.setCedula(cedula);
        estudiante.setNombre(nombre);
        estudiante.setApellido(txtApellido.getText().trim());
        estudiante.setEmail(txtEmail.getText().trim());
        estudiante.setTelefono(txtTelefono.getText().trim());
        estudiante.setDireccion(txtDireccion.getText().trim());
        estudiante.setUsuario(txtUsuario.getText().trim());
        estudiante.setContrasena(new String(txtClave.getPassword()).trim());
        estudiante.setMatricula(matricula);
        estudiante.setCarrera(txtCarrera.getText().trim());
        estudiante.setSemestre((int) spnSemestre.getValue());
        estudiante.setActivo(true);
        if (esNuevo) estudiante.setFechaIngreso(LocalDate.now().toString());

        boolean ok = esNuevo
            ? service.registrarEstudiante(estudiante)
            : service.actualizarEstudiante(estudiante);

        if (ok) {
            Utils.showInfo("Exito", esNuevo ? "Estudiante registrado exitosamente" : "Estudiante actualizado");
            cargarDatos();
        } else {
            String detalle = service.getUltimoError();
            String mensaje = "No se pudo " + (esNuevo ? "registrar" : "actualizar") + " el estudiante.";
            if (detalle != null && !detalle.trim().isEmpty()) {
                mensaje += "\nDetalle tecnico: " + detalle;
            } else {
                mensaje += "\nVerifique que la cedula y matricula no esten duplicadas.";
            }
            Utils.showError("Error", mensaje);
        }
    }

    private String orEmpty(String s) { return s != null ? s : ""; }
}


