public class Barbeiro extends Thread {
    private final Barbearia barbearia;
    private volatile boolean trabalhando = true;
    
    public Barbeiro(Barbearia barbearia) {
        this.barbearia = barbearia;
        this.setName("Barbeiro");
    }
    
    @Override
    public void run() {
        System.out.println("[BARBEIRO] Iniciou trabalho!");
        
        while (trabalhando && !Thread.currentThread().isInterrupted()) {
            try {
                // 1. Chama próximo cliente (ou pega o que já está sendo atendido)
                int clienteId = barbearia.chamarProximoCliente();
                
                System.out.println("[BARBEIRO] Atendendo Cliente " + clienteId);
                
                // 2. Corta o cabelo
                barbearia.cortarCabelo(clienteId);
                
                // 3. Finaliza atendimento
                barbearia.finalizarAtendimento(clienteId);
                
                // Pequena pausa
                Thread.sleep(300);
                
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("[BARBEIRO] Interrompido.");
                break;
            }
        }
        
        System.out.println("[BARBEIRO] Encerrou trabalho.");
    }
    
    public void pararTrabalho() {
        this.trabalhando = false;
        this.interrupt();
    }
}