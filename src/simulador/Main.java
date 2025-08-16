package simulador;

import java.util.List;
import java.util.Scanner;

public class Main {
    private static final int RAM_TOTAL_MB = 1024;

    public static void main(String[] args) {
        MemoryManager memory = new MemoryManager(RAM_TOTAL_MB);
        Scheduler scheduler = new Scheduler(memory);
        Scanner sc = new Scanner(System.in);

        System.out.println("=== Simulador de Gestión de Procesos en Memoria (1 GB) ===");
        boolean running = true;

        while (running) {
            System.out.println("\nMenú:");
            System.out.println(" 1) Crear proceso");
            System.out.println(" 2) Ver estado de memoria y procesos");
            System.out.println(" 3) Cargar demo (varios procesos)");
            System.out.println(" 4) Salir");
            System.out.print("Elige opción: ");

            String opt = sc.nextLine().trim();
            switch (opt) {
                case "1":
                    crearProcesoInteractivo(sc, scheduler);
                    break;
                case "2":
                    mostrarEstado(memory, scheduler);
                    break;
                case "3":
                    cargarDemo(scheduler);
                    break;
                case "4":
                    running = false;
                    break;
                default:
                    System.out.println("Opción no válida.");
            }
        }

        System.out.println("Cerrando simulador...");
        scheduler.shutdown();
        sc.close();
        System.out.println("Listo. ¡Hasta luego!");
    }

    private static void crearProcesoInteractivo(Scanner sc, Scheduler scheduler) {
        try {
            System.out.print("Nombre del proceso (deja vacío para auto-generar): ");
            String nombre = sc.nextLine();

            System.out.print("Memoria requerida (MB): ");
            int mem = Integer.parseInt(sc.nextLine().trim());
            if (mem <= 0) {
                System.out.println("La memoria debe ser > 0.");
                return;
            }

            System.out.print("Duración (segundos): ");
            int dur = Integer.parseInt(sc.nextLine().trim());
            if (dur <= 0) {
                System.out.println("La duración debe ser > 0.");
                return;
            }

            int pid = scheduler.nextPid();
            OSProcess p = new OSProcess(pid, nombre, mem, dur);
            scheduler.addProcess(p);
        } catch (NumberFormatException e) {
            System.out.println("Entrada inválida. Intenta de nuevo.");
        }
    }

    private static void mostrarEstado(MemoryManager memory, Scheduler scheduler) {
        System.out.printf("%n--- ESTADO --- %n");
        System.out.printf("RAM total: %d MB | Usada: %d MB | Disponible: %d MB%n",
                memory.getTotal(), memory.getUsed(), memory.getAvailable());

        List<OSProcess> enEjecucion = scheduler.snapshotRunning();
        List<OSProcess> enCola = scheduler.snapshotWaiting();

        System.out.println("\nProcesos en ejecución (" + enEjecucion.size() + "):");
        if (enEjecucion.isEmpty()) {
            System.out.println("  (ninguno)");
        } else {
            enEjecucion.forEach(p -> System.out.println("  " + p));
        }

        System.out.println("\nProcesos en cola (" + enCola.size() + "):");
        if (enCola.isEmpty()) {
            System.out.println("  (ninguno)");
        } else {
            enCola.forEach(p -> System.out.println("  " + p));
        }
        System.out.println("---------------");
    }

    private static void cargarDemo(Scheduler scheduler) {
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
    }
}
