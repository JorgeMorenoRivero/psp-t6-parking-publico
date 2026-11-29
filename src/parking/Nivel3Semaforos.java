package parking;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

/**
 * NIVEL 3 · Semáforos: los coches ESPERAN su turno.
 */
public class Nivel3Semaforos {

    /** La caja registradora: monitor con synchronized. */
    static class Caja {
        private int recaudado = 0;
        private int pagos = 0;
        // TODO 3g: la caja la usan todos los hilos: protégela como monitor
        synchronized void cobrar(int euros) { recaudado += euros; pagos++; }
        synchronized int getRecaudado() { return recaudado; }
        synchronized int getPagos() { return pagos; }
    }

    static final int PLAZAS = 3, COCHES = 8, TARIFA = 2;
    // TODO 3a: semáforo de plazas: contador, con PLAZAS permisos y JUSTO
    static Semaphore plazas = new Semaphore(PLAZAS, true);
    // TODO 3b: semáforo del cajero: binario (un solo cajero)
    static Semaphore cajero = new Semaphore(1);

    /** Plazas libres ahora mismo (-1 si el semáforo aún no existe). */
    static int libres() { return plazas == null ? -1 : plazas.availablePermits(); }
    static final Caja caja = new Caja();

    // Solo para COMPROBAR que el semáforo funciona: cuántos hay dentro y el máximo.
    private static int dentro = 0, maxDentro = 0;
    private static synchronized void contarEntrada() { dentro++; maxDentro = Math.max(maxDentro, dentro); }
    private static synchronized void contarSalida() { dentro--; }
    private static synchronized int getMaxDentro() { return maxDentro; }

    /** Lo que hace cada coche. */
    static void aparcar(boolean impaciente) throws InterruptedException {
        if (impaciente) {
            Util.log("llega con prisa: espera como mucho 400 ms");
            // TODO 3c: espera como MUCHO 400 ms; si no consigue plaza, se va
            if (!plazas.tryAcquire(400, TimeUnit.MILLISECONDS)) {
                Util.log("se cansa de esperar y se va");
                return;
            }
        } else {
            Util.log("llega a la barrera. Plazas libres: " + libres());
            // TODO 3d: coge una plaza; si no hay, espera aquí
            plazas.acquire();
        }
        // TODO 3e: desde aquí tiene plaza y hay que devolverla SIEMPRE (finally)
        try {
            contarEntrada();
            Util.log("ENTRA. Plazas libres: " + libres());
            Util.dormir(Util.azar(200, 500));                       // aparcado

            // TODO 3f: un solo cajero: paga uno cada vez y el cajero se libera siempre
            cajero.acquire();
            try {
                Util.log("paga " + TARIFA + " € en el cajero");
                Util.dormir(50);
                caja.cobrar(TARIFA);
            } finally {
                cajero.release();
            }

            contarSalida();
        } finally {
            plazas.release();
        }
        Util.log("SALE. Plazas libres: " + libres());
    }

    public static void main(String[] args) throws InterruptedException {
        List<Thread> coches = new ArrayList<>();
        for (int i = 1; i <= COCHES; i++) {
            final boolean impaciente = (i == COCHES);
            coches.add(new Thread(() -> {
                try {
                    aparcar(impaciente);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    Util.log("interrumpido");
                }
            }, "Coche-" + i));
        }
        for (Thread c : coches) {
            c.start();
            Util.dormir(20);              // llegan casi a la vez, pero en orden
        }
        for (Thread c : coches) c.join();

        System.out.println("\n===== CIERRE DEL NIVEL 3 =====");
        System.out.println("Pagos: " + caja.getPagos() + " · recaudado: " + caja.getRecaudado() + " €");
        Util.comprobar("Nunca hubo más coches que plazas (máximo " + getMaxDentro() + "/" + PLAZAS + ")", getMaxDentro() <= PLAZAS);
        Util.comprobar("La caja cuadra", caja.getRecaudado() == caja.getPagos() * TARIFA);
        Util.comprobar("Al cerrar, el semáforo tiene sus " + PLAZAS + " permisos", libres() == PLAZAS);
        System.out.println("  Han aparcado " + caja.getPagos() + " de " + COCHES + " coches (el impaciente puede irse sin aparcar).");
    }
}