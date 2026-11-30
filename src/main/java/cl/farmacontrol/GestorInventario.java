package cl.farmacontrol;

import java.util.LinkedHashMap;
import java.util.Map;

public class GestorInventario {
    private final Map<String, Integer> medicamentos = new LinkedHashMap<>();

    public void registrarMedicamento(String nombre, int cantidad) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del medicamento es obligatorio");
        }
        if (cantidad < 0) {
            throw new IllegalArgumentException("La cantidad no puede ser negativa");
        }
        String nombreMedicamento = nombre.trim();
        int stockActual = medicamentos.getOrDefault(nombreMedicamento, 0);
        medicamentos.put(nombreMedicamento, stockActual + cantidad);
    }

    public int consultarStock(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return 0;
        }
        return medicamentos.getOrDefault(nombre.trim(), 0);
    }

    public void descontarStock(String nombre, int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        }
        int stockActual = consultarStock(nombre);
        if (cantidad > stockActual) {
            throw new IllegalStateException("Stock insuficiente para realizar la venta");
        }
        medicamentos.put(nombre.trim(), stockActual - cantidad);
    }

    public String obtenerResumenJson() {
        String resumen = "{\"medicamentos\":[";
        int contador = 0;
        for (Map.Entry<String, Integer> medicamento : medicamentos.entrySet()) {
            if (contador > 0) {
                resumen = resumen + ",";
            }
            resumen = resumen + "{\"nombre\":\"" + medicamento.getKey()
                    + "\",\"stock\":" + medicamento.getValue() + "}";
            contador++;
        }
        return resumen + "]}";
    }
}
