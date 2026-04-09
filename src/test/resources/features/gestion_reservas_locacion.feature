# language: es
Característica: HU02 crear reserva manual desde modulo administrador
  Como usuario administrador autenticado
  Quiero crear reservas manuales para otros usuarios
  Para gestionar solicitudes operativas manteniendo el control de disponibilidad

  Escenario: Creacion manual de reserva exitosa
    Dado que el administrador esta autenticado en el sistema
    Y el espacio esta disponible para la fecha y franja horaria seleccionadas
    Cuando registra una reserva manual indicando usuario locacion fecha hora de inicio y hora de fin
    Entonces el sistema registra la reserva en estado Confirmada
    Y retorna el mensaje Reserva creada exitosamente

  Escenario: Intento de creacion con conflicto de horario
    Dado que el administrador esta autenticado en el sistema
    Y existe una reserva activa para la misma locacion fecha y franja horaria solapada
    Cuando intenta registrar una nueva reserva con esas mismas condiciones para otro usuario
    Entonces el sistema bloquea la creacion de la reserva
    Y retorna el mensaje El horario seleccionado se solapa con una reserva existente

  Escenario: Intento de creacion con datos incompletos
    Dado que el administrador esta autenticado en el sistema
    Cuando intenta registrar una reserva sin diligenciar sede espacio o fecha
    Entonces el sistema no crea la reserva
    Y reporta errores de validacion para los campos obligatorios faltantes
