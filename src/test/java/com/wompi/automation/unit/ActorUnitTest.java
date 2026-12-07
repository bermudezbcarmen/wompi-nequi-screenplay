package com.wompi.automation.unit;

import com.wompi.automation.actors.Actor;
import com.wompi.automation.actors.ActorMemory;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ActorUnitTest {

    @Test
    void recuerdaYDevuelveValoresConSuTipo() {
        Actor actor = Actor.llamado("Comercio");
        actor.recordar(ActorMemory.TOKEN_ACEPTACION, "token-123");

        assertThat(actor.recordado(ActorMemory.TOKEN_ACEPTACION)).isEqualTo("token-123");
        assertThat(actor.recordado(ActorMemory.ID_TRANSACCION)).isNull();
    }

    @Test
    void recordadoObligatorioFallaConMensajeClaroSiNoHayValor() {
        Actor actor = Actor.llamado("Comercio");

        assertThatThrownBy(() -> actor.recordadoObligatorio(ActorMemory.ID_TRANSACCION))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Comercio")
                .hasMessageContaining("idTransaccion");
    }

    @Test
    void fallaSiElActorNoTieneLaHabilidad() {
        assertThatThrownBy(() -> Actor.llamado("Comercio").habilidad(com.wompi.automation.abilities.ApiClient.class))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("ApiClient");
    }
}
