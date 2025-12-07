import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        final int TOTAL_CADEIRAS_ESPERA = 3;
        final int TOTAL_CLIENTES = 10;
        
        System.out.println("========================================");
        System.out.println("  BARBEIRO DORMINHOCO - SIMULAÇÃO");
        System.out.println("========================================");
        System.out.println("Cadeiras: " + TOTAL_CADEIRAS_ESPERA);
        System.out.println("Clientes: " + TOTAL_CLIENTES);
        System.out.println("========================================\n");
        
        Barbearia barbearia = new Barbearia(TOTAL_CADEIRAS_ESPERA);
        Barbeiro barbeiro = new Barbeiro(barbearia);
        
        // Inicia barbeiro primeiro
        barbeiro.start();
        Thread.sleep(1000); // Dá tempo do barbeiro dormir
        
        List<Cliente> clientes = new ArrayList<>();
        Random random = new Random();
        
        System.out.println("\n--- INICIANDO CHEGADA DE CLIENTES ---\n");
        
        // Cria clientes
        for (int i = 1; i <= TOTAL_CLIENTES; i++) {
            Cliente cliente = new Cliente(barbearia, i);
            clientes.add(cliente);
        }
        
        // Inicia clientes com delay
        for (Cliente cliente : clientes) {
            cliente.start();
            Thread.sleep(random.nextInt(1500) + 500);
        }
        
        System.out.println("\n--- AGUARDANDO ATENDIMENTOS ---\n");
        
        // Aguarda todos os clientes terminarem
        for (Cliente cliente : clientes) {
            try {
                cliente.join(5000); // Timeout de 5 segundos por cliente
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        
        System.out.println("\n--- FINALIZANDO ---\n");
        
        // Aguarda um pouco mais para garantir
        Thread.sleep(3000);
        
        // Para o barbeiro
        barbeiro.pararTrabalho();
        barbeiro.join(2000);
        
        // Estatísticas
        int atendidos = 0;
        for (Cliente cliente : clientes) {
            if (cliente.foiAtendido()) {
                atendidos++;
            }
        }
        
        System.out.println("\n========================================");
        System.out.println("           ESTATÍSTICAS");
        System.out.println("========================================");
        System.out.println("Total de clientes: " + TOTAL_CLIENTES);
        System.out.println("Atendidos: " + atendidos);
        System.out.println("Não atendidos: " + (TOTAL_CLIENTES - atendidos));
        System.out.println("========================================\n");
    }
}