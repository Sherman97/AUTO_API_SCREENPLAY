# AUTO_API_SCREENPLAY

Automatizacion de API de reservas con:
- Java 17
- Serenity BDD
- Cucumber
- Screenplay + Screenplay REST
- Gradle

## Flujo automatizado

La suite ejecuta un flujo E2E de reservas:
1. Autenticacion de colaborador
2. Crear reserva (`POST /bookings/reservations`)
3. Consultar reserva (`GET /bookings/reservations/{id}`)
4. Actualizar reserva (`PUT /bookings/reservations/{id}`)
5. Consultar reserva actualizada (`GET /bookings/reservations/{id}`)

La automatizacion valida disponibilidad antes de crear para evitar solapamientos.

## Prerrequisitos

- Backend arriba y accesible en `http://localhost:8080`
- Java 17

## Ejecucion de pruebas

Desde esta carpeta:

```bash
./gradlew test
```

En Windows:

```powershell
.\gradlew.bat test
```

## Configuracion

Base URL por defecto:
- `http://localhost:8080`

Se puede sobreescribir por linea de comandos:

```bash
./gradlew test -Dapi.base.url=http://localhost:8080 -Dapi.user.password=Sofka123
```

## Reportes

Reporte Serenity:
- `target/site/serenity/index.html`
