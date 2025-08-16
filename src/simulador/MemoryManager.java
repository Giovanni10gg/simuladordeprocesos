package simulador;

public class MemoryManager {
    private final int totalMb;
    private int usedMb;

    public MemoryManager(int totalMb) {
        this.totalMb = totalMb;
        this.usedMb = 0;
    }

    public synchronized boolean allocate(int mb) {
        if (mb < 0) return false;
        if (usedMb + mb <= totalMb) {
            usedMb += mb;
            return true;
        }
        return false;
    }

    public synchronized void free(int mb) {
        usedMb -= mb;
        if (usedMb < 0) usedMb = 0;
    }

    public synchronized int getUsed() { return usedMb; }
    public int getTotal() { return totalMb; }
    public synchronized int getAvailable() { return totalMb - usedMb; }
}
