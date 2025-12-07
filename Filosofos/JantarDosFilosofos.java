import java.util.Random;

public class JantarDosFilosofos {
    private static Random random = new Random();
    
    public static void main(String[] args) throws InterruptedException {
        // Cria a mesa
        Mesa mesa = new Mesa();
        
        // Cria os filosofos
        Filosofo[] filosofos = new Filosofo[Mesa.NUM_FILOSOFOS];
        for (int i = 0; i < Mesa.NUM_FILOSOFOS; i++) {
            filosofos[i] = new Filosofo(
                i, 
                mesa.getHashiEsquerdo(i), 
                mesa.getHashiDireito(i), 
                mesa.getLimite()
            );
        }
        
        System.out.println("Iniciando os filosofos com delays aleatorios...\n");
        Thread.sleep(1000);
        
        // Inicia todos os filosofos com delays randômicos
        for (Filosofo filosofo : filosofos) {
            filosofo.start();
            
            // Delay randômico entre início de cada filósofo
            int delayInicio = random.nextInt(1500) + 500;
            Thread.sleep(delayInicio);
        }
        
        // Aguarda todos terminarem
        for (Filosofo filosofo : filosofos) {
            filosofo.join();
        }
        
        System.out.println("\n========================================");
        System.out.println("TODOS OS FILOSOFOS TERMINARAM");
        System.out.println("========================================");
    }
}