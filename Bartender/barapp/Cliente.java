import java.util.*;

class Cliente implements Runnable {
    private final int id;
    private final Garcom garcom;
    private final Random random = new Random();
    private int totalPedidosFeitos = 0;
    private int pedidoAtual = 0;
    private int ultimaRodadaProcessada = 0;

    // CONSTRUTOR CORRETO: recebe (int id, Garcom garcom)
    public Cliente(int id, Garcom garcom) {
        this.id = id;
        this.garcom = garcom;
    }

    @Override
    public void run() {
        System.out.println("[Cliente " + id + "] chegou ao bar");
        
        try {
            while (Bar.isBarAberto()) {
                int rodadaAtual = Bar.getRodadaAtual();
                
                if (rodadaAtual > ultimaRodadaProcessada) {
                    ultimaRodadaProcessada = rodadaAtual;
                    
                    Thread.sleep(random.nextInt(2000) + 500);
                    
                    int numPedidos = random.nextInt(2) + 1;
                    
                    for (int i = 0; i < numPedidos; i++) {
                        if (!Bar.isBarAberto()) break;
                        
                        totalPedidosFeitos++;
                        pedidoAtual = totalPedidosFeitos;
                        
                        System.out.println("[Cliente " + id + "] pedido #" + 
                                         pedidoAtual + " (Rodada " + rodadaAtual + ")");
                        garcom.fazerPedido(this);
                        
                        if (i < numPedidos - 1) {
                            Thread.sleep(random.nextInt(500) + 200);
                        }
                    }
                }
                
                Thread.sleep(300);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        System.out.println("[Cliente " + id + "] saiu do bar");
    }

    public void receberPedido() {
        System.out.println("[Cliente " + id + "] recebeu pedido #" + pedidoAtual);
        
        try {
            int tempoConsumo = random.nextInt(1000) + 500;
            Thread.sleep(tempoConsumo);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public int getIdCliente() {
        return id;
    }
    
    public int getNumeroPedidoAtual() {
        return pedidoAtual;
    }
}