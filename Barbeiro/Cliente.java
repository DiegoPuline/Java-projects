public class Cliente extends Thread {
    private final Barbearia barbearia;
    private final int id;
    private boolean atendido = false;
    
    public Cliente(Barbearia barbearia, int id) {
        this.barbearia = barbearia;
        this.id = id;
        this.setName("Cliente-" + id);
    }
    
    @Override
    public void run() {
        try {
            System.out.println("[CLIENTE-" + id + "] Chegando...");
            
            // Tenta entrar e ser atendido
            atendido = barbearia.clienteChegou(id);
            
            if (atendido) {
                // Simula tempo que o cliente fica sentado durante o corte
                Thread.sleep(2500);
                
                // Sai da barbearia
                barbearia.clienteSai(id);
                System.out.println("[CLIENTE-" + id + "] Atendimento completo!");
            } else {
                System.out.println("[CLIENTE-" + id + "] Não conseguiu vaga.");
            }
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("[CLIENTE-" + id + "] Interrompido.");
        }
    }
    
    public int getIdCliente() {
        return id;
    }
    
    public boolean foiAtendido() {
        return atendido;
    }
}