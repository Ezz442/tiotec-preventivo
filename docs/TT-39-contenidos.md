# TT-39 · Validación unificada y gestión de contenidos

## Validación

La regla de respuesta obligatoria pasó de `EvaluacionViewModel` a `ValidadorFormularios`, junto con las reglas del
formulario de contenidos. Los recordatorios siguen en `ValidadorRecordatorio`.

## Gestión de contenidos (solo administrador)

Perfil → **Gestión de contenidos**: crear, editar y eliminar (con confirmación). Aparecen en **Aprende** y respetan
el filtro por categoría. Los contenidos que vienen con la app no se editan.

| Campo | Regla |
|---|---|
| Categoría | Obligatoria |
| Título | 3 a 60 caracteres |
| Resumen | 10 a 120 caracteres |
| Texto | 20 a 1000 caracteres |

Se guardan en Room (tabla `contenido`, base versión 3 con migración 2 → 3), por lo que **solo se ven en el teléfono
donde se crearon**.

## Pruebas

`ValidadorContenidoTest`, `ContenidosAdminViewModelTest`, `AccesoPorRolTest`.
