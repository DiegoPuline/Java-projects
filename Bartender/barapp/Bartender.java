import java.util.*;
import java.util.concurrent.*;

class Bartender implements Runnable {
    private final BlockingQueue<Pedido> filaPedidos = new LinkedBlockingQueue<>();
    private boolean ativo = true;
    private final Random random = new Random();

    public void atenderPedidos(List<Cliente> clientes, int idGarcom) throws InterruptedException {
        Pedido pedido = new Pedido(idGarcom, clientes);
        filaPedidos.put(pedido);
        System.out.println("[Bartender] Garçom " + idGarcom + " chegou à copa com " + 
                         clientes.size() + " pedidos");
    }

    @Override
    public void run() {
        System.out.println("[Bartender] iniciando trabalho na copa");
        
        try {
            while (ativo || !filaPedidos.isEmpty()) {
                Pedido pedido = filaPedidos.poll(1, TimeUnit.SECONDS);
                
                if (pedido == null) continue;
                
                if (pedido.getIdGarcom() == -1) break;
                
                System.out.println("[Bartender] atendendo Garçom " + pedido.getIdGarcom());
                
                for (int i = 0; i < pedido.getQuantidade(); i++) {
                    Thread.sleep(500 + random.nextInt(500));
                    System.out.println("[Bartender] preparando pedido " + (i+1) + 
                                     "/" + pedido.getQuantidade() + " para Garçom " + 
                                     pedido.getIdGarcom());
                }
                
                System.out.println("[Bartender] terminou pedidos do Garçom " + 
                                 pedido.getIdGarcom());
                
                pedido.marcarPronto();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        System.out.println("[Bartender] finalizando trabalho");
    }

    public void finalizar() {
        ativo = false;
        try {
            filaPedidos.put(new Pedido(-1, new ArrayList<>()));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}