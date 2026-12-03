# Plan de refactorización — Agenda de citas (versión 1 → versión 2)

> **Estado al 2 de diciembre de 2026.** P-02 a P-05 están integrados en `main`. P-01 está implementado y probado en `refactor/P-01-simplificar-create`, con el enlace a su PR pendiente.
> Las secciones 1 a 3 conservan la propuesta de v1, cuyo inventario cita `f145115` como base. Las soluciones y sus commits están en el [inventario v2](desglose_problemas.md#soluciones-de-v2).
> Rutas relativas a `backend/src/main/java/mx/clinica/cambranes/agenda/`.

---

## 1. Propuesta original de v1

| ID | Problema | Técnica propuesta | Actividades principales | Prioridad | Responsable | Resultado esperado |
|---|---|---|---|---|---|---|
| P-02 | Construcción de `ValidationContext` y bloque validar-lanzar duplicados | Extract Method; Introduce Parameter Object (completar `ValidationContext`) | Crear `validateOrThrow`; crear un método o fábrica para el contexto de reprogramación; reemplazar los 4 bloques | Alta | Integrante encargado de backend | Un solo lugar para validar y uno para construir cada tipo de contexto |
| P-03 | Regla sala ↔ terapeuta fuera de la cadena (`check` ≠ `create`) | Extract Class; Move Method | Crear `TherapistRoomValidator`; quitar el `if` de `create`; agregar pruebas | Alta | Integrante encargado de backend + integrante encargado de pruebas | `check` y `create` devuelven los mismos errores |
| P-01 | `create` largo con 7 responsabilidades | Extract Method | Extraer la carga de catálogos, la revalidación tras guardar y la publicación del evento | Alta | Desarrollador responsable del módulo de citas | `create` legible como una secuencia corta de pasos |
| P-04 | `toJson` duplicado en dos servicios | Extract Class; Move Method | Crear `AuditPayloadSerializer`; inyectarlo; borrar los `toJson` | Media | Integrante encargado de backend | Una sola implementación; los servicios ya no dependen de `ObjectMapper` |
| P-05 | Ids de estado `1` y `4` escritos a mano en JPQL | Replace Magic Number with Symbolic Constant | Usar `AppointmentStatus.SCHEDULED` y `COMPLETED` en las consultas | Media | Integrante encargado de backend | Consultas sin números mágicos y ligadas a las constantes |

---

## 2. Orden recomendado en v1

```text
1. P-05  (independiente, pequeño, calienta motores)
2. P-04  (independiente)
3. P-02  ─┐
4. P-03  ─┼─> reducen create()
5. P-01  ─┘   (se completa al final, cuando ya es más corto)
```

**Por qué este orden:**

- **P-05 y P-04** no dependen de nada y tocan pocas líneas. Permiten practicar el ciclo "prueba → refactor → prueba" con bajo riesgo.
- **P-02 antes que P-01:** `validateOrThrow` elimina 4 bloques de `create` y `reschedule`. Después extraer el resto es más fácil.
- **P-03 antes que P-01:** al mover la regla de sala a la cadena, el `if` desaparece de `create`.
- **P-01 al final:** solo queda extraer la carga de catálogos, la revalidación y la publicación del evento.

**Regla para cada paso:**

1. Correr `.\mvnw.cmd clean test` desde `backend/` **antes** del cambio y registrar el total del commit de partida. La suite de v1 tenía 41 pruebas.
2. Hacer **una** refactorización.
3. Correr las pruebas otra vez. Deben seguir pasando las mismas.
4. Hacer un commit pequeño (por ejemplo, `refactor: extrae validateOrThrow en AppointmentService`).

---

## 3. Detalle por problema en el plan original

### P-05 — Números mágicos en JPQL

| Campo | Contenido |
|---|---|
| 1. ID | P-05 |
| 2. Problema | Ids de estado escritos a mano en las consultas |
| 3. Code Smell | Magic Numbers |
| 4. Técnica | Replace Magic Number with Symbolic Constant |
| 5. Justificación | Las constantes ya existen en `AppointmentStatus`; solo falta usarlas. Es el caso exacto del catálogo. |
| 6. Solución propuesta | En `AppointmentRepository`, reemplazar `IN (1, 4)` y `= 1` por referencias a `AppointmentStatus.SCHEDULED` y `AppointmentStatus.COMPLETED`. **Opción A:** nombre completo de la constante dentro del JPQL (Hibernate 6 lo soporta). **Opción B:** recibir los estados como parámetro desde un método `default` del repositorio. Elegir A si compila y la consulta se valida al arrancar; si no, B. |
| 7. Actividades | 1) Correr las pruebas. 2) Cambiar `findOverlapping`. 3) Cambiar `countScheduledByPatient`. 4) Levantar la app con MySQL (Docker) y comprobar que arranca. Hibernate valida el JPQL al iniciar. 5) Correr las pruebas. |
| 8. Clases o métodos | `AppointmentRepository.findOverlapping`, `AppointmentRepository.countScheduledByPatient` |
| 9. Prioridad | Media |
| 10. Responsable | Integrante encargado de backend |
| 11. Dependencias | Ninguna |
| 12. Resultado esperado | Ningún número de estado escrito a mano en el repositorio |
| 13. Criterio de éxito | `grep "status.id IN (1" ` y `grep "status.id  = 1"` no encuentran nada; la app arranca; las 41 pruebas pasan; agendar una cita solapada sigue dando 409. |

