import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Barbearia {
    private final int totalCadeirasEspera;
    private final Queue<Integer> filaEspera = new LinkedList<>();
    private Integer clienteSendoAtendido = null;
    private boolean barbeiroDormindo = true;
    
    private final Lock lock = new ReentrantLock();
    private final Condition barbeiroCond = lock.newCondition();
    private final Condition clienteCond = lock.newCondition();
    
    public Barbearia(int totalCadeirasEspera) {
        this.totalCadeirasEspera = totalCadeirasEspera;
    }
    
    public boolean clienteChegou(int clienteId) {
        lock.lock();
        try {
            // Verifica se há espaço na fila de espera
            if (filaEspera.size() >= totalCadeirasEspera) {
                System.out.println("[CHEGADA] Cliente " + clienteId + " foi embora. Fila cheia: " + 
                                 filaEspera.size() + "/" + totalCadeirasEspera);
                return false;
            }
            
            // Entra na fila de espera
            filaEspera.offer(clienteId);
            System.out.println("[CHEGADA] Cliente " + clienteId + " entrou na fila. " + 
                             filaEspera.size() + "/" + totalCadeirasEspera + " na espera.");
            
            // Acorda barbeiro se estiver dormindo
            if (barbeiroDormindo) {
                System.out.println("[BARBEIRO] Cliente " + clienteId + " acordou o barbeiro.");
                barbeiroDormindo = false;
                barbeiroCond.signal();
            }
            
            // Aguarda ser o próximo cliente a ser atendido
            // Usamos um loop para evitar spurious wakeups
            while (true) {
                // Verifica se é o próximo da fila E se o barbeiro está livre
                if (!filaEspera.isEmpty() && filaEspera.peek() == clienteId && clienteSendoAtendido == null) {
                    // É sua vez! Sai da fila e vai para atendimento
                    filaEspera.poll();
                    clienteSendoAtendido = clienteId;
                    System.out.println("[ATENDIMENTO] Cliente " + clienteId + " sentou na cadeira do barbeiro. " + 
                                     filaEspera.size() + " na fila.");
                    return true;
                }
                
                // Se não é sua vez, espera
                clienteCond.await();
            }
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            // Remove da fila se estava nela
            filaEspera.remove(clienteId);
            return false;
        } finally {
            lock.unlock();
        }
    }
    
    public int chamarProximoCliente() throws InterruptedException {
        lock.lock();
        try {
            // Se não há clientes na fila, dorme
            while (filaEspera.isEmpty() && clienteSendoAtendido == null) {
                System.out.println("[BARBEIRO] Nenhum cliente. Indo dormir... Zzz");
                barbeiroDormindo = true;
                barbeiroCond.await();
                System.out.println("[BARBEIRO] Acordou!");
            }
            
            // Se já tem cliente sendo atendido, retorna ele
            if (clienteSendoAtendido != null) {
                return clienteSendoAtendido;
            }
            
            // Se chegou aqui, precisa pegar próximo da fila
            // Mas primeiro avisa todos os clientes para verificarem se são o próximo
            clienteCond.signalAll();
            
            // Aguarda um cliente sentar na cadeira
            while (clienteSendoAtendido == null) {
                clienteCond.await();
            }
            
            return clienteSendoAtendido;
            
        } finally {
            lock.unlock();
        }
    }
    
    public void cortarCabelo(int clienteId) throws InterruptedException {
        lock.lock();
        try {
            // Verifica se o cliente realmente está sendo atendido
            if (clienteSendoAtendido == null || clienteSendoAtendido != clienteId) {
                System.out.println("[ERRO] Barbeiro tentou cortar cabelo de cliente " + clienteId + 
                                 " mas cliente sendo atendido é " + clienteSendoAtendido);
                return;
            }
            
            System.out.println("[CORTE] Barbeiro cortando cabelo do Cliente " + clienteId + "...");
            
            // Simula tempo de corte
            Thread.sleep(2000 + (int)(Math.random() * 1000));
            
        } finally {
            lock.unlock();
        }
    }
    
    public void finalizarAtendimento(int clienteId) {
        lock.lock();
        try {
            if (clienteSendoAtendido != null && clienteSendoAtendido == clienteId) {
                System.out.println("[FIM] Barbeiro terminou com Cliente " + clienteId);
                clienteSendoAtendido = null;
                
                // Avisa aos clientes na fila para verificarem se são o próximo
                clienteCond.signalAll();
            }
        } finally {
            lock.unlock();
        }
    }
    
    public void clienteSai(int clienteId) {
        lock.lock();
        try {
            System.out.println("[SAÍDA] Cliente " + clienteId + " saiu satisfeito!");
        } finally {
            lock.unlock();
        }
    }
    
    public int getTamanhoFila() {
        lock.lock();
        try {
            return filaEspera.size();
        } finally {
            lock.unlock();
        }
    }
    
    public boolean temClientes() {
        lock.lock();
        try {
            return !filaEspera.isEmpty() || clienteSendoAtendido != null;
        } finally {
            lock.unlock();
        }
    }
}