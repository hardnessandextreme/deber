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
