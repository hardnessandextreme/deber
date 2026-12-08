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