**Comportamiento que debe conservarse:** solo las citas SCHEDULED y COMPLETED ocupan horario, y el límite cuenta solo las SCHEDULED.
**Pruebas que lo verifican:** `OverlapValidatorTest` y `PatientLimitValidatorTest` simulan el repositorio, así que **no** prueban el JPQL. Por eso es obligatorio verificarlo al arrancar la app (actividad 4).

---

### P-04 — `toJson` duplicado

| Campo | Contenido |
|---|---|
| 1. ID | P-04 |
| 2. Problema | Serialización del payload de auditoría copiada en `AppointmentService` y `PatientService` |
| 3. Code Smell | Duplicated Code |
| 4. Técnica | Extract Class + Move Method |
| 5. Justificación | No hay superclase común (Pull Up Method no aplica). Un componente inyectable sigue el estilo del proyecto. |
| 6. Solución propuesta | Crear la clase `AuditPayloadSerializer` (`@Component`) con el método `String toJson(Map<String, ?>)`, copiando el comportamiento actual: si falla, escribe un `warn` y devuelve `"{}"`. Inyectarla en ambos servicios y borrar sus `toJson` privados y el campo `ObjectMapper`. |
| 7. Actividades | 1) Crear la clase. 2) Agregar una prueba unitaria propia (mapa normal y mapa que no se puede serializar). 3) Cambiar `AppointmentService`. 4) Cambiar `PatientService`. 5) Ajustar el constructor de `AppointmentServiceTest`, que hoy recibe `new ObjectMapper()`. 6) Correr las pruebas. |
| 8. Clases o métodos | `AppointmentService.toJson`, `PatientService.toJson`, nueva `AuditPayloadSerializer`, `AppointmentServiceTest.setUp` |
| 9. Prioridad | Media |
| 10. Responsable | Integrante encargado de backend |
| 11. Dependencias | Ninguna. Conviene hacerlo antes de P-01 porque `create` usa `toJson`. |
| 12. Resultado esperado | Una sola implementación de la serialización |
| 13. Criterio de éxito | `grep "private String toJson"` → 0 resultados; las 41 pruebas más las nuevas pasan; `audit_log` sigue guardando el mismo JSON. |

---

### P-02 — Validación duplicada

