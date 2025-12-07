import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Mesa {
    public static final int NUM_FILOSOFOS = 5;
    
    private Lock[] hashis;
    private Semaphore limite;

    public Mesa() {
        this.hashis = new ReentrantLock[NUM_FILOSOFOS];
        this.limite = new Semaphore(NUM_FILOSOFOS - 1);
        
        for (int i = 0; i < NUM_FILOSOFOS; i++) {
            hashis[i] = new ReentrantLock();
        }
        
        System.out.println("========================================");
        System.out.println("JANTAR DOS FILOSOFOS INICIADO");
        System.out.println("5 filosofos, cada um come 3 vezes");
        System.out.println("========================================\n");
    }

    public Lock getHashiEsquerdo(int filosofoId) {
        return hashis[filosofoId];
    }

    public Lock getHashiDireito(int filosofoId) {
        return hashis[(filosofoId + 1) % NUM_FILOSOFOS];
    }

    public Semaphore getLimite() {
        return limite;
    }
}