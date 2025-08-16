package simulador;

public class OSProcess {
    private final int pid;
    private final String name;
    private final int memoryMb;
    private final int durationSec;

    public OSProcess(int pid, String name, int memoryMb, int durationSec) {
        this.pid = pid;
        this.name = (name == null || name.trim().isEmpty()) ? ("Proceso-" + pid) : name.trim();
        this.memoryMb = memoryMb;
        this.durationSec = durationSec;
    }

    public int getPid() { return pid; }
    public String getName() { return name; }
    public int getMemoryMb() { return memoryMb; }
    public int getDurationSec() { return durationSec; }

    @Override
    public String toString() {
        return String.format("[PID=%d | %s | %d MB | %d s]", pid, name, memoryMb, durationSec);
    }
}
