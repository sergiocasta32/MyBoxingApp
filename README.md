# MyBoxingApp

App Android para entrenar a diario con saco de boxeo: una sesión de 30 minutos con la combo del día, vídeos de técnica, temporizador de rounds y estadísticas de constancia.

## Funcionalidades

- **Combo del día** según el día de la semana (cinco niveles de lunes a viernes, sesión libre el sábado y descanso activo el domingo). No repite la combo de un día para otro y se puede saltar por otra del mismo nivel.
- **Vídeos de técnica** de cada golpe en un único reproductor que recorre la combo en orden: cámara lenta, repetir un golpe, pausa con un toque y pantalla completa con doble toque.
- **Temporizador de sesión**: calentamiento, 6 rounds de 3 minutos con 1 de descanso y vuelta a calma. Vibración y campana en cada cambio, aviso a 10 segundos del final del round y opción de saltar fases que no son rounds. Sigue funcionando con la pantalla apagada.
- **Estadísticas**: racha actual y mejor racha, sesiones y golpes totales, puntos de la semana, barras de los últimos 7 días, calendario mensual e historial.
- **Objetivo semanal** configurable.
- **Recordatorio diario** a la hora elegida, que no avisa si ese día ya has entrenado.
- **Widget** de pantalla de inicio con la combo del día y la racha.
- **Exportar e importar** el historial en CSV.

## Stack

| Área | Tecnología |
|---|---|
| Lenguaje | Kotlin |
| UI | Jetpack Compose, Material 3 (tema oscuro propio) |
| Arquitectura | MVVM por funcionalidad (Screen + ViewModel + State) |
| Inyección de dependencias | Hilt |
| Persistencia | Room (sesiones), DataStore Preferences (ajustes y combo del día) |
| Navegación | Navigation Compose con rutas tipadas |
| Trabajo en segundo plano | WorkManager (recordatorio y precarga de vídeos), servicio en primer plano (temporizador) |
| Vídeo | Media3 ExoPlayer con caché en disco |
| Widget | Glance |
| Tests | JUnit 4, kotlinx-coroutines-test |

## Arquitectura

```
feature/            Pantallas: home, timer, stats, settings (Screen + ViewModel + State)
domain/             Modelo y reglas puras: combos, rachas, estadísticas, CSV (sin Android)
data/               Repositorios: Room, DataStore y exportación del historial
notifications/      Recordatorio diario (WorkManager)
video/              Reproductor de la combo, caché y precarga
widget/             Widget de pantalla de inicio (Glance)
di/                 Módulos de Hilt
```

Las pantallas observan un `StateFlow` de su ViewModel; los ViewModels combinan los flujos de los repositorios y delegan los cálculos en funciones puras de `domain/`, que son las que cubren los tests.

## Decisiones técnicas

- **El temporizador mide tiempo transcurrido** (`SystemClock.elapsedRealtime`) en vez de restar segundos en cada tick, así no se desfasa aunque un tick llegue tarde. Un servicio en primer plano con *wake lock* parcial evita que el sistema cierre la app o retrase los avisos con la pantalla apagada.
- **El recordatorio se reprograma cada día** con un trabajo puntual de WorkManager calculado con la zona horaria, en lugar de un trabajo periódico de 24 horas que se desplazaría una hora con el cambio de horario.
- **Un único ExoPlayer por combo** con una lista de reproducción, en vez de uno por golpe: evita tener varios decodificadores de vídeo a la vez en móviles modestos. Los vídeos se guardan en una caché LRU y se precargan con Wi-Fi.
- **Exportación con Storage Access Framework**: el usuario elige el archivo y la app no necesita permisos de almacenamiento.

## Puesta en marcha

1. Abre el proyecto en Android Studio.
2. Los vídeos de técnica no forman parte del repositorio. Para verlos, añade a `local.properties` la dirección donde están alojados (un archivo `.mp4` por golpe: `jab`, `cross`, `lead-hook`, `rear-hook`, `lead-uppercut`, `rear-uppercut`, `slip-outside`, `bob-and-weave`, `high-guard`):

   ```properties
   video.base.url=https://tu-servidor/carpeta
   ```

   Sin esta línea la app funciona igual y muestra la notación de cada golpe en lugar del vídeo.
3. Ejecuta la configuración `app`.

Requisitos: Android 8.0 (API 26) o superior.

## Tests

Los tests unitarios están en `app/src/test` y cubren las reglas de negocio: selección de combos sin repetición, rachas y estadísticas, saludos según la hora, plan de la sesión, cálculo del próximo recordatorio (incluido el cambio de horario) y lectura y escritura del CSV.
