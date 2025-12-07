import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.Lock;
import java.util.Random;

public class Filosofo extends Thread {
    private int id;
    private Lock palitoEsquerda;
    private Lock palitoDireita;
    private Semaphore limite;
    private final int TOTAL_REFEICOES = 3;
    private Random random = new Random();

    public Filosofo(int id, Lock palitoEsquerda, Lock palitoDireita, Semaphore limite) {
        this.id = id;
        this.palitoEsquerda = palitoEsquerda;
        this.palitoDireita = palitoDireita;
        this.limite = limite;
    }

    @Override
    public void run() {
        try {
            for (int refeicao = 1; refeicao <= TOTAL_REFEICOES; refeicao++) {
                boolean comeu = false;
                
                while (!comeu) {
                    // Delay randômico antes de tentar
                    int delayAntes = random.nextInt(1000) + 500;
                    Thread.sleep(delayAntes);
                    
                    log("Tentando comer (refeicao " + refeicao + "/3)");
                    
                    // TENTA COMER
                    boolean conseguiu = tentarComer();
                    
                    if (conseguiu) {
                        comeu = true;
                        log("Comeu refeicao " + refeicao + "/3");
                    } else {
                        log("Nao conseguiu comer - vai meditar");
                        
                        // Delay randômico de meditação
                        int delayMeditacao = random.nextInt(1500) + 500;
                        Thread.sleep(delayMeditacao);
                    }
                }
                
                // Delay randômico entre refeições
                if (refeicao < TOTAL_REFEICOES) {
                    int delayEntreRefeicoes = random.nextInt(2000) + 1000;
                    Thread.sleep(delayEntreRefeicoes);
                }
            }
            
            log("========================================");
            log("TERMINOU todas as refeicoes");
            log("========================================");
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private boolean tentarComer() throws InterruptedException {
        // Tenta obter permissao para tentar pegar os hashis
        if (!limite.tryAcquire()) {
            log("[SEMAFORO] Muitos filosofos tentando - precisa esperar");
            return false;
        }
        
        boolean pegouEsquerda = false;
        boolean pegouDireita = false;
        int palitoDireitaId = (id + 1) % Mesa.NUM_FILOSOFOS;
        
        try {
            // Pequeno delay antes de tentar primeiro palito
            Thread.sleep(random.nextInt(200) + 100);
            
            // Tenta pegar o primeiro hashi (esquerdo)
            log("Tentando pegar palito esquerdo (P" + id + ")...");
            
            pegouEsquerda = palitoEsquerda.tryLock();
            
            if (!pegouEsquerda) {
                log("Palito esquerdo (P" + id + ") OCUPADO");
                return false;
            }
            
            log("Palito esquerdo (P" + id + ") CONSEGUIU");
            
            // Pequeno delay entre tentar primeiro e segundo palito
            Thread.sleep(random.nextInt(200) + 100);
            
            // Tenta pegar o segundo hashi (direito)
            log("Tentando pegar palito direito (P" + palitoDireitaId + ")...");
            
            pegouDireita = palitoDireita.tryLock();
            
            if (!pegouDireita) {
                log("Palito direito (P" + palitoDireitaId + ") OCUPADO");
                log("Liberando palito esquerdo (P" + id + ")");
                return false;
            }
            
            log("Palito direito (P" + palitoDireitaId + ") CONSEGUIU");
            log("Tem ambos os palitos - COMECANDO A COMER");
            
            // Delay randômico para comer
            int tempoComer = random.nextInt(1200) + 800;
            Thread.sleep(tempoComer);
            
            return true;
            
        } finally {
            // Pequeno delay antes de liberar recursos
            Thread.sleep(random.nextInt(100) + 50);
            
            // Libera os hashis se os pegou
            if (pegouDireita) {
                palitoDireita.unlock();
                log("Liberou palito direito (P" + palitoDireitaId + ")");
            }
            
            if (pegouEsquerda) {
                palitoEsquerda.unlock();
                log("Liberou palito esquerdo (P" + id + ")");
            }
            
            // Libera a permissao
            limite.release();
        }
    }
    
    private void log(String mensagem) {
        System.out.printf("[Filosofo %02d] %s\n", id, mensagem);
    }
}