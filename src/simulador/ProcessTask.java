package simulador;

public class ProcessTask implements Runnable {
    private final OSProcess process;
    private final Scheduler scheduler;
    private final MemoryManager memory;

    public ProcessTask(OSProcess process, Scheduler scheduler, MemoryManager memory) {
        this.process = process;
        this.scheduler = scheduler;
        this.memory = memory;
    }

    @Override
    public void run() {
        System.out.printf("▶️  Iniciando %s. Mem usada: %d/%d MB%n",
                process, memory.getUsed(), memory.getTotal());
        try {
            Thread.sleep(process.getDurationSec() * 1000L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.printf("⛔ Proceso interrumpido: %s%n", process);
        } finally {
            scheduler.onProcessFinished(process);
        }
    }
}
