package Modelo;
import java.util.ArrayList;
import java.util.List;

public class InvocadorComando {
    private List<Comando> historial = new ArrayList<>();

    public void ejecutarComando(Comando comando) {
        comando.ejecutar();
        historial.add(comando); 
    }

    public void deshacerUltimoComando() {
        if (!historial.isEmpty()) {
            Comando ultimoComando = historial.remove(historial.size() - 1);
            if (ultimoComando instanceof ComandoCambiarEstado) {
                ((ComandoCambiarEstado) ultimoComando).deshacer();
            }
        }
    }
}