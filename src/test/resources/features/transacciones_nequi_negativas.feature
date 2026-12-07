# language: es
Característica: Transacciones con Nequi - escenarios negativos
  Como equipo de calidad
  Quiero verificar que la API rechaza solicitudes inválidas
  Para garantizar que solo se procesen transacciones correctas

  # Los datos de entrada de cada caso están en src/test/resources/testdata/nequi_transacciones.json
  # (cada dataset cambia un solo dato respecto a "base"). Los resultados esperados se ven aquí, en el escenario.

  Antecedentes:
    Dado que el comercio obtiene el token de aceptación

  @negativo
  Escenario: Firma de integridad inválida
    Cuando el comercio crea una transacción Nequi con los datos "firma_invalida"
    Entonces la API responde con código 422
    Y la respuesta indica que la firma es inválida

  @negativo
  Escenario: Solicitud sin token de aceptación
    Cuando el comercio crea una transacción Nequi con los datos "sin_token_aceptacion"
    Entonces la API responde con código 422
    Y la respuesta indica que falta el token de aceptación

  @negativo
  Escenario: Solicitud con token de aceptación que ya fue usado
    Cuando el comercio crea una transacción Nequi con el número que aprueba
    Entonces la API responde con código 201
    Cuando el comercio crea una transacción Nequi con el token de aceptación que ya fue usado
    Entonces la API responde con código 422
    Y la respuesta indica que el token de aceptación ya fue usado

  @negativo
  Esquema del escenario: Monto inválido
    Cuando el comercio crea una transacción Nequi con los datos "<dataset>"
    Entonces la API responde con código 422
    Y la respuesta contiene el error de validación en "<campo>":
      | <mensaje_1> |
      | <mensaje_2> |
      | <mensaje_3> |

    Ejemplos:
      | dataset        | campo                 | mensaje_1                                                              | mensaje_2                        | mensaje_3                             |
      | monto_cero     | valid_amount_in_cents | El monto mínimo de una transacción es $1,500 exceptuando impuestos     |                                  |                                       |
      | monto_negativo | amount_in_cents       | Debe ser mayor o igual a 0                                             | Debe ser menor o igual a 100000000000000 |                                       |
      | monto_decimal  | amount_in_cents       | Debe ser tipo integer                                                  | Debe ser mayor o igual a 0       | Debe ser menor o igual a 100000000000000 |

  @negativo
  Escenario: Moneda inválida
    Cuando el comercio crea una transacción Nequi con los datos "moneda_invalida"
    Entonces la API responde con código 422
    Y la respuesta contiene el error de validación en "currency":
      | Debe ser uno de estos: COP |

  @negativo
  Escenario: Correo del cliente con formato inválido
    Cuando el comercio crea una transacción Nequi con los datos "correo_invalido"
    Entonces la API responde con código 422
    Y la respuesta contiene el error de validación en "customer_email":
      | Email inválido |

  @negativo
  Escenario: Número de celular con formato inválido
    Cuando el comercio crea una transacción Nequi con los datos "celular_invalido"
    Entonces la API responde con código 422
    Y la respuesta contiene el error de validación en "payment_method.messages.phone_number":
      | El tamaño no puede ser menor que 10 |
      | El tamaño no puede ser mayor que 10 |

  @negativo @autenticacion
  Escenario: Petición sin autenticación
    Cuando el comercio crea una transacción Nequi con los datos "sin_autenticacion"
    Entonces la API responde con código 401
    Y la respuesta contiene el error de tipo "INVALID_ACCESS_TOKEN" y la razón "Se esperaba una llave pública o privada pero no se recibió ninguna"

  @negativo @autenticacion
  Escenario: Llave privada incorrecta
    Cuando el comercio crea una transacción Nequi con los datos "llave_privada_incorrecta"
    Entonces la API responde con código 401
    Y la respuesta contiene el error de tipo "INVALID_ACCESS_TOKEN" y la razón "La llave proporcionada no corresponde a este ambiente, se recibió: claveincorrecta"

  @negativo
  Escenario: Consultar una transacción inexistente
    Cuando el comercio consulta la transacción con el id "id-que-no-existe-000"
    Entonces la API responde con código 404
    Y la respuesta contiene el error de tipo "NOT_FOUND_ERROR" y la razón "La entidad solicitada no existe"

  @negativo
  Escenario: Referencia duplicada
    Cuando el comercio crea dos transacciones Nequi con la misma referencia
    Entonces la API responde con código 422
    Y la respuesta contiene el error de validación en "reference":
      | La referencia ya ha sido usada |
