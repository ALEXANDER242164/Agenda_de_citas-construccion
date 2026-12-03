# 09 · Análisis para refactorización

Esta carpeta conserva el diagnóstico de la primera versión del backend y registra cómo se resolvieron en v2 los cinco problemas priorizados.

## Documentos

| Documento | Contenido |
|---|---|
| [Análisis del sistema](analisis_sistema.md) | Arquitectura, módulos, pruebas y problemas observados en v1. |
| [Desglose de problemas](desglose_problemas.md) | Inventario v1 con evidencia, técnica y prioridad. La tabla de v2 identifica la solución, el responsable, el commit y el PR de cada problema. |
| [Plan de refactorización](plan_refactorizacion.md) | Propuesta original, dependencias y resultado de la implementación de P-01 a P-05. |
| [Pruebas unitarias](../08_unit_testing/pruebas_unitarias.md) | Cobertura por clase y evolución de la suite de 41 a 48 pruebas. |

## Cómo leerlos

1. Empieza por el análisis del sistema para conocer el punto de partida de v1.
2. Busca el ID del problema en el desglose y consulta en el plan el motivo de la técnica elegida.
3. Para revisar el resultado, sigue el PR de la tabla de soluciones de v2 y consulta las pruebas unitarias.

## Importante

- La referencia histórica de v1 es `f145115`, según el análisis original. Al 2 de diciembre de 2026, P-02 a P-05 están en `main` y P-01 está implementado en su rama, con el enlace al PR pendiente.
- El inventario de problemas **no es definitivo**. Después de cada refactorización se hará un nuevo análisis. Los problemas anteriores se conservan con su ID y se marca su estado (identificado, solucionado o pendiente).