| Campo | Contenido |
|---|---|
| 1. ID | P-02 |
| 2. Problema | `ValidationContext` construido 3 veces y bloque validar-lanzar repetido 4 veces |
| 3. Code Smell | Duplicated Code |
| 4. Técnicas | Extract Method; Introduce Parameter Object (completar `ValidationContext`) |
| 5. Justificación | La duplicación está dentro de una sola clase. Extract Method es suficiente y no cambia la API. |
| 6. Solución propuesta | a) `private void validateOrThrow(ValidationContext ctx)`: corre la cadena y lanza `BusinessRuleException` si hay errores. b) Un método que reciba la cita original, el nuevo inicio y el id a excluir, y construya el contexto de reprogramación. En `reschedule` se llamaría dos veces, una con `original.getId()` y otra con `saved.getId()`. c) Opcional: mover `buildContext` y el método anterior como fábricas estáticas de `ValidationContext`. |
| 7. Actividades | 1) Correr las pruebas. 2) Extraer `validateOrThrow` y reemplazar los 4 bloques; en los 2 bloques posteriores al guardado, conservar el `log.warn` de TOCTOU. 3) Extraer el constructor del contexto de reprogramación. 4) Correr las pruebas. |
| 8. Clases o métodos | `AppointmentService.create`, `reschedule`, `buildContext`; opcionalmente `ValidationContext` |
| 9. Prioridad | Alta |
| 10. Responsable | Integrante encargado de backend |
| 11. Dependencias | Ninguna. Facilita P-01. |
| 12. Resultado esperado | 1 método para validar y 1 constructor por tipo de contexto |
| 13. Criterio de éxito | `ValidationContext.builder()` aparece como máximo 2 veces en `AppointmentService`; `throw new BusinessRuleException(errors)` aparece solo dentro de `validateOrThrow`; las pruebas pasan. |

**Pruebas que verifican que no cambió el comportamiento:**
- `create_horarioConConflictos_lanzaBusinessRuleExceptionYNoGuarda`
- `reschedule_horarioOcupado_lanzaBusinessRuleExceptionYNoArchivaOriginal`
- `reschedule_horarioLibre_archivaOriginalYCreaNuevaCita`
- `create_conDatosValidos_guardaCitaProgramadaYPublicaEvento`

---

### P-03 — Regla sala ↔ terapeuta fuera de la cadena

| Campo | Contenido |
|---|---|
| 1. ID | P-03 |
| 2. Problema | `check` no aplica la regla de sala que sí aplica `create` |
| 3. Code Smell | Lógica de negocio mal ubicada (cercano a Feature Envy). No hay un nombre exacto en el catálogo. |
| 4. Técnicas | Extract Class (nuevo validador) + Move Method |
| 5. Justificación | La cadena está diseñada para crecer agregando `@Component`s. Así la regla se aplica en `check`, `create` y `reschedule` sin duplicar código. |
| 6. Solución propuesta | Crear `domain/validation/rules/TherapistRoomValidator` (`@Component`, `@Order(5)`) que use `TherapistRepository`, busque el terapeuta por `ctx.getTherapistId()` y, si `therapist.getRoom().getId()` no coincide con `ctx.getRoomId()`, devuelva `ValidationError.of("room", "La sala no corresponde al terapeuta seleccionado.")`. Borrar el `if` de `create` (líneas 85–90). |
| 7. Actividades | 1) Escribir `TherapistRoomValidatorTest` **primero**, con tres casos: misma sala (normal), sala distinta (error) y terapeuta sin sala o inexistente (error o límite, según se decida). 2) Crear el validador. 3) Borrar el `if` de `create`. 4) Revisar `AppointmentServiceTest`: usa una cadena con un validador simulado, así que no se rompe. 5) Probar a mano que `POST /api/appointments/check` con una sala equivocada ya devuelve el error. |
| 8. Clases o métodos | `AppointmentService.create`, `AppointmentService.check` (sin cambios de código, pero cambia su resultado), nuevo `TherapistRoomValidator` |
| 9. Prioridad | Alta |
| 10. Responsables | Integrante encargado de backend; integrante encargado de pruebas (para la prueba nueva) |
| 11. Dependencias | Ninguna técnica. Hacerlo antes de P-01. |
| 12. Resultado esperado | `check` y `create` devuelven los mismos errores para la misma solicitud |
| 13. Criterio de éxito | Pruebas nuevas en verde; `create` ya no contiene `getRoom().getId().equals`; con sala equivocada, `check` responde con el error `room` y `create` con 409. |

