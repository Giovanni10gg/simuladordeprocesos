package simulador;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class SwingUI extends JFrame {

    private MemoryManager memory;
    private Scheduler scheduler; 

    private JLabel lblMemoria;
    private JTable tblEjecucion;
    private JTable tblCola;

    private DefaultTableModel modeloEjecucion;
    private DefaultTableModel modeloCola;

    public SwingUI() {
        setTitle("Simulador de Gestión de Procesos en Memoria - Swing");
        setSize(700, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        memory = new MemoryManager(1024);
        scheduler = new Scheduler(memory);

        setLayout(new BorderLayout());

        // Panel superior: Memoria
        JPanel panelMem = new JPanel();
        lblMemoria = new JLabel("Memoria: ");
        panelMem.add(lblMemoria);
        add(panelMem, BorderLayout.NORTH);

        // Panel central: Tablas
        JTabbedPane pestañas = new JTabbedPane();

        modeloEjecucion = new DefaultTableModel(new Object[]{"PID", "Nombre", "Memoria (MB)", "Duración (s)"}, 0);
        tblEjecucion = new JTable(modeloEjecucion);
        pestañas.add("En Ejecución", new JScrollPane(tblEjecucion));

        modeloCola = new DefaultTableModel(new Object[]{"PID", "Nombre", "Memoria (MB)", "Duración (s)"}, 0);
        tblCola = new JTable(modeloCola);
        pestañas.add("En Cola", new JScrollPane(tblCola));

        add(pestañas, BorderLayout.CENTER);

        // Panel inferior: Botones
        JPanel panelBotones = new JPanel();

        JButton btnCrear = new JButton("Crear Proceso");
        btnCrear.addActionListener(e -> crearProceso());
        panelBotones.add(btnCrear);

        JButton btnDemo = new JButton("Cargar Demo");
        btnDemo.addActionListener(e -> cargarDemo());
        panelBotones.add(btnDemo);

        JButton btnActualizar = new JButton("Actualizar Estado");
        btnActualizar.addActionListener(e -> actualizarEstado());
        panelBotones.add(btnActualizar);

        add(panelBotones, BorderLayout.SOUTH);

        // Timer para actualizar automáticamente cada 2 segundos
        new Timer(2000, e -> actualizarEstado()).start();

        actualizarEstado();
    }

    private void crearProceso() {
        try {
            String nombre = JOptionPane.showInputDialog(this, "Nombre del proceso (vacío para auto):");
            String memStr = JOptionPane.showInputDialog(this, "Memoria requerida (MB):");
            String durStr = JOptionPane.showInputDialog(this, "Duración (segundos):");

            int mem = Integer.parseInt(memStr);
            int dur = Integer.parseInt(durStr);

            int pid = scheduler.nextPid();
            OSProcess p = new OSProcess(pid, nombre, mem, dur);
            scheduler.addProcess(p);

            actualizarEstado();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Datos inválidos");
        }
    }

    private void cargarDemo() {
        OSProcess p1 = new OSProcess(scheduler.nextPid(), "Navegador", 300, 6);
        OSProcess p2 = new OSProcess(scheduler.nextPid(), "IDE", 450, 10);
        OSProcess p3 = new OSProcess(scheduler.nextPid(), "Antivirus", 200, 8);
        OSProcess p4 = new OSProcess(scheduler.nextPid(), "Spotify", 150, 5);
        OSProcess p5 = new OSProcess(scheduler.nextPid(), "", 700, 7);
        OSProcess p6 = new OSProcess(scheduler.nextPid(), "VM", 900, 9);

        scheduler.addProcess(p1);
        scheduler.addProcess(p2);
        scheduler.addProcess(p3);
        scheduler.addProcess(p4);
        scheduler.addProcess(p5);
        scheduler.addProcess(p6);

        actualizarEstado();
    }

    private void actualizarEstado() {
        lblMemoria.setText(String.format("RAM total: %d MB | Usada: %d MB | Disponible: %d MB",
                memory.getTotal(), memory.getUsed(), memory.getAvailable()));

        // Actualizar tabla de ejecución
        modeloEjecucion.setRowCount(0);
        List<OSProcess> ejecucion = scheduler.snapshotRunning();
        for (OSProcess p : ejecucion) {
            modeloEjecucion.addRow(new Object[]{p.getPid(), p.getName(), p.getMemoryMb(), p.getDurationSec()});
        }

        // Actualizar tabla de cola
        modeloCola.setRowCount(0);
        List<OSProcess> cola = scheduler.snapshotWaiting();
        for (OSProcess p : cola) {
            modeloCola.addRow(new Object[]{p.getPid(), p.getName(), p.getMemoryMb(), p.getDurationSec()});
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SwingUI().setVisible(true));
    }
}
