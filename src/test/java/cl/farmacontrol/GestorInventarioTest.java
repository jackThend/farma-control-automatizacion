package cl.farmacontrol;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class GestorInventarioTest {

    @Test
    public void registrarMedicamentoNuevo() {
        GestorInventario gestor = new GestorInventario();
        gestor.registrarMedicamento("Paracetamol", 20);
        assertEquals(20, gestor.consultarStock("Paracetamol"));
    }

    @Test
    public void sumarStockDeMedicamentoExistente() {
        GestorInventario gestor = new GestorInventario();
        gestor.registrarMedicamento("Ibuprofeno", 10);
        gestor.registrarMedicamento("Ibuprofeno", 5);
        assertEquals(15, gestor.consultarStock("Ibuprofeno"));
    }

    @Test
    public void descontarStockDespuesDeUnaVenta() {
        GestorInventario gestor = new GestorInventario();
        gestor.registrarMedicamento("Paracetamol", 20);
        gestor.descontarStock("Paracetamol", 3);
        assertEquals(17, gestor.consultarStock("Paracetamol"));
    }

    @Test
    public void rechazarVentaConStockInsuficiente() {
        GestorInventario gestor = new GestorInventario();
        gestor.registrarMedicamento("Paracetamol", 2);
        assertThrows(IllegalStateException.class, () -> gestor.descontarStock("Paracetamol", 5));
    }

    @Test
    public void rechazarCantidadNegativa() {
        GestorInventario gestor = new GestorInventario();
        assertThrows(IllegalArgumentException.class, () -> gestor.registrarMedicamento("Ibuprofeno", -3));
    }

    @Test
    public void rechazarVentaConCantidadCero() {
        GestorInventario gestor = new GestorInventario();
        gestor.registrarMedicamento("Paracetamol", 10);
        assertThrows(IllegalArgumentException.class, () -> gestor.descontarStock("Paracetamol", 0));
    }
}
