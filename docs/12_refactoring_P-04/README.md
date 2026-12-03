# 12 · Refactorización P-04: serialización de auditoría y Javadoc de la entrega

Registro de cómo se resolvió el issue **ISS04 · P-04**: qué se cambió, cómo se comprobó que el comportamiento no cambió y en qué estado queda el Javadoc. El problema original está en [Desglose de problemas › P-04](../09_refactoring_analysis/desglose_problemas.md).

| Dato | Valor |
|---|---|
| Code Smell | Duplicated Code |
| Técnica | Extract Class y Move Method |
| Rama | `refactor/P-04-serializacion-javadoc` |
| Commit base | `f9761f0` (`main`, merge del PR #15) |
| Documentos | Este README e [Inventario de Javadoc pendiente](inventario_javadoc.md) |
| HTML del Javadoc | [`docs/11_javadoc/index.html`](../11_javadoc/index.html) |

---

## 1. Cambio de código

### Antes

`AppointmentService` y `PatientService` tenían el mismo método privado `toJson(Map<String, ?>)`. Ambos dependían de `ObjectMapper` solo para usar ese método.

### Después

| Archivo | Cambio |
|---|---|
| `service/AuditPayloadSerializer.java` (nuevo) | `@Component` con `public String toJson(Map<String, ?> data)`. Contiene el mismo `try/catch` que antes: ante `JsonProcessingException` registra un `warn` con el mismo mensaje (`No se pudo serializar payload de auditoria: …`) y devuelve `"{}"`. Tiene Javadoc en la clase y en el método. |
| `service/AppointmentService.java` | Se quitó el `toJson` privado, el campo `ObjectMapper` y los imports de Jackson. Recibe `AuditPayloadSerializer` por constructor, en la misma posición que antes ocupaba `ObjectMapper`. Las cuatro llamadas (`create`, `cancel`, `complete` y `reschedule`) usan `auditPayloadSerializer.toJson(...)`. |
| `service/PatientService.java` | Mismo cambio, para la llamada de `create`. |
| `test/.../AppointmentServiceTest.java` | En `setUp` se pasa `new AuditPayloadSerializer(new ObjectMapper())` en lugar de `new ObjectMapper()`. |
| `test/.../AuditPayloadSerializerTest.java` (nuevo) | Dos casos. Se describen en la sección 2. |

No cambia ningún payload: los mapas se arman igual que antes y se serializan con el mismo `ObjectMapper` de Spring, inyectado ahora en el componente.

`ObjectMapper` ya no aparece en ninguno de los dos servicios:

```text
grep "ObjectMapper|JsonProcessing|private String toJson" AppointmentService.java PatientService.java
→ sin coincidencias
```

---

## 2. Pruebas

Se ejecutó `.\mvnw.cmd clean test` desde `backend/` antes y después del cambio, con JDK 25.0.2 y Maven 3.9.9 (wrapper).

| Ejecución | Código | Resultado |
|---|---|---|
| Antes | `f9761f0` | `Tests run: 46, Failures: 0, Errors: 0, Skipped: 0` · `BUILD SUCCESS` (54 s) |
| Después | `f9761f0` + cambios de P-04 | `Tests run: 48, Failures: 0, Errors: 0, Skipped: 0` · `BUILD SUCCESS` (33 s) |

> El issue indica una línea base de 41 pruebas. En `f9761f0` hay 46, porque P-03 agregó 5: los cuatro casos de `TherapistRoomValidatorTest` (`7d6b1ba`) y `create_terapeutaInexistente_lanzaNotFoundExceptionYNoGuarda` (`8a56de4`).

Pruebas nuevas en `AuditPayloadSerializerTest`:

| Prueba | Qué comprueba |
|---|---|
| `toJson_mapaValido_devuelveJsonEsperado` | `toJson(Map.of("folio", "PAC-0001"))` devuelve exactamente `{"folio":"PAC-0001"}`. |
| `toJson_falloDeSerializacion_registraWarnYDevuelveObjetoVacio` | Con `toJson(Map.of("x", new Object()))`, Jackson lanza `InvalidDefinitionException`, que es subclase de `JsonProcessingException`. El método devuelve `"{}"`. La prueba verifica con `OutputCaptureExtension` (incluida en spring-boot-starter-test) que se registró un `WARN` con el mensaje `No se pudo serializar payload de auditoria`. No se usa mock de `ObjectMapper`. |

Salida real del caso de fallo:

```text
WARN mx.clinica.cambranes.agenda.service.AuditPayloadSerializer -- No se pudo serializar payload de auditoria:
No serializer found for class java.lang.Object and no properties discovered to create BeanSerializer ...
```

---

## 3. Comparación de `audit_logs` antes y después

### Procedimiento

1. Se levantó un **MySQL 8.4 temporal** en Docker, en el puerto 3317 y sin volumen persistente, con las mismas variables que `docker/docker-compose.yml`. No se tocó el volumen `mysql_data` del proyecto.
2. Se empaquetaron dos JAR con `.\mvnw.cmd -DskipTests package`: uno de `f9761f0` (antes) y otro con los cambios de P-04 (después).
3. Para cada JAR se recreó la base vacía (Flyway aplica `V1` y `V2`), se arrancó el backend y se ejecutó el mismo escenario por la API REST con la sesión de `secretaria@clinica.mx`:
   1. alta de paciente (`POST /api/patients`);
   2. crear la cita 1 y cancelarla (`POST /api/appointments`, `POST /{id}/cancel`);
   3. crear la cita 2 y finalizarla (`POST /{id}/complete`);
   4. crear la cita 3 y reprogramarla (`POST /{id}/reschedule`).
4. Después se consultó:

   ```sql
   SELECT entity_type, action, payload FROM audit_logs ORDER BY id;
   ```

5. La comparación revisó, fila por fila, `entity_type`, `action` y el `payload` **interpretado como JSON**: mismas claves y mismos valores. No se compararon `id`, `entity_id` ni `performed_at`, porque no están en la consulta. **No se comparó como texto**, porque MySQL reordena las claves de las columnas `JSON`. Por ejemplo, el servicio inserta `patientId` antes que `startAt` (`LinkedHashMap`), pero MySQL devuelve `{"startAt": …, "patientId": …}`.

### Resultado

Antes y después de la refactorización la consulta devolvió las mismas filas:

| # | Acción del escenario | `entity_type` | `action` | `payload` (antes = después) | Resultado |
|---:|---|---|---|---|---|
| 1 | Alta de paciente | patient | CREATE | `{"folio": "PAC-0006"}` | Igual |
| 2 | Creación de cita | appointment | CREATE | `{"startAt": "2027-01-11T09:00", "patientId": 6}` | Igual |
| 3 | Cancelación | appointment | CANCEL | `{"reason": "Prueba de cancelacion P-04"}` | Igual |
| 4 | Creación de cita | appointment | CREATE | `{"startAt": "2027-01-11T10:00", "patientId": 6}` | Igual |
| 5 | Finalización | appointment | UPDATE | `{"newStatus": "COMPLETED"}` | Igual |
| 6 | Creación de cita | appointment | CREATE | `{"startAt": "2027-01-11T11:00", "patientId": 6}` | Igual |
| 7 | Reprogramación | appointment | RESCHEDULE | `{"newStartAt": "2027-01-12T11:00", "newAppointmentId": 4}` | Igual |

Se cubren las cinco acciones con sus claves: creación (`patientId`, `startAt`), cancelación (`reason`), finalización (`newStatus`), reprogramación (`newAppointmentId`, `newStartAt`) y alta de paciente (`folio`). Las 7 filas tienen el mismo `action` y el mismo `payload`.

### Hallazgo: defecto anterior a este cambio (no se corrigió)

Con la configuración por defecto de MySQL 8.4, el **alta de paciente falla con HTTP 500 también en `f9761f0`**, antes de cualquier cambio de P-04:

```text
Column 'updated_at' cannot be null
[update patients set birth_date=?,email=?,folio=?,full_name=?,phone=?,updated_at=? where id=?]
```

**Causa.** En `Patient`, `updatedAt` está mapeado con `insertable = false`, pero sí se actualiza. `PatientService.create` guarda dos veces: primero inserta el paciente con folio `TMP` y después le asigna el folio `PAC-NNNN`. En el segundo `save`, Hibernate envía `updated_at = NULL`, y MySQL 8.4 lo rechaza porque `explicit_defaults_for_timestamp=ON` es el valor por defecto.

Este defecto no tiene relación con P-04 y no se corrigió aquí, para no salir del alcance. Para poder auditar el alta de paciente, las dos corridas se hicieron con el contenedor temporal arrancado con `--explicit-defaults-for-timestamp=OFF`. Así MySQL convierte ese `NULL` en la fecha actual. La condición fue la misma antes y después, así que la comparación sigue siendo válida. **Conviene abrir un issue aparte**, porque puede afectar a CP-RF01-01, CPS-01 y CP-RNF14-01 cuando se ejecuten con `docker compose`.

---

## 4. Javadoc

### 4.1 Inventario de faltantes de todo el backend

El inventario completo está en **[inventario_javadoc.md](inventario_javadoc.md)**. Resumen:

| Concepto | Cantidad |
|---|---:|
| Advertencias de `-Xdoclint:all` | 198 |
| Faltantes (`no comment`) | **144** |
| `use of default constructor` | 37 (29 son constructores de Lombok y quedan como limitación aceptada; 8 son constructores por defecto reales) |
| `no @param` / `no @return` en Javadoc que ya existe | 11 / 6 |

| Autor según `git blame` | Faltantes | Otras advertencias |
|---|---:|---:|
| Juan-Hernandez-Miranda (`c933d9d`, carga masiva del proyecto) | 129 | 42 |
| Gervi_67 (`ae235c1`) | 15 | 10 |
| Ronnie (`e6ecfe0`) | 0 | 1 (constructor de Lombok) |
| P-04 (este cambio) | 0 | 1 (constructor de Lombok) |

Pendiente: **acordar con Alfredo** quién documenta lo que llegó en la carga masiva `c933d9d` y las clases de Gervi_67, si ya no está en el equipo. Cada autor corrige su módulo en su PR, y el revisor marca la fila como verificada en el inventario. El procedimiento está en el mismo documento.

### 4.2 Revisión de Javadoc en los PR

Lista para revisar cada PR de la entrega:

- [ ] Las clases y los métodos públicos nuevos o modificados tienen Javadoc, con `@param`, `@return` y `@throws` cuando corresponde.
- [ ] La lógica compleja (TOCTOU, transiciones de estado, reglas de validación) tiene comentarios que explican **por qué** se hace así.
- [ ] No queda código comentado sin explicación.
- [ ] `.\mvnw.cmd javadoc:javadoc "-Ddoclint=all"` no muestra advertencias nuevas en los archivos del PR.

Estado de este PR: `AuditPayloadSerializer` documenta la clase y `toJson`. Se conservó el comentario que explica por qué se devuelve `"{}"`. No se agregó código comentado. En los servicios solo se eliminaron líneas, se cambió un campo privado y se ajustaron llamadas, así que no aparecen métodos públicos nuevos sin documentar.

### 4.3 Generación del HTML

Desde `backend/`:

```powershell
.\mvnw.cmd javadoc:javadoc "-Ddoclint=all,-missing"
```

- Las comillas son necesarias en PowerShell por la coma.
- El `pom.xml` no declara el plugin. Se usa `maven-javadoc-plugin` **3.6.3**, la versión que gestiona Spring Boot 3.3.4.
- La salida queda en `backend/target/site/apidocs/`, dentro de `target/`, que git ignora. Se copió completa a **`docs/11_javadoc/`**: 259 archivos.
- Resultado: `BUILD SUCCESS` y **0 advertencias** con `-missing`.
- Navegación verificada: `index.html` abre y se revisaron los **5844 enlaces relativos** del HTML, sin ninguno roto. `AuditPayloadSerializer` aparece en `allclasses-index.html` con su descripción y la de `toJson`.
- Los getters y constructores que genera Lombok no aparecen en el HTML. Es una limitación aceptada. Por la misma razón, el HTML muestra un constructor sin argumentos que no existe en las clases con `@RequiredArgsConstructor`. Ejemplo: `AuditPayloadSerializer()`, cuando el constructor real recibe `ObjectMapper`.
- Si `target/site/apidocs` ya existe, el plugin responde `Skipping javadoc generation, everything is up to date` y no regenera nada. Para generar otra vez, hay que borrar esa carpeta o ejecutar `clean` antes.

> **Importante:** este HTML es **preliminar**. Se generó sobre `f9761f0` más los cambios de P-04, como prueba de la generación. Según el issue, el HTML final se genera sobre el **commit candidato que comunique Alfredo** (dependencia de P-01). Cuando se conozca ese commit, hay que repetir el comando de arriba en ese commit y reemplazar el contenido de `docs/11_javadoc/`.

---

## 5. Aporte para la matriz de trazabilidad (Juan y Rolando)

Requisitos, métodos y casos de prueba que tocan este cambio. La matriz (`docs/05_final/traceability matrix.md`) no se modificó en este PR.

| RF / RNF | Métodos | Casos de prueba |
|---|---|---|
| RNF-14 Bitácora | `AuditPayloadSerializer#toJson` (nuevo); llamadas en `AppointmentService#create`, `#cancel`, `#complete`, `#reschedule` y `PatientService#create`; `AuditLogListener#onAppointmentEvent`, `#onPatientCreated` | **Caja negra:** CP-RNF14-01 (la comparación de la sección 3 sigue su escenario). **Unitarias:** `AuditPayloadSerializerTest#toJson_mapaValido_devuelveJsonEsperado`, `#toJson_falloDeSerializacion_registraWarnYDevuelveObjetoVacio` |
| RNF-04 Logs | `AuditPayloadSerializer#toJson` (registra un `warn` si falla la serialización) | **Unitarias:** `AuditPayloadSerializerTest#toJson_falloDeSerializacion_registraWarnYDevuelveObjetoVacio` |
| RF-01 Registrar cita | `AppointmentService#create` (payload `patientId`, `startAt`) | **Caja negra:** CP-RF01-01. **Unitarias:** `AppointmentServiceTest#create_conDatosValidos_guardaCitaProgramadaYPublicaEvento` |
| RF-05 Alta de paciente | `PatientService#create` (payload `folio`) | **Caja negra:** CP-RF01-01, CPS-01 |
| RF-08 Reprogramar cita | `AppointmentService#reschedule` (payload `newAppointmentId`, `newStartAt`) | **Caja negra:** CP-RF08-01. **Unitarias:** `AppointmentServiceTest#reschedule_horarioLibre_archivaOriginalYCreaNuevaCita` |
| RF-09 Cancelar cita | `AppointmentService#cancel` (payload `reason`) | **Caja negra:** CP-RF09-01. **Unitarias:** `AppointmentServiceTest#cancel_citaProgramada_cambiaAEstadoCanceladaYGuardaMotivo` |
| RF-10 Finalizar cita | `AppointmentService#complete` (payload `newStatus`) | **Caja negra:** CP-RF10-01 |
| RNF-03 Documentación | Javadoc HTML en `docs/11_javadoc/` | **Caja negra:** CP-RNF03-01 |

---

## 6. Pendientes fuera de este PR

| Pendiente | Responsable | Depende de |
|---|---|---|
| Regenerar el HTML en el commit candidato y reemplazar `docs/11_javadoc/` | Autor de P-04 | Commit candidato de P-01 (Alfredo) |
| Acordar quién documenta las clases de `c933d9d` y de Gervi_67 | Alfredo | — |
| Corregir los faltantes de cada módulo y marcarlos como verificados en el inventario | Cada autor y su revisor | Acuerdo anterior |
| Abrir un issue para el defecto de `updated_at` en el alta de paciente (sección 3) | Equipo | — |
