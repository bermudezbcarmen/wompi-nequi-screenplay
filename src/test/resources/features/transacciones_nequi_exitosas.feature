# language: es
Característica: Transacciones con Nequi - flujos exitosos y rechazo
  Como comercio afiliado a Wompi
  Quiero crear transacciones de pago con Nequi
  Para cobrar a mis clientes y conocer el resultado de cada pago

  Antecedentes:
    Dado que el comercio obtiene el token de aceptación

  @smoke @exitoso
  Escenario: Transacción Nequi aprobada
    Cuando el comercio crea una transacción Nequi con el número que aprueba
    Entonces la API responde con código 201
    Y la transacción queda en estado "PENDING"
    Cuando el comercio consulta la transacción hasta que tenga un estado final
    Entonces la transacción queda en estado "APPROVED"

  @exitoso
  Escenario: La respuesta de la transacción coincide con la solicitud
    Cuando el comercio crea una transacción Nequi con el número que aprueba
    Entonces la API responde con código 201
    Y los datos de la transacción coinciden con la solicitud

  @exitoso
  Escenario: Consultar una transacción creada por su id
    Cuando el comercio crea una transacción Nequi con el número que aprueba
    Y el comercio consulta la transacción creada
    Entonces la API responde con código 200
    Y los datos de la transacción coinciden con la solicitud

  @alterno
  Escenario: Transacción Nequi rechazada
    Cuando el comercio crea una transacción Nequi con el número que rechaza
    Y el comercio consulta la transacción hasta que tenga un estado final
    Entonces la transacción queda en estado "DECLINED"
