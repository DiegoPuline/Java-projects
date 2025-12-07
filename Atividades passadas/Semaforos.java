public class Semaforos {
    enum Cor { VERDE, AMARELO, VERMELHO }

    static class Semaforo extends Thread {
        private final String nome;
        private Cor corAtual;
        private boolean ativo;

        public Semaforo(String nome) {
            this.nome = nome;
            this.corAtual = Cor.VERMELHO;
            this.ativo = false;
        }

        public synchronized void ativar() {
            ativo = true;
            notify();
        }

        public synchronized void desativar() {
            ativo = false;
        }

        public synchronized void setCor(Cor cor) {
            this.corAtual = cor;
            System.out.printf("[%s] -> %s%n", nome, corAtual);
        }

        @Override
        public void run() {
            while (true) {
                synchronized (this) {
                    while (!ativo) {
                        try {
                            wait();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    }
                }
                System.out.printf("=== %s ATIVO ===%n", nome);
                setCor(Cor.VERDE);
                sleep(4000);
                setCor(Cor.AMARELO);
                sleep(2000);
                setCor(Cor.VERMELHO);
                System.out.printf("=== %s DESATIVADO ===%n", nome);
                desativar();
            }
        }

        private void sleep(int ms) {
            try {
                Thread.sleep(ms);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public static void main(String[] args) {
        Semaforo semaforo1 = new Semaforo("Semáforo 1");
        Semaforo semaforo2 = new Semaforo("Semáforo 2");

        semaforo1.start();
        semaforo2.start();

        while (true) {
            semaforo1.ativar();
            synchronized (semaforo2) {
                semaforo2.setCor(Cor.VERMELHO);
            }
            sleep(6000);

            semaforo2.ativar();
            synchronized (semaforo1) {
                semaforo1.setCor(Cor.VERMELHO);
            }
            sleep(6000);
        }
    }

    private static void sleep(int ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}