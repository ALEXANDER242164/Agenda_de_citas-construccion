# Pruebas unitarias del backend

Pruebas automatizadas con **JUnit 5**, **Mockito** y **AssertJ** (incluidos en
`spring-boot-starter-test`) sobre la lógica principal del backend.

- **Ubicación:** `backend/src/test/java/mx/clinica/cambranes/agenda/`
- **Entrega 2 (v1).** Pasaron 41 pruebas en 8 clases.
- **Rama P-01, 2 de diciembre de 2026.** Pasaron 48 pruebas en 10 clases en el commit `4b68851`.
- **Requisitos:** JDK 17 o superior (probado con JDK 17 y JDK 25). No hace falta tener Maven instalado.

---

## 1. Cómo ejecutarlas

### Opción A: VS Code (panel *Testing*)

1. Instala la extensión **Extension Pack for Java** (`vscjava.vscode-java-pack`).
   VS Code la sugiere sola al abrir el repo, porque está en `.vscode/extensions.json`.
2. Abre en VS Code la **carpeta raíz del repositorio**.
3. Espera a que termine de cargar el proyecto Maven. En la barra inferior aparece
   `Java: Ready`. La primera vez tarda unos minutos porque descarga las dependencias.
4. Abre el panel **Testing** (el ícono del matraz 🧪 en la barra lateral izquierda).
5. Despliega `agenda-backend`. Ahí aparecen todas las clases de prueba.
6. Usa ▶ **Run Tests** para ejecutarlas todas, o el ▶ de una clase o método para
   ejecutar solo esa parte. Las pruebas que pasan se marcan con ✔ verde.

También puedes abrir cualquier archivo `*Test.java` y dar clic en el ▶ que
aparece junto a cada método o clase.

### Opción B: terminal (igual que en la revisión)

Desde la carpeta `backend/`:

```powershell
# Windows (PowerShell o CMD)
.\mvnw.cmd clean test

# macOS / Linux / Git Bash
./mvnw clean test
```

Resultado de la ejecución en `4b68851`:

```
[INFO] Tests run: 48, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

El *wrapper* (`mvnw`) descarga Maven 3.9.9 la primera vez; después ya no hace falta red.

Si aparece el error `TestEngine with ID 'junit-jupiter' failed to discover tests`,
quedaron clases compiladas viejas en `target/` (por ejemplo, de VS Code). Se arregla con:

```powershell
.\mvnw.cmd clean test
```

Para correr una sola clase:

```powershell
.\mvnw.cmd test -Dtest=AppointmentServiceTest
```

---

## 2. Qué se prueba y tipos de caso

La tabla recoge los casos normales, límite y de error de las 10 clases de la rama P-01.

| Clase de prueba | Qué valida | RF / RNF | Normal | Límite | Error |
|---|---|---|---|---|---|
| `AppointmentServiceTest` (8) | Crear, cancelar y reprogramar citas | RF-01, RF-03, RF-08, RF-09 | Crear una cita válida, cancelar una programada y reprogramar a horario libre | — | Paciente o terapeuta inexistente al crear, horario ocupado al crear o reprogramar, cancelación de una cita ya cancelada |
| `CreateAppointmentRequestValidationTest` (3) | Reglas de entrada para agendar | RF-01 | Solicitud completa y válida | Cuota 0 | Cuota negativa |
| `WorkingHoursValidatorTest` (8) | Horario laboral L-V 09:00–17:30 | RF-03 | Cita en día y hora hábil | Inicio 09:00 exacto; fin 17:30 exacto | Sábado, domingo, antes de las 09:00, después de las 17:30, inicio posterior al fin |
| `OverlapValidatorTest` (5) | Solapes de terapeuta, sala y paciente | RF-03 | Sin solape | — | Solape de terapeuta, de sala, de paciente y de terapeuta + sala a la vez |
| `PatientLimitValidatorTest` (3) | Máximo 3 citas activas por paciente | RF-01, RF-05 | 2 citas: se acepta; sin paciente no valida | 3 citas (justo en el máximo): se rechaza | — |
| `AppointmentStateTest` (8) | Patrón State: transiciones de una cita | RF-08, RF-09 | Programada → cancelada / finalizada / reprogramada | Resolver cada estado conocido | Cancelar cancelada, completar completada, reprogramar reprogramada, estado desconocido |
| `AppointmentFactoryTest` (5) | Construcción de citas (Factory) | RF-01, RF-08 | Calcula fin según duración; comentarios nulos; reprogramación hereda recursos | Duración 15 y 240 minutos | — (la entrada ya se valida en el request) |
| `AppointmentValidationChainTest` (2) | Cadena de validadores | RF-03 | Acumula errores de todos los validadores | Cadena sin validadores | — |
| `TherapistRoomValidatorTest` (4) | Sala asignada al terapeuta | RF-01, RF-03, RF-14 | La sala coincide | Si el terapeuta no existe, el validador devuelve una lista vacía | Sala distinta o terapeuta sin sala asignada producen el error `room` |
| `AuditPayloadSerializerTest` (2) | Serialización del contenido de auditoría | RNF-04, RNF-14 | Un mapa válido produce el JSON esperado | — | Si falla la serialización, registra un aviso y devuelve `{}` |

> Los números entre paréntesis indican cuántas pruebas tiene cada clase.

---

## 3. Convenciones

- **Nombres:** `escenario_resultadoEsperado`, por ejemplo
  `cuotaNegativa_esRechazada` o `create_pacienteInexistente_lanzaNotFoundExceptionYNoGuarda`.
- **Independencia:** cada prueba crea sus propios objetos y mocks en `@BeforeEach`.
  No comparten estado ni dependen del orden de ejecución.
- **Sin base de datos:** los repositorios se simulan con Mockito, así que las
  pruebas son rápidas y no necesitan MySQL ni Docker.
- **Implementaciones reales cuando se puede:** el patrón State, la Factory y la
  cadena de validación se usan con sus clases reales. Solo se simula el acceso a datos.

## 4. Comparación de la suite por entrega

| Etapa | Clases | Pruebas | Qué cambió y dónde consultar la evidencia |
|---|---:|---:|---|
| Entrega 2 (v1) | 8 | 41 | Se corrigieron y renombraron 26 pruebas existentes y se agregaron 15. |
| P-03 | 9 | 46 | Se agregaron los cuatro casos de `TherapistRoomValidatorTest` y el caso de terapeuta inexistente al crear una cita. [PR #11](https://github.com/ALEXANDER242164/Agenda_de_citas-construccion/pull/11) |
| P-04 | 10 | 48 | Pasaron 46 antes del cambio y 48 después de agregar los dos casos de `AuditPayloadSerializerTest`. [Resultados de ambas ejecuciones](../12_refactoring_P-04/README.md) |
| P-01, rama de trabajo | 10 | 48 | En `4b68851` se ejecutó la suite existente. Pasaron las cuatro pruebas de `create`, incluidas las tres del criterio original y la agregada en P-03. |

Diego documentó las ejecuciones anterior y posterior a P-02 y las verificaciones de reprogramación en horario libre y ocupado. P-02 conservó las pruebas existentes. [Evidencia de P-02 en el PR #15](https://github.com/ALEXANDER242164/Agenda_de_citas-construccion/pull/15)
