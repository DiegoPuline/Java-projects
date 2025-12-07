import java.util.*;

class Garcom implements Runnable {
    private final int id;
    private final int capacidade;
    private final Bartender bartender;
    private final List<Cliente> pedidos = new ArrayList<>();
    private final Object lock = new Object();
    private boolean ocupado = false;
    private long inicioEspera;
    private int ultimaRodadaProcessada = 0;

    public Garcom(int id, int capacidade, Bartender bartender) {
        this.id = id;
        this.capacidade = capacidade;
        this.bartender = bartender;
    }

    public void fazerPedido(Cliente cliente) throws InterruptedException {
        if (!Bar.isBarAberto()) return;
        
        synchronized (lock) {
            while (ocupado) {
                lock.wait(100);
            }

            if (pedidos.size() < capacidade) {
                pedidos.add(cliente);
                System.out.println("[Garçom " + id + "] recebeu pedido #" + 
                                 cliente.getNumeroPedidoAtual() + 
                                 " do Cliente " + cliente.getIdCliente() + 
                                 " (" + pedidos.size() + "/" + capacidade + ")");
                
                if (pedidos.size() == capacidade) {
                    lock.notifyAll();
                }
            }
        }
    }

    private boolean deveIrParaCopa() {
        synchronized (lock) {
            if (!Bar.isBarAberto()) return true;
            
            if (pedidos.size() == capacidade) {
                return true;
            }
            
            if (pedidos.size() > 0) {
                long tempoAtual = System.currentTimeMillis();
                long tempoEsperado = 4000;
                
                if ((tempoAtual - inicioEspera) > tempoEsperado) {
                    return true;
                }
            }
            
            return false;
        }
    }

    @Override
    public void run() {
        System.out.println("[Garçom " + id + "] iniciando trabalho");
        
        try {
            while (Bar.isBarAberto()) {
                int rodadaAtual = Bar.getRodadaAtual();
                
                if (rodadaAtual > ultimaRodadaProcessada) {
                    ultimaRodadaProcessada = rodadaAtual;
                    
                    System.out.println("\n[Garçom " + id + "] RODADA " + rodadaAtual);
                    
                    synchronized (lock) {
                        pedidos.clear();
                        inicioEspera = System.currentTimeMillis();
                    }
                    
                    synchronized (lock) {
                        while (!deveIrParaCopa()) {
                            lock.wait(500);
                        }
                        
                        ocupado = true;
                    }
                    
                    if (!Bar.isBarAberto()) break;
                    
                    if (pedidos.isEmpty()) {
                        System.out.println("[Garçom " + id + "] sem pedidos nesta rodada");
                        synchronized (lock) {
                            ocupado = false;
                        }
                        continue;
                    }
                    
                    List<Cliente> copiaPedidos = new ArrayList<>(pedidos);
                    
                    System.out.println("[Garçom " + id + "] indo à copa com " + 
                                     copiaPedidos.size() + " pedidos");
                    
                    bartender.atenderPedidos(copiaPedidos, id);
                    
                    int tempoPreparo = 600 * copiaPedidos.size();
                    Thread.sleep(tempoPreparo);
                    
                    System.out.println("[Garçom " + id + "] retornando da copa");
                    
                    for (Cliente cliente : copiaPedidos) {
                        if (!Bar.isBarAberto()) break;
                        
                        Thread.sleep(200);
                        cliente.receberPedido();
                        System.out.println("[Garçom " + id + "] entregou pedido ao Cliente " + 
                                         cliente.getIdCliente());
                    }
                    
                    System.out.println("[Garçom " + id + "] concluiu Rodada " + rodadaAtual);
                    
                    synchronized (lock) {
                        ocupado = false;
                        lock.notifyAll();
                    }
                }
                
                Thread.sleep(300);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        System.out.println("[Garçom " + id + "] finalizou trabalho");
    }
}