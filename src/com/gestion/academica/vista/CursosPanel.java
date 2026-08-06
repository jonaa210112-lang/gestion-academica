package com.gestion.academica.vista;

import com.gestion.academica.controlador.CursoService;
import com.gestion.academica.controlador.ProfesorService;
import com.gestion.academica.modelo.Curso;
import com.gestion.academica.modelo.Profesor;
import com.gestion.academica.modelo.Usuario;
import com.gestion.academica.util.Utils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;


// Clase CursosPanel

public class CursosPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private CursoService cursoService     = new CursoService();
    private ProfesorService profesorService = new ProfesorService();
    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private JButton btnRefresh;
    private Usuario usuarioActual;
    private boolean soloLectura;

    // Constructor de la clase
    public CursosPanel() {
        this(null);
    }

    // Constructor de la clase
    public CursosPanel(Usuario usuarioActual) {
        this.usuarioActual = usuarioActual;
        this.soloLectura = usuarioActual != null && "PROFESOR".equalsIgnoreCase(usuarioActual.getRol());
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

        String[] cols = {"ID", "Codigo", "Nombre", "Profesor", "Creditos", "Capacidad", "Matriculados", "Cupos", "Estado"};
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
            if (row < 0) { Utils.showError("Error", "Seleccione un curso"); return; }
            int id = (int) modeloTabla.getValueAt(row, 0);
            mostrarFormulario(cursoService.obtenerCurso(id));
        });
        btnEliminar.addActionListener(e -> {
            int row = tabla.getSelectedRow();
            if (row < 0) { Utils.showError("Error", "Seleccione un curso"); return; }
            if (Utils.showConfirm("Confirmar", "¿Desea eliminar el curso seleccionado?")) {
                int id = (int) modeloTabla.getValueAt(row, 0);
                if (cursoService.eliminarCurso(id)) {
                    Utils.showInfo("Exito", "Curso eliminado correctamente");
                    cargarDatos();
                } else {
                    Utils.showError("Error", "No se pudo eliminar el curso.\nVerifique que no tenga matriculas activas.");
                }
            }
        });
        btnRefresh.addActionListener(e -> cargarDatos());
    }

    // Metodo: cargarDatos
    private void cargarDatos() {
        btnRefresh.setEnabled(false);
        modeloTabla.setRowCount(0);

        SwingWorker<List<Curso>, Void> worker = new SwingWorker<List<Curso>, Void>() {
            @Override
            // Metodo: doInBackground
            protected List<Curso> doInBackground() {
                if (usuarioActual != null && "PROFESOR".equalsIgnoreCase(usuarioActual.getRol())) {
                    return cursoService.obtenerPorNombreProfesor(usuarioActual.getNombreCompleto());
                }
                return cursoService.obtenerTodos();
            }

            @Override
            // Metodo: done
            protected void done() {
                try {
                    for (Curso c : get()) {
                        modeloTabla.addRow(new Object[]{
                            c.getId(), c.getCodigo(), c.getNombre(), c.getNombreProfesor(),
                            c.getCreditos(), c.getCapacidad(), c.getEstudiantesMatriculados(),
                            c.getCuposDisponibles(), c.getEstado()
                        });
                    }
                } catch (Exception ex) {
                    Utils.showError("Error", "No se pudo cargar la lista de cursos.");
                } finally {
                    btnRefresh.setEnabled(true);
                }
            }
        };
        worker.execute();
    }

    // Metodo: mostrarFormulario
    private void mostrarFormulario(Curso curso) {
        boolean esNuevo = (curso == null);
        if (esNuevo) curso = new Curso();

        List<Profesor> profesores = profesorService.obtenerTodos();
        if (profesores.isEmpty()) {
            Utils.showError("Error", "No hay profesores registrados. Registre un profesor primero.");
            return;
        }

        JTextField txtCodigo      = new JTextField(orEmpty(curso.getCodigo()), 20);
        JTextField txtNombre      = new JTextField(orEmpty(curso.getNombre()), 20);
        JTextField txtDescripcion = new JTextField(orEmpty(curso.getDescripcion()), 20);
        int credActual = curso.getCreditos() > 0 ? curso.getCreditos() : 3;
        int horasActual = curso.getHoras() > 0 ? curso.getHoras() : 48;
        int capActual = curso.getCapacidad() > 0 ? curso.getCapacidad() : 30;
        JSpinner spnCreditos = new JSpinner(new SpinnerNumberModel(credActual, 1, 10, 1));
        JSpinner spnHoras    = new JSpinner(new SpinnerNumberModel(horasActual, 1, 200, 1));
        JSpinner spnCapacidad= new JSpinner(new SpinnerNumberModel(capActual, 1, 200, 1));
        JComboBox<Profesor> cmbProfesor = new JComboBox<>();
        for (Profesor p : profesores) cmbProfesor.addItem(p);
        cmbProfesor.setRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Profesor) {
                    Profesor p = (Profesor) value;
                    setText(p.getNombreCompleto() + " (" + p.getDepartamento() + ")");
                }
                return this;
            }
        });
        if (!esNuevo && curso.getIdProfesor() > 0) {
            for (int i = 0; i < profesores.size(); i++) {
                if (profesores.get(i).getId() == curso.getIdProfesor()) {
                    cmbProfesor.setSelectedIndex(i);
                    break;
                }
            }
        }

        String[] estados = {"ACTIVO", "INACTIVO"};
        JComboBox<String> cmbEstado = new JComboBox<>(estados);
        if (curso.getEstado() != null) cmbEstado.setSelectedItem(curso.getEstado());

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        form.add(new JLabel("Codigo:"));      form.add(txtCodigo);
        form.add(new JLabel("Nombre:"));      form.add(txtNombre);
        form.add(new JLabel("Descripcion:")); form.add(txtDescripcion);
        form.add(new JLabel("Creditos:"));    form.add(spnCreditos);
        form.add(new JLabel("Horas:"));       form.add(spnHoras);
        form.add(new JLabel("Capacidad:"));   form.add(spnCapacidad);
        form.add(new JLabel("Profesor:"));    form.add(cmbProfesor);
        form.add(new JLabel("Estado:"));      form.add(cmbEstado);

        int res = JOptionPane.showConfirmDialog(this, form,
            esNuevo ? "Nuevo Curso" : "Editar Curso",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (res != JOptionPane.OK_OPTION) return;

        String codigo = txtCodigo.getText().trim();
        String nombre = txtNombre.getText().trim();
        if (codigo.isEmpty() || nombre.isEmpty()) {
            Utils.showError("Validacion", "Codigo y nombre son obligatorios");
            return;
        }

        Profesor profSeleccionado = (Profesor) cmbProfesor.getSelectedItem();
        curso.setCodigo(codigo);
        curso.setNombre(nombre);
        curso.setDescripcion(txtDescripcion.getText().trim());
        curso.setCreditos((int) spnCreditos.getValue());
        curso.setHoras((int) spnHoras.getValue());
        curso.setCapacidad((int) spnCapacidad.getValue());
        curso.setIdProfesor(profSeleccionado.getId());
        curso.setNombreProfesor(profSeleccionado.getNombreCompleto());
        curso.setEstado((String) cmbEstado.getSelectedItem());

        boolean ok = esNuevo
            ? cursoService.registrarCurso(curso)
            : cursoService.actualizarCurso(curso);

        if (ok) {
            Utils.showInfo("Exito", esNuevo ? "Curso creado exitosamente" : "Curso actualizado");
            cargarDatos();
        } else {
            Utils.showError("Error", "No se pudo " + (esNuevo ? "crear" : "actualizar") + " el curso.\n"
                + "Verifique que el codigo no este duplicado.");
        }
    }

    private String orEmpty(String s) { return s != null ? s : ""; }
}


