package com.gestion.academica.vista;

import com.gestion.academica.controlador.CursoService;
import com.gestion.academica.controlador.EstudianteService;
import com.gestion.academica.controlador.MatriculaService;
import com.gestion.academica.modelo.Curso;
import com.gestion.academica.modelo.Estudiante;
import com.gestion.academica.modelo.Matricula;
import com.gestion.academica.modelo.Usuario;
import com.gestion.academica.util.Utils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


// Clase MatriculasPanel

public class MatriculasPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private MatriculaService  matriculaService  = new MatriculaService();
    private EstudianteService estudianteService = new EstudianteService();
    private CursoService      cursoService      = new CursoService();
    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private JButton btnRefresh;
    private Usuario usuarioActual;
    private boolean soloLectura;

    // Constructor de la clase
    public MatriculasPanel() {
        this(null);
    }

    // Constructor de la clase
    public MatriculasPanel(Usuario usuarioActual) {
        this.usuarioActual = usuarioActual;
        this.soloLectura = usuarioActual != null && !"ADMIN".equalsIgnoreCase(usuarioActual.getRol());
        setLayout(new BorderLayout(5, 5));
        initComponents();
        cargarDatos();
    }

    // Metodo: initComponents
    private void initComponents() {
        JToolBar toolbar = new JToolBar();
        toolbar.setFloatable(false);
        JButton btnNueva    = new JButton("Nueva Matricula");
        JButton btnRetirar  = new JButton("Retirar");
        JButton btnCompletar= new JButton("Completar");
        JButton btnEliminar = new JButton("Eliminar");
        btnRefresh = new JButton("Actualizar");
        toolbar.add(btnNueva);
        toolbar.addSeparator();
        toolbar.add(btnRetirar);
        toolbar.addSeparator();
        toolbar.add(btnCompletar);
        toolbar.addSeparator();
        toolbar.add(btnEliminar);
        toolbar.addSeparator();
        toolbar.add(btnRefresh);
        add(toolbar, BorderLayout.NORTH);

        String[] cols = {"ID", "Estudiante", "Curso", "Fecha Matricula", "Estado", "Nota Final", "Resultado"};
        modeloTabla = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modeloTabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getColumnModel().getColumn(0).setMaxWidth(50);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        if (soloLectura) {
            btnNueva.setEnabled(false);
            btnRetirar.setEnabled(false);
            btnCompletar.setEnabled(false);
            btnEliminar.setEnabled(false);
        }

        btnNueva.addActionListener(e -> mostrarFormularioMatricula());
        btnRetirar.addActionListener(e -> {
            int row = tabla.getSelectedRow();
            if (row < 0) { Utils.showError("Error", "Seleccione una matricula"); return; }
            String estado = (String) modeloTabla.getValueAt(row, 4);
            if (!"ACTIVA".equals(estado)) {
                Utils.showError("Error", "Solo se pueden retirar matriculas ACTIVAS");
                return;
            }
            if (Utils.showConfirm("Confirmar", "Desea retirar al estudiante del curso?")) {
                int id = (int) modeloTabla.getValueAt(row, 0);
                Matricula m = matriculaService.obtenerMatricula(id);
                if (matriculaService.retirarEstudiante(id)) {
                    cursoService.decrementarMatriculas(m.getIdCurso());
                    Utils.showInfo("Exito", "Estudiante retirado del curso");
                    cargarDatos();
                } else {
                    Utils.showError("Error", "No se pudo retirar al estudiante");
                }
            }
        });
        btnCompletar.addActionListener(e -> {
            int row = tabla.getSelectedRow();
            if (row < 0) { Utils.showError("Error", "Seleccione una matricula"); return; }
            String estado = (String) modeloTabla.getValueAt(row, 4);
            if (!"ACTIVA".equals(estado)) {
                Utils.showError("Error", "Solo se pueden completar matriculas ACTIVAS");
                return;
            }
            int id = (int) modeloTabla.getValueAt(row, 0);
            if (matriculaService.completarMatricula(id)) {
                Utils.showInfo("Exito", "Matricula marcada como completada");
                cargarDatos();
            } else {
                Utils.showError("Error", "No se pudo completar la matricula");
            }
        });
        btnEliminar.addActionListener(e -> {
            int row = tabla.getSelectedRow();
            if (row < 0) { Utils.showError("Error", "Seleccione una matricula"); return; }
            if (Utils.showConfirm("Confirmar", "¿Desea eliminar esta matricula?")) {
                int id = (int) modeloTabla.getValueAt(row, 0);
                if (matriculaService.eliminarMatricula(id)) {
                    Utils.showInfo("Exito", "Matricula eliminada");
                    cargarDatos();
                } else {
                    Utils.showError("Error", "No se pudo eliminar la matricula");
                }
            }
        });
        btnRefresh.addActionListener(e -> cargarDatos());
    }

    // Metodo: cargarDatos
    private void cargarDatos() {
        btnRefresh.setEnabled(false);
        modeloTabla.setRowCount(0);

        SwingWorker<List<Matricula>, Void> worker = new SwingWorker<List<Matricula>, Void>() {
            @Override
            // Metodo: doInBackground
            protected List<Matricula> doInBackground() {
                if (usuarioActual != null && "ESTUDIANTE".equalsIgnoreCase(usuarioActual.getRol())) {
                    Estudiante estudiante = estudianteService.buscarPorUsuario(usuarioActual.getUsuario());
                    if (estudiante != null) {
                        return matriculaService.obtenerPorEstudiante(estudiante.getId());
                    }
                }

                if (usuarioActual != null && "PROFESOR".equalsIgnoreCase(usuarioActual.getRol())) {
                    List<Curso> cursosAsignados = cursoService.obtenerPorNombreProfesor(usuarioActual.getNombreCompleto());
                    Set<Integer> idsCursos = new HashSet<>();
                    for (Curso c : cursosAsignados) {
                        idsCursos.add(c.getId());
                    }

                    List<Matricula> todas = matriculaService.obtenerTodas();
                    todas.removeIf(m -> !idsCursos.contains(m.getIdCurso()));
                    return todas;
                }

                return matriculaService.obtenerTodas();
            }

            @Override
            // Metodo: done
            protected void done() {
                try {
                    for (Matricula m : get()) {
                        modeloTabla.addRow(new Object[]{
                            m.getId(), m.getNombreEstudiante(), m.getNombreCurso(),
                            m.getFechaMatricula(), m.getEstado(),
                            String.format("%.2f", m.getNotaFinal()),
                            m.getResultado()
                        });
                    }
                } catch (Exception ex) {
                    Utils.showError("Error", "No se pudo cargar la lista de matriculas.");
                } finally {
                    btnRefresh.setEnabled(true);
                }
            }
        };
        worker.execute();
    }

    // Metodo: mostrarFormularioMatricula
    private void mostrarFormularioMatricula() {
        List<Estudiante> estudiantes = estudianteService.obtenerTodos();
        List<Curso> cursos = cursoService.obtenerTodos();

        if (estudiantes.isEmpty()) {
            Utils.showError("Error", "No hay estudiantes registrados.");
            return;
        }
        if (cursos.isEmpty()) {
            Utils.showError("Error", "No hay cursos registrados.");
            return;
        }

        JComboBox<Estudiante> cmbEstudiante = new JComboBox<>();
        for (Estudiante est : estudiantes) cmbEstudiante.addItem(est);
        cmbEstudiante.setRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Estudiante) {
                    Estudiante e = (Estudiante) value;
                    setText(e.getNombreCompleto() + " (" + e.getMatricula() + ")");
                }
                return this;
            }
        });

        JComboBox<Curso> cmbCurso = new JComboBox<>();
        for (Curso c : cursos) cmbCurso.addItem(c);
        cmbCurso.setRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Curso) {
                    Curso c = (Curso) value;
                    setText(c.getCodigo() + " - " + c.getNombre()
                        + " [Cupos: " + c.getCuposDisponibles() + "]");
                }
                return this;
            }
        });

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        form.add(new JLabel("Estudiante:")); form.add(cmbEstudiante);
        form.add(new JLabel("Curso:"));      form.add(cmbCurso);

        int res = JOptionPane.showConfirmDialog(this, form,
            "Nueva Matricula", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (res != JOptionPane.OK_OPTION) return;

        Estudiante estudianteSeleccionado = (Estudiante) cmbEstudiante.getSelectedItem();
        Curso cursoSeleccionado = (Curso) cmbCurso.getSelectedItem();

        if (estudianteSeleccionado == null || cursoSeleccionado == null) {
            Utils.showError("Validacion", "Debe seleccionar un estudiante y un curso");
            return;
        }
        if (!cursoService.tieneCupos(cursoSeleccionado.getId())) {
            Utils.showError("Sin cupos",
                "El curso '" + cursoSeleccionado.getNombre() + "' no tiene cupos disponibles.");
            return;
        }
        Matricula matricula = new Matricula(
            estudianteSeleccionado.getId(),
            estudianteSeleccionado.getNombreCompleto(),
            cursoSeleccionado.getId(),
            cursoSeleccionado.getNombre(),
            LocalDate.now().toString()
        );
        if (matriculaService.registrarMatricula(matricula)) {
            cursoService.incrementarMatriculas(cursoSeleccionado.getId());
            Utils.showInfo("Exito", "Matricula registrada exitosamente");
            cargarDatos();
        } else {
            Utils.showError("Error",
                "No se pudo registrar la matricula.\n"
                + "Es posible que el estudiante ya este matriculado en este curso.");
        }
    }
}


