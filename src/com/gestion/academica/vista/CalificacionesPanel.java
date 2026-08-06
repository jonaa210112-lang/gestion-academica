package com.gestion.academica.vista;

import com.gestion.academica.controlador.CalificacionService;
import com.gestion.academica.controlador.CursoService;
import com.gestion.academica.controlador.EstudianteService;
import com.gestion.academica.controlador.MatriculaService;
import com.gestion.academica.modelo.Calificacion;
import com.gestion.academica.modelo.Curso;
import com.gestion.academica.modelo.Estudiante;
import com.gestion.academica.modelo.Matricula;
import com.gestion.academica.modelo.Usuario;
import com.gestion.academica.util.Utils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutionException;

// Clase CalificacionesPanel

public class CalificacionesPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private CalificacionService calificacionService = new CalificacionService();
    private CursoService        cursoService        = new CursoService();
    private EstudianteService   estudianteService   = new EstudianteService();
    private MatriculaService    matriculaService    = new MatriculaService();
    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private JButton btnRefresh;
    private Usuario usuarioActual;
    private boolean esEstudiante;
    private boolean esProfesor;

    // Constructor de la clase
    public CalificacionesPanel() {
        this(null);
    }

    // Constructor de la clase
    public CalificacionesPanel(Usuario usuarioActual) {
        this.usuarioActual = usuarioActual;
        this.esEstudiante = usuarioActual != null && "ESTUDIANTE".equalsIgnoreCase(usuarioActual.getRol());
        this.esProfesor = usuarioActual != null && "PROFESOR".equalsIgnoreCase(usuarioActual.getRol());
        setLayout(new BorderLayout(5, 5));
        initComponents();
        cargarDatos();
    }

    // Metodo: initComponents
    private void initComponents() {
        JToolBar toolbar = new JToolBar();
        toolbar.setFloatable(false);
        JButton btnNueva    = new JButton("Nueva Calificacion");
        JButton btnEditar   = new JButton("Editar Notas");
        JButton btnEliminar = new JButton("Eliminar");
        btnRefresh = new JButton("Actualizar");
        toolbar.add(btnNueva);
        toolbar.addSeparator();
        toolbar.add(btnEditar);
        toolbar.addSeparator();
        toolbar.add(btnEliminar);
        toolbar.addSeparator();
        toolbar.add(btnRefresh);
        add(toolbar, BorderLayout.NORTH);

        String[] cols = {"ID", "Estudiante", "Curso", "P1", "P2", "P3", "Trabajos", "Participacion", "Examen Final", "Nota Final", "Letra", "Resultado"};
        modeloTabla = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modeloTabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getColumnModel().getColumn(0).setMaxWidth(50);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        JPanel panelInfo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnVerPromedio = new JButton("Ver Promedio del Curso");
        panelInfo.add(btnVerPromedio);
        add(panelInfo, BorderLayout.SOUTH);

        if (esEstudiante) {
            btnNueva.setEnabled(false);
            btnEditar.setEnabled(false);
            btnEliminar.setEnabled(false);
        } else if (esProfesor) {
            btnEliminar.setEnabled(false);
        }

        btnNueva.addActionListener(e -> mostrarFormulario(null));
        btnEditar.addActionListener(e -> {
            int row = tabla.getSelectedRow();
            if (row < 0) { Utils.showError("Error", "Seleccione una calificacion"); return; }
            int id = (int) modeloTabla.getValueAt(row, 0);
            mostrarFormulario(calificacionService.obtenerCalificacion(id));
        });
        btnEliminar.addActionListener(e -> {
            int row = tabla.getSelectedRow();
            if (row < 0) { Utils.showError("Error", "Seleccione una calificacion"); return; }
            if (Utils.showConfirm("Confirmar", "¿Desea eliminar esta calificacion?")) {
                int id = (int) modeloTabla.getValueAt(row, 0);
                if (calificacionService.eliminarCalificacion(id)) {
                    Utils.showInfo("Exito", "Calificacion eliminada");
                    cargarDatos();
                } else {
                    Utils.showError("Error", "No se pudo eliminar la calificacion");
                }
            }
        });
        btnRefresh.addActionListener(e -> cargarDatos());
        btnVerPromedio.addActionListener(e -> mostrarPromediosCurso());
    }

    // Metodo: cargarDatos
    private void cargarDatos() {
        btnRefresh.setEnabled(false);
        modeloTabla.setRowCount(0);

        SwingWorker<List<Calificacion>, Void> worker = new SwingWorker<List<Calificacion>, Void>() {
            @Override
            // Metodo: doInBackground
            protected List<Calificacion> doInBackground() {
                if (esEstudiante && usuarioActual != null) {
                    Estudiante estudiante = estudianteService.buscarPorUsuario(usuarioActual.getUsuario());
                    if (estudiante != null) {
                        return calificacionService.obtenerPorEstudiante(estudiante.getId());
                    }
                }

                if (esProfesor && usuarioActual != null) {
                    List<Curso> cursosAsignados = cursoService.obtenerPorNombreProfesor(usuarioActual.getNombreCompleto());
                    Set<Integer> idsCursos = new HashSet<>();
                    for (Curso c : cursosAsignados) {
                        idsCursos.add(c.getId());
                    }

                    List<Calificacion> todas = calificacionService.obtenerTodas();
                    todas.removeIf(c -> !idsCursos.contains(c.getIdCurso()));
                    return todas;
                }

                return calificacionService.obtenerTodas();
            }

            @Override
            // Metodo: done
            protected void done() {
                try {
                    List<Calificacion> datos = get();
                    if (datos == null) {
                        Utils.showError("Error", "No se recibieron datos de calificaciones.");
                        return;
                    }
                    for (Calificacion c : datos) {
                        modeloTabla.addRow(new Object[]{
                            c.getId(), c.getNombreEstudiante(), c.getNombreCurso(),
                            c.getParcial1(), c.getParcial2(), c.getParcial3(),
                            c.getTrabajos(), c.getParticipacion(), c.getExamenFinal(),
                            String.format("%.2f", c.getNotaFinal()),
                            c.getLetraCalificacion(),
                            c.aprobo() ? "APROBADO" : "REPROBADO"
                        });
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    Utils.showError("Error", "La carga de calificaciones fue interrumpida.");
                } catch (ExecutionException ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    System.err.println("Error al cargar calificaciones: " + causa.getMessage());
                    causa.printStackTrace();
                    Utils.showError("Error", "No se pudo cargar la lista de calificaciones: " + causa.getMessage());
                } catch (Exception ex) {
                    System.err.println("Error inesperado al cargar calificaciones: " + ex.getMessage());
                    ex.printStackTrace();
                    Utils.showError("Error", "No se pudo cargar la lista de calificaciones: " + ex.getMessage());
                } finally {
                    btnRefresh.setEnabled(true);
                }
            }
        };
        worker.execute();
    }

    // Metodo: mostrarFormulario
    private void mostrarFormulario(Calificacion calificacion) {
        boolean esNueva = (calificacion == null);

        if (esNueva) {
            List<Matricula> matriculas = matriculaService.obtenerActivas();
            if (matriculas.isEmpty()) {
                Utils.showError("Error", "No hay matriculas activas para registrar calificaciones.");
                return;
            }

            JComboBox<Matricula> cmbMatricula = new JComboBox<>();
            for (Matricula m : matriculas) cmbMatricula.addItem(m);
            cmbMatricula.setRenderer(new DefaultListCellRenderer() {
                public Component getListCellRendererComponent(JList<?> list, Object value,
                        int index, boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    if (value instanceof Matricula) {
                        Matricula m = (Matricula) value;
                        setText(m.getNombreEstudiante() + " -> " + m.getNombreCurso());
                    }
                    return this;
                }
            });

            JPanel selForm = new JPanel(new GridLayout(1, 2, 5, 5));
            selForm.add(new JLabel("Matricula:")); selForm.add(cmbMatricula);

            int selRes = JOptionPane.showConfirmDialog(this, selForm,
                "Seleccionar Matricula", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (selRes != JOptionPane.OK_OPTION) return;

            Matricula matriculaSeleccionada = (Matricula) cmbMatricula.getSelectedItem();
            calificacion = new Calificacion(
                matriculaSeleccionada.getId(),
                matriculaSeleccionada.getIdEstudiante(),
                matriculaSeleccionada.getNombreEstudiante(),
                matriculaSeleccionada.getIdCurso(),
                matriculaSeleccionada.getNombreCurso()
            );
        }
        JSpinner spnP1   = new JSpinner(new SpinnerNumberModel(calificacion.getParcial1(), 0.0, 10.0, 0.1));
        JSpinner spnP2   = new JSpinner(new SpinnerNumberModel(calificacion.getParcial2(), 0.0, 10.0, 0.1));
        JSpinner spnP3   = new JSpinner(new SpinnerNumberModel(calificacion.getParcial3(), 0.0, 10.0, 0.1));
        JSpinner spnTrab = new JSpinner(new SpinnerNumberModel(calificacion.getTrabajos(), 0.0, 10.0, 0.1));
        JSpinner spnPart = new JSpinner(new SpinnerNumberModel(calificacion.getParticipacion(), 0.0, 10.0, 0.1));
        JSpinner spnExam = new JSpinner(new SpinnerNumberModel(calificacion.getExamenFinal(), 0.0, 10.0, 0.1));
        JLabel lblNotaFinal = new JLabel(String.format("%.2f", calificacion.getNotaFinal()));
        lblNotaFinal.setFont(new Font("Arial", Font.BOLD, 14));
        javax.swing.event.ChangeListener listener = ev -> {
            double p1   = (double) spnP1.getValue();
            double p2   = (double) spnP2.getValue();
            double p3   = (double) spnP3.getValue();
            double trab = (double) spnTrab.getValue();
            double part = (double) spnPart.getValue();
            double exam = (double) spnExam.getValue();
            double promParciales = (p1 + p2 + p3) / 3.0;
            double notaFinalCalc = Math.round(
                (promParciales * 0.30 + trab * 0.20 + part * 0.10 + exam * 0.40) * 100.0) / 100.0;
            lblNotaFinal.setText(String.format("%.2f", notaFinalCalc));
        };
        spnP1.addChangeListener(listener);
        spnP2.addChangeListener(listener);
        spnP3.addChangeListener(listener);
        spnTrab.addChangeListener(listener);
        spnPart.addChangeListener(listener);
        spnExam.addChangeListener(listener);

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        form.add(new JLabel("Estudiante:"));    form.add(new JLabel(calificacion.getNombreEstudiante()));
        form.add(new JLabel("Curso:"));         form.add(new JLabel(calificacion.getNombreCurso()));
        form.add(new JLabel("Parcial 1:"));     form.add(spnP1);
        form.add(new JLabel("Parcial 2:"));     form.add(spnP2);
        form.add(new JLabel("Parcial 3:"));     form.add(spnP3);
        form.add(new JLabel("Trabajos:"));      form.add(spnTrab);
        form.add(new JLabel("Participacion:")); form.add(spnPart);
        form.add(new JLabel("Examen Final:"));  form.add(spnExam);
        form.add(new JLabel("Nota Final:"));    form.add(lblNotaFinal);
        form.add(new JLabel("Ponderacion: Parciales 30%, Trabajos 20%, Participacion 10%, Examen 40%"));
        form.add(new JLabel(""));

        int res = JOptionPane.showConfirmDialog(this, form,
            esNueva ? "Nueva Calificacion" : "Editar Calificacion",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (res != JOptionPane.OK_OPTION) return;

        calificacion.setParcial1((double) spnP1.getValue());
        calificacion.setParcial2((double) spnP2.getValue());
        calificacion.setParcial3((double) spnP3.getValue());
        calificacion.setTrabajos((double) spnTrab.getValue());
        calificacion.setParticipacion((double) spnPart.getValue());
        calificacion.setExamenFinal((double) spnExam.getValue());
        calificacion.calcularNotaFinal();

        boolean ok = esNueva
            ? calificacionService.registrarCalificacion(calificacion)
            : calificacionService.actualizarCalificacion(calificacion);

        if (ok) {
            if (!esNueva) {
                matriculaService.actualizarNotaFinal(calificacion.getIdMatricula(), calificacion.getNotaFinal());
            }
            Utils.showInfo("Exito",
                esNueva ? "Calificacion registrada exitosamente" : "Calificacion actualizada.\n"
                + "Nota final: " + String.format("%.2f", calificacion.getNotaFinal())
                + " (" + calificacion.getLetraCalificacion() + ") - "
                + (calificacion.aprobo() ? "APROBADO" : "REPROBADO"));
            cargarDatos();
        } else {
            Utils.showError("Error", "No se pudo guardar la calificacion");
        }
    }

    // Metodo: mostrarPromediosCurso
    private void mostrarPromediosCurso() {
        List<Calificacion> todas = calificacionService.obtenerTodas();
        if (todas.isEmpty()) {
            Utils.showInfo("Promedios", "No hay calificaciones registradas.");
            return;
        }
        java.util.Map<Integer, String> cursos = new java.util.LinkedHashMap<>();
        for (Calificacion c : todas) {
            cursos.put(c.getIdCurso(), c.getNombreCurso());
        }

        StringBuilder sb = new StringBuilder("Promedios por curso:\n\n");
        for (java.util.Map.Entry<Integer, String> entry : cursos.entrySet()) {
            double promedio = calificacionService.obtenerPromedioGrupo(entry.getKey());
            int aprobados  = calificacionService.obtenerTotalAprobados(entry.getKey());
            int reprobados = calificacionService.obtenerTotalReprobados(entry.getKey());
            sb.append(entry.getValue()).append("\n");
            sb.append("  Promedio del grupo: ").append(String.format("%.2f", promedio)).append("\n");
            sb.append("  Aprobados: ").append(aprobados)
              .append(" | Reprobados: ").append(reprobados).append("\n\n");
        }

        JTextArea area = new JTextArea(sb.toString());
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JOptionPane.showMessageDialog(this, new JScrollPane(area),
            "Promedios por Curso", JOptionPane.INFORMATION_MESSAGE);
    }
}
