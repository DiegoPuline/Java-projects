import java.util.List;

class Pedido {
    private final int idGarcom;
    private final List<Cliente> clientes;
    private volatile boolean pronto = false;
    
    public Pedido(int idGarcom, List<Cliente> clientes) {
        this.idGarcom = idGarcom;
        this.clientes = clientes;
    }
    
    public void marcarPronto() {
        this.pronto = true;
    }
    
    public boolean estaPronto() {
        return pronto;
    }
    
    public int getIdGarcom() {
        return idGarcom;
    }
    
    public int getQuantidade() {
        return clientes.size();
    }
    
    public List<Cliente> getClientes() {
        return clientes;
    }
}