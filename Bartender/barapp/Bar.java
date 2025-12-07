import java.util.*;

public class Bar {
    static int rodadas;
    static int numClientes;
    static int numGarcons;
    static int capacidade;
    static List<Cliente> clientes = new ArrayList<>();
    static List<Garcom> garcons = new ArrayList<>();
    static Bartender bartender = new Bartender();
    static int rodadaAtual = 1;
    static boolean barAberto = true;

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        System.out.println("=== Atividade bar ===");
        System.out.print("Número de clientes: ");
        numClientes = input.nextInt();
        System.out.print("Número de garçons: ");
        numGarcons = input.nextInt();
        System.out.print("Capacidade dos garçons: ");
        capacidade = input.nextInt();
        System.out.print("Número de rodadas: ");
        rodadas = input.nextInt();
        System.out.println("=======================\n");

        new Thread(bartender, "Bartender").start();

        for (int i = 1; i <= numGarcons; i++) {
            Garcom g = new Garcom(i, capacidade, bartender);
            garcons.add(g);
            new Thread(g, "Garcom-" + i).start();
        }

        Random r = new Random();
        for (int i = 1; i <= numClientes; i++) {
            Garcom escolhido = garcons.get(r.nextInt(numGarcons));
            // CORREÇÃO AQUI: passar apenas o ID e o garçom
            Cliente c = new Cliente(i, escolhido);
            clientes.add(c);
            new Thread(c, "Cliente-" + i).start();
        }

        controlarRodadas();

        input.close();
    }

    private static void controlarRodadas() {
        try {
            for (int r = 1; r <= rodadas; r++) {
                System.out.println("\n\n╔══════════════════════════════════════╗");
                System.out.println("║        RODADA " + r + " INICIANDO            ║");
                System.out.println("╚══════════════════════════════════════╝\n");
                
                rodadaAtual = r;
                Thread.sleep(8000);
                
                System.out.println("\n╔══════════════════════════════════════╗");
                System.out.println("║        RODADA " + r + " CONCLUÍDA            ║");
                System.out.println("╚══════════════════════════════════════╝\n");
            }
            
            System.out.println("\n\n=== BAR FECHANDO ===");
            barAberto = false;
            bartender.finalizar();
            
            Thread.sleep(3000);
            System.out.println("=== BAR FECHADO ===\n");
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    public static int getRodadaAtual() {
        return rodadaAtual;
    }
    
    public static boolean isBarAberto() {
        return barAberto;
    }
}