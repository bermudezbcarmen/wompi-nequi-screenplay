package com.wompi.automation.interactions;

import com.wompi.automation.actors.Task;

/**
 * Acción de bajo nivel que el actor realiza usando una habilidad (por ejemplo, enviar una petición HTTP).
 * Las tareas (nivel de negocio) se componen de interacciones.
 */
public interface Interaction extends Task {
}
