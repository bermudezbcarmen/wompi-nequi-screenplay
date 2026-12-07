package com.wompi.automation.tasks;

import com.wompi.automation.abilities.ConsumirApi;
import com.wompi.automation.actors.Actor;
import com.wompi.automation.actors.Memoria;
import com.wompi.automation.actors.Task;
import com.wompi.automation.config.EnvConfig;
import com.wompi.automation.models.TransactionRequest;
import com.wompi.automation.models.TransactionResponse;
import com.wompi.automation.utils.FirmaIntegridad;
import com.wompi.automation.utils.GeneradorReferencia;
import com.wompi.automation.utils.Json;
import io.restassured.response.Response;

import java.math.BigDecimal;
import java.util.logging.Logger;

/**
 * Crea una transacción con Nequi. Parte de un caso válido y permite variar un dato
 * a la vez (monto, moneda, correo, celular, firma, token, autenticación).
 */
public class CrearTransaccionNequi implements Task {

    private static final long MONTO_POR_DEFECTO = 2_500_000L; // 25.000 COP, en centavos
    private static final Logger LOGGER = Logger.getLogger(CrearTransaccionNequi.class.getName());

    private final String variableCelular;
    private Number monto = MONTO_POR_DEFECTO;
    private String moneda = "COP";
    private String correo = "prueba.wompi@example.com";
    private String celular;
    private String referencia;
    private String firma;
    private String tokenAceptacion;
    private boolean sinToken;
    private boolean sinAutenticacion;
    private String llavePrivada;

    private CrearTransaccionNequi(String variableCelular) {
        this.variableCelular = variableCelular;
    }

    public static CrearTransaccionNequi aprobada() {
        return new CrearTransaccionNequi("NEQUI_PHONE_APPROVED");
    }

    public static CrearTransaccionNequi rechazada() {
        return new CrearTransaccionNequi("NEQUI_PHONE_DECLINED");
    }

    public CrearTransaccionNequi conMonto(String monto) {
        this.monto = new BigDecimal(monto);
        return this;
    }

    public CrearTransaccionNequi conMoneda(String moneda) {
        this.moneda = moneda;
        return this;
    }

    public CrearTransaccionNequi conCorreo(String correo) {
        this.correo = correo;
        return this;
    }

    public CrearTransaccionNequi conCelular(String celular) {
        this.celular = celular;
        return this;
    }

    public CrearTransaccionNequi conReferencia(String referencia) {
        this.referencia = referencia;
        return this;
    }

    public CrearTransaccionNequi conFirma(String firma) {
        this.firma = firma;
        return this;
    }

    public CrearTransaccionNequi sinTokenDeAceptacion() {
        this.sinToken = true;
        return this;
    }

    public CrearTransaccionNequi conTokenDeAceptacion(String token) {
        this.sinToken = false;
        this.tokenAceptacion = token;
        return this;
    }

    public CrearTransaccionNequi sinAutenticacion() {
        this.sinAutenticacion = true;
        return this;
    }

    public CrearTransaccionNequi conLlavePrivada(String llave) {
        this.llavePrivada = llave;
        return this;
    }

    @Override
    public void ejecutarComo(Actor actor) {
        String referenciaFinal = referencia != null ? referencia : GeneradorReferencia.nueva();
        String celularFinal = celular != null ? celular : EnvConfig.requerir(variableCelular);
        String llaveIntegridad = EnvConfig.requerir("WOMPI_INTEGRITY_KEY");
        if (firma == null && !llaveIntegridad.matches("^(stagtest|test|prod)_integrity_[A-Za-z0-9]+$")) {
            throw new IllegalStateException("WOMPI_INTEGRITY_KEY no tiene el formato esperado "
                    + "(stagtest_integrity_...). Longitud actual: " + llaveIntegridad.length()
                    + ". Revisa el archivo .env.");
        }
        String firmaFinal = firma != null ? firma
                : FirmaIntegridad.calcular(referenciaFinal, textoDelMonto(monto), moneda, llaveIntegridad);
        String token = sinToken ? null : tokenAceptacion != null
                ? tokenAceptacion : actor.recordado(Memoria.TOKEN_ACEPTACION, String.class);

        TransactionRequest cuerpo = new TransactionRequest(
                token, monto, moneda, firmaFinal, correo, referenciaFinal,
                new TransactionRequest.PaymentMethod("NEQUI", celularFinal));

        String llave = sinAutenticacion ? null
                : (llavePrivada != null ? llavePrivada : EnvConfig.requerir("WOMPI_PRIVATE_KEY"));

        Response respuesta = actor.habilidad(ConsumirApi.class).post("transactions", cuerpo, llave);

        actor.recordar(Memoria.ULTIMA_SOLICITUD, cuerpo);
        actor.recordar(Memoria.ULTIMA_RESPUESTA, respuesta);

        if (respuesta.statusCode() == 200 || respuesta.statusCode() == 201) {
            String transactionId = Json.intentarLeer(respuesta.asString(), TransactionResponse.class)
                    .map(TransactionResponse::data)
                    .map(TransactionResponse.Data::id)
                    .orElseThrow(() -> new IllegalStateException(
                            "La respuesta exitosa de la transacción no contiene data.id."));
            actor.recordar(Memoria.ID_TRANSACCION, transactionId);
            LOGGER.info(() -> "transaction_id=" + transactionId);
        }
    }

    private static String textoDelMonto(Number numero) {
        return numero instanceof BigDecimal decimal ? decimal.toPlainString() : numero.toString();
    }
}
