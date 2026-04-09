# AUTO_API_SCREENPLAY

Automatizacion de API con Java 17, Serenity BDD, Cucumber y Screenplay REST.

## HU cubierta

- `HU-02`: Crear reserva manual desde modulo administrador (en capa API).

Feature:
- `src/test/resources/features/gestion_reservas_locacion.feature`

Runner:
- `com.sofka.reservas.api.runners.BookingReservationRunner`

## Escenarios automatizados (HU-02)

- Creacion manual de reserva exitosa.
- Intento de creacion con conflicto de horario.
- Intento de creacion con datos incompletos.

## Configuracion

Valores por defecto:
- `api.base.url=http://localhost:8080`
- `api.admin.email=prueba.admin@demo.com`
- `api.admin.password=admin123`
- `api.user.password=Sofka123`

Sobrescritura por linea de comandos:

```powershell
.\gradlew.bat clean test -Dapi.base.url=http://localhost:8080 -Dapi.admin.email=prueba.admin@demo.com -Dapi.admin.password=admin123 -Dapi.user.password=Sofka123
```

## Prerrequisitos

- Backend disponible en `http://localhost:8080`
- Datos base cargados (usuarios no admin y espacios activos)
- Java 17+

## Ejecucion

Suite completa:

```powershell
.\gradlew.bat clean test aggregate --rerun-tasks
```

Solo runner de HU-02:

```powershell
.\gradlew.bat test --tests com.sofka.reservas.api.runners.BookingReservationRunner --rerun-tasks
```

## Reportes

- Gradle: `build/reports/tests/test/index.html`
- Serenity: `target/site/serenity/index.html`
