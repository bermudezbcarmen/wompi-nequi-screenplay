package com.wompi.automation.testdata;

/**
 * Datos de una transacción de prueba. Un dataset solo declara lo que cambia respecto a "base":
 * los campos nulos se completan con los de "base".
 * Los secretos (llaves reales, números de prueba) NO van aquí: viven en .env.
 */
public record TransactionTestData(
        String montoEnCentavos,
        String moneda,
        String correo,
        String tipoCelular,          // APROBADO o RECHAZADO: define qué número de prueba (de .env) se usa
        String celular,              // si se indica, se usa este valor en lugar del de .env
        String firma,                // si se indica, se usa esta firma en lugar de calcularla
        Boolean sinTokenDeAceptacion,
        Boolean sinAutenticacion,
        String llavePrivada) {       // llave de prueba inválida (no es un secreto real)

    /** Combina este dataset (prioridad) con el dataset base. */
    public TransactionTestData sobre(TransactionTestData base) {
        return new TransactionTestData(
                elegir(montoEnCentavos, base.montoEnCentavos),
                elegir(moneda, base.moneda),
                elegir(correo, base.correo),
                elegir(tipoCelular, base.tipoCelular),
                elegir(celular, base.celular),
                elegir(firma, base.firma),
                elegir(sinTokenDeAceptacion, base.sinTokenDeAceptacion),
                elegir(sinAutenticacion, base.sinAutenticacion),
                elegir(llavePrivada, base.llavePrivada));
    }

    public boolean omiteTokenDeAceptacion() {
        return Boolean.TRUE.equals(sinTokenDeAceptacion);
    }

    public boolean omiteAutenticacion() {
        return Boolean.TRUE.equals(sinAutenticacion);
    }

    private static <T> T elegir(T propio, T base) {
        return propio != null ? propio : base;
    }
}