**Decisión a tomar al implementar:** en `reschedule` el terapeuta y la sala vienen de la cita original, así que el validador nuevo siempre pasará. Es correcto, pero cuesta una consulta extra. Se acepta por simplicidad.

---

### P-01 — `create` largo

**Implementación en v2.** Diego extrajo `revalidateAfterWrite` en P-02. Alfredo reutilizó ese método y extrajo `loadCatalogs` (11 líneas) y `publishCreated` (6 líneas). El método `create` quedó en 18 líneas, contando desde la firma hasta la llave de cierre y excluyendo las líneas en blanco. La ficha siguiente conserva la distribución de tareas propuesta en v1.

| Campo | Contenido |
|---|---|
| 1. ID | P-01 |
| 2. Problema | `create` hace 7 tareas en 43 líneas |
| 3. Code Smell | Long Method |
| 4. Técnica | Extract Method |
| 5. Justificación | Pocas variables locales y sin estado compartido. Replace Method with Method Object sería excesivo. |
| 6. Solución propuesta | Después de P-02, P-03 y P-04, extraer: a) un método que cargue paciente, terapeuta, sala y tipo de sesión, devolviéndolos en un `record` privado; b) un método que revalide tras guardar, con el `flush` y el `log.warn` TOCTOU; c) un método que publique el evento `Created`. `create` quedaría: cargar catálogos → validar → construir y guardar → revalidar → publicar → log. |
| 7. Actividades | 1) Correr las pruebas. 2) Extraer los métodos uno por uno, con un commit por extracción. 3) Correr las pruebas tras cada uno. |
| 8. Clases o métodos | `AppointmentService.create` (y posiblemente `reschedule`, que puede reutilizar el método de revalidación) |
| 9. Prioridad | Alta |
| 10. Responsable | Desarrollador responsable del módulo de citas |
| 11. Dependencias | **Depende de P-02, P-03 y P-04.** |
| 12. Resultado esperado | `create` de unas 15 líneas que se lee como el caso de uso |
| 13. Criterio de éxito | `create` ≤ 20 líneas; ningún método nuevo pasa de 15 líneas; las 3 pruebas de `create` en `AppointmentServiceTest` pasan sin cambios. |

---

## 4. Pruebas previstas y resultados

| Cambio | Cobertura prevista en v1 | Prueba nueva sugerida en v1 |
|---|---|---|
| P-05 | `OverlapValidatorTest`, `PatientLimitValidatorTest` + arranque de la app | — (el JPQL se valida al iniciar) |
| P-04 | `AppointmentServiceTest` (las 7) | `AuditPayloadSerializerTest` |
| P-02 | `AppointmentServiceTest` (las 7) | — |
| P-03 | `AppointmentServiceTest` | `TherapistRoomValidatorTest` |
| P-01 | Las 3 pruebas de `create` de `AppointmentServiceTest` | — |

En v2, P-03 agregó cinco pruebas (41 → 46) y P-04 agregó dos (46 → 48). `AppointmentServiceTest` pasó de siete a ocho casos. Cuatro cubren `create`: los tres originales y el caso de terapeuta inexistente agregado en P-03. En la rama P-01, la ejecución sobre `4b68851` terminó con 48 pruebas en 10 clases, cero fallos, cero errores y cero omitidas. [Cobertura y comparación por entrega](../08_unit_testing/pruebas_unitarias.md)

Para cerrar la verificación de P-01 queda registrar desde el frontend las operaciones de agendar, cancelar y reprogramar sobre una copia limpia. [Criterios de P-01](https://github.com/ALEXANDER242164/Agenda_de_citas-construccion/issues/8)

## 5. Después de la versión 2

- Completar el enlace de P-01 en el [inventario v2](desglose_problemas.md#soluciones-de-v2) cuando se abra el PR y actualizar su estado cuando se fusione.
- Hacer un nuevo análisis. Candidatos ya detectados: `NotFoundException` usado para autenticación (404 en lugar de 401), `setStatus` público en `Appointment` y cadenas sueltas para los tipos de error y las acciones de auditoría.
