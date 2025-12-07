import java.util.Random;

public class Corrida {
    static class Carro extends Thread {
        private final String piloto;
        private final int voltas;
        private long tempoTotal = 0;
        private final Random rand = new Random();

        public Carro(String piloto, int voltas) {
            this.piloto = piloto;
            this.voltas = voltas;
        }

        public long getTempoTotal() {
            return tempoTotal;
        }

        @Override
        public void run() {
            for (int i = 1; i <= voltas; i++) {
                int tempoVolta = 1000 + rand.nextInt(2000); // 1 a 3 segundos
                try {
                    Thread.sleep(tempoVolta);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                tempoTotal += tempoVolta;
                System.out.printf("%s completou volta %d em %.2f segundos.%n", piloto, i, tempoVolta / 1000.0);
            }
            System.out.printf("%s terminou a corrida! Tempo total: %.2f segundos.%n", piloto, tempoTotal / 1000.0);
        }
    }

    public static void main(String[] args) {
        int voltas = 5;
        Carro schumacker = new Carro("Schumacker", voltas);
        Carro barrichelo = new Carro("Barrichelo", voltas);

        schumacker.start();
        barrichelo.start();

        try {
            schumacker.join();
            barrichelo.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("\n--- Resultado Final ---");
        double tempoSchumacker = schumacker.getTempoTotal() / 1000.0;
        double tempoBarrichelo = barrichelo.getTempoTotal() / 1000.0;

        System.out.printf("Schumacker: %.2f segundos%n", tempoSchumacker);
        System.out.printf("Barrichelo: %.2f segundos%n", tempoBarrichelo);

        if (tempoSchumacker < tempoBarrichelo) {
            System.out.println("Vencedor: Schumacker!");
        } else if (tempoBarrichelo < tempoSchumacker) {
            System.out.println("Vencedor: Barrichelo!");
        } else {
            System.out.println("Empate!");
        }
    }
}