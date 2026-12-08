# UEES UCOM304 - Semana 7 - Proyecto base Java/JUnit 5

Caso mínimo para practicar **Verificación y Validación** sobre un Sistema de Gestión de Tutorías.

## Requisitos
- Java 17 o superior
- Maven 3.9 o superior

## Ejecutar
```bash
mvn test
```

## Reglas implementadas
- RF03: reservar solo si el horario existe y está disponible.
- RF04: cancelar una reserva activa y liberar el horario.
- RN01: un horario no puede mantener más de una reserva activa.
- RN02: una reserva cancelada no puede cancelarse nuevamente.

## Actividad del estudiante
1. Ejecutar las pruebas existentes.
2. Relacionar cada prueba con un criterio Given-When-Then.
3. Implementar los TODO del archivo `ServicioReservaTest.java`.
4. Agregar al menos un caso negativo adicional.
5. Conservar evidencia de `mvn test`.

## Importante
Este proyecto es deliberadamente pequeño para facilitar pruebas unitarias aisladas. No incluye Spring Boot ni base de datos real porque el objetivo de la Semana 7 es comprender V&V, testabilidad, criterios de aceptación, evidencia y defectos.

---

## Desarrollo del estudiante (Jonathan Quinte, Semana 7)

### Pruebas agregadas
| Caso | Prueba JUnit | Regla |
|------|--------------|-------|
| CP-01 | `debeReservarCuandoHorarioEstaDisponible` | RF03 |
| CP-02 | `debeRechazarReservaSiHorarioEstaOcupado` | RF03 / RN01 |
| CP-03 | `debeCancelarReservaYliberarHorario` | RF04 |
| CP-04 | `debeRechazarCancelarDosVecesLaMismaReserva` (TODO 1) | RN02 |
| CP-05 | `debeRechazarReservaSiHorarioNoExiste` (TODO 2) | RF03 |
| CP-06 | `debeRechazarHorarioVacio` (TODO 3, parametrizada) | RF03 |
| Reto | `debeRechazarEstudianteVacio`, `debeRechazarDisponibilidadConHorarioIdVacio`, `debeRechazarReservaConEstudianteOHorarioVacio` | IDs no nulos ni vacíos |
| Act. 3 | `debePermitirReservarHorarioLiberadoTrasCancelacion` | RF03 / RN01 |
| Act. 3 | `noDebePermitirDosReservasActivasSiElHorarioSeVuelveAPublicar` | RN01 (DEF-01) |

### Historial rojo → verde
| Commit | Paso | Resultado de `mvn test` |
|--------|------|-------------------------|
| `186d6d8` | Proyecto base sin cambios | 6 pruebas, 0 fallos |
| `65a738f` | Pruebas de la Actividad 2 (reto en rojo) | 21 pruebas, 8 fallos |
| `effddf2` | Validación de IDs en `Disponibilidad` y `Reserva` | 21 pruebas, 0 fallos |
| `e2d90c7` | CP-05 expone DEF-01 (dos reservas activas en un horario re-publicado) | 23 pruebas, 1 fallo |
| `924a8e9` | `ReservaRepository.existeActivaParaHorario` corrige DEF-01 | 23 pruebas, 0 fallos |

Para reproducir un paso: `git checkout <commit>` y `mvn test`.

### Evidencias
- `evidencias/0X-*.txt`: salida completa de `mvn test` de cada paso.
- `evidencias/captura-0X-*.png`: captura de la consola de cada ejecución.
- `modelos/`: diagramas UML (PlantUML y PNG) de casos de uso, clases y secuencia, versiones 1.0 y 1.1.

---

## Desarrollo del estudiante (Jonathan Quinte, Semana 8)

### Cambios
- **DEF-02 (Actividad 3):** dos solicitudes simultáneas sobre el mismo horario podían quedar ACTIVAS, porque verificar y crear la reserva no era atómico. `reservar`, `aprobar`, `rechazar` y `cancelar` ahora son `synchronized`. Con base de datos real habría que usar una restricción única o un bloqueo transaccional.
- **CR-08 (Actividad 2):** una tutoría solicitada con menos de 2 h de anticipación queda `PENDIENTE_APROBACION` hasta que el Coordinador Académico la aprueba (pasa a `ACTIVA`) o la rechaza (pasa a `RECHAZADA` y el horario se libera). Con exactamente 2:00 o más se confirma directo. `ServicioReserva` recibe un `Clock` para que las pruebas usen un "ahora" fijo.
- `ACTIVA` conserva el papel de "confirmada" para no romper RF04 ni las aserciones de las pruebas anteriores; en las pruebas viejas solo cambió el dato de entrada (`Disponibilidad` ahora lleva hora de inicio).

### Pruebas agregadas
| Caso | Prueba JUnit | Criterio |
|------|--------------|----------|
| CP-07 | `soloUnaDeDosReservasSimultaneasQuedaActiva` | RF03 / RN01 (DEF-02) |
| CP-08 | `anticipacionDefineSiLaReservaRequiereAprobacion` (119, 120 y 121 min) | CA03-03, CA03-04, CA03-05 |
| CP-09 | `coordinadorApruebaReservaPendienteYQuedaActiva` | CA03-06 |
| CP-10 | `coordinadorRechazaReservaPendienteYLiberaHorario` | CA03-07 |
| CP-11 | `reservaPendienteBloqueaElHorarioParaOtroEstudiante` | CA03-08 |
| CP-12 | `soloElCoordinadorPuedeAprobar` (ESTUDIANTE, DOCENTE) | Seguridad |
| CP-13 | `estudiantePuedeCancelarReservaPendiente` | Cancelación |
| CP-14 | `noSePuedeAprobarUnaReservaYaConfirmada` | Estados válidos |

### Historial
| Commit | Paso | Resultado de `mvn test` |
|--------|------|-------------------------|
| `89d3b7e` | CP-07 expone DEF-02 | 24 pruebas, 1 fallo |
| `5ed94cb` | Operaciones atómicas corrigen DEF-02 | 24 pruebas, 0 fallos |
| `ec41864` | CR-08 con pruebas de frontera y regresión | 34 pruebas, 0 fallos |
| (sin commit) | Mutante: `<` cambiado por `<=` en `requiereAprobacion` | 34 pruebas, 1 fallo (caso 2:00) |

Evidencias: `evidencias/05` a `08` (texto y captura de consola). Modelos: `modelos/clases_v12` y `modelos/sec_v12`.
