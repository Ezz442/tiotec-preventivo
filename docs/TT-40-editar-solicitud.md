# TT-40 · Editar solicitudes (PUT)

En el detalle de una solicitud **pendiente**, **Editar solicitud** abre un formulario con el alias y la categoría.
Los datos se leen con `GET /api/solicitudes/{id}` (el alias solo lo guarda el servicio) y se guardan con
`PUT /api/solicitudes/{id}`. Room se actualiza con la respuesta y se muestra un Snackbar.

Si la solicitud ya no está pendiente, el formulario no se muestra y el servicio rechaza el cambio.

Pruebas: `EditarSolicitudViewModelTest`.
