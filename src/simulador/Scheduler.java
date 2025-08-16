package simulador;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Scheduler {
    private final MemoryManager memory;
    private final ExecutorService executor;
    private final Queue<OSProcess> waitingQueue;
    private final ConcurrentMap<Integer, OSProcess> running;
    private final AtomicInteger pidCounter;

    public Scheduler(MemoryManager memory) {
        this.memory = memory;
        this.executor = Executors.newCachedThreadPool();
        this.waitingQueue = new LinkedList<>();
        this.running = new ConcurrentHashMap<>();
        this.pidCounter = new AtomicInteger(1);
    }

    public int nextPid() {
        return pidCounter.getAndIncrement();
    }

    public synchronized void addProcess(OSProcess p) {
        if (p.getMemoryMb() > memory.getTotal()) {
            System.out.printf("❌ %s requiere %d MB pero la RAM total es %d MB. Rechazado.%n",
                    p, p.getMemoryMb(), memory.getTotal());
            return;
        }
        waitingQueue.add(p);
        System.out.printf("📝 Encolado %s%n", p);
        tryStart();
    }

    private synchronized void startProcess(OSProcess p) {
        boolean ok = memory.allocate(p.getMemoryMb());
        if (ok) {
            running.put(p.getPid(), p);
            executor.submit(new ProcessTask(p, this, memory));
        }
    }

    public synchronized void tryStart() {
        boolean startedAny = true;
        while (startedAny) {
            startedAny = false;
            Iterator<OSProcess> it = waitingQueue.iterator();
            while (it.hasNext()) {
                OSProcess p = it.next();
                if (p.getMemoryMb() <= memory.getAvailable()) {
                    it.remove();
                    startProcess(p);
                    startedAny = true;
                }
            }
        }
    }

    public void onProcessFinished(OSProcess p) {
        memory.free(p.getMemoryMb());
        running.remove(p.getPid());
        System.out.printf("✅ Finalizó %s. Mem libre ahora: %d MB%n",
                p, memory.getAvailable());
        synchronized (this) {
            tryStart();
        }
    }

    public synchronized List<OSProcess> snapshotWaiting() {
        return new ArrayList<>(waitingQueue);
    }

    public List<OSProcess> snapshotRunning() {
        return new ArrayList<>(running.values());
    }

    public void shutdown() {
        executor.shutdownNow();
    }
}
