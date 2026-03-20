# language: es
Característica: Gestion de reservas de locacion

  Escenario: Crear una reserva de locacion para una reunion de trabajo
    Dado que el usuario colaborador se encuentra autenticado en la plataforma
    Cuando registra una reserva de locacion indicando la fecha y la franja horaria requeridas
    Entonces el sistema registra exitosamente la reserva

  Escenario: Consultar una reserva de locacion
    Dado que existe una reserva de locacion registrada
    Dado que el usuario colaborador se encuentra autenticado en la plataforma
    Cuando consulta la reserva
    Entonces el sistema muestra la informacion correspondiente de la reserva

  Escenario: Actualizar la franja horaria de una reserva de locacion
    Dado que existe una reserva de locacion registrada
    Dado que el usuario colaborador se encuentra autenticado en la plataforma
    Cuando actualiza la franja horaria de la reserva
    Entonces el sistema guarda exitosamente los cambios de la reserva

  Escenario: Consultar una reserva de locacion actualizada
    Dado que existe una reserva de locacion actualizada
    Dado que el usuario colaborador se encuentra autenticado en la plataforma
    Cuando consulta la reserva
    Entonces el sistema muestra la informacion actualizada de la reserva
