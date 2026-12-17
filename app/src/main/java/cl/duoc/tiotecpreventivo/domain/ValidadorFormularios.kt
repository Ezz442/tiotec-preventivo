package cl.duoc.tiotecpreventivo.domain

import cl.duoc.tiotecpreventivo.data.catalogo.Categoria
import cl.duoc.tiotecpreventivo.data.local.entity.ExperienciaDigital
import cl.duoc.tiotecpreventivo.data.local.entity.SistemaOperativo

/** Resultado de validar el formulario de perfil (TT-26). */
data class ValidacionPerfil(
    val aliasLimpio: String,
    val errorAlias: String? = null,
    val errorExperiencia: String? = null
) {
    val valida: Boolean get() = errorAlias == null && errorExperiencia == null
}

/** Resultado de validar el formulario de dispositivo (TT-26). */
data class ValidacionDispositivo(
    val nombreLimpio: String,
    val errorNombre: String? = null,
    val errorSistemaOperativo: String? = null
) {
    val valida: Boolean get() = errorNombre == null && errorSistemaOperativo == null
}

/** Resultado de validar el formulario de contenidos del administrador (TT-39). */
data class ValidacionContenido(
    val tituloLimpio: String,
    val resumenLimpio: String,
    val cuerpoLimpio: String,
    val errorCategoria: String? = null,
    val errorTitulo: String? = null,
    val errorResumen: String? = null,
    val errorCuerpo: String? = null
) {
    val valida: Boolean
        get() = errorCategoria == null && errorTitulo == null && errorResumen == null && errorCuerpo == null
}

/** Resultado de validar el formulario de edición de una solicitud (TT-40). */
data class ValidacionSolicitud(
    val aliasLimpio: String,
    val errorAlias: String? = null,
    val errorCategoria: String? = null
) {
    val valida: Boolean get() = errorAlias == null && errorCategoria == null
}

/** Resultado de validar el formulario de inicio de sesión (TT-36). */
data class ValidacionLogin(
    val correoLimpio: String,
    val errorCorreo: String? = null,
    val errorContrasena: String? = null
) {
    val valida: Boolean get() = errorCorreo == null && errorContrasena == null
}

/** Resultado de validar el formulario de registro (TT-36). */
data class ValidacionRegistro(
    val nombreLimpio: String,
    val correoLimpio: String,
    val errorNombre: String? = null,
    val errorCorreo: String? = null,
    val errorContrasena: String? = null,
    val errorRepetir: String? = null
) {
    val valida: Boolean
        get() = errorNombre == null && errorCorreo == null && errorContrasena == null && errorRepetir == null
}

/** Resultado de validar el correo al pedir la recuperación (TT-37). */
data class ValidacionRecuperacion(
    val correoLimpio: String,
    val errorCorreo: String? = null
) {
    val valida: Boolean get() = errorCorreo == null
}

/** Resultado de validar correo, código y contraseña nueva al confirmar la recuperación (TT-37). */
data class ValidacionConfirmacion(
    val correoLimpio: String,
    val codigoLimpio: String,
    val errorCodigo: String? = null,
    val errorNueva: String? = null,
    val errorRepetir: String? = null
) {
    val valida: Boolean get() = errorCodigo == null && errorNueva == null && errorRepetir == null
}

/** Resultado de validar nombre y correo al editar la cuenta (TT-37). */
data class ValidacionEdicionCuenta(
    val nombreLimpio: String,
    val correoLimpio: String,
    val errorNombre: String? = null,
    val errorCorreo: String? = null
) {
    val valida: Boolean get() = errorNombre == null && errorCorreo == null
}

/** Resultado de validar el cambio de contraseña (TT-37). */
data class ValidacionCambioContrasena(
    val errorActual: String? = null,
    val errorNueva: String? = null,
    val errorRepetir: String? = null
) {
    val valida: Boolean get() = errorActual == null && errorNueva == null && errorRepetir == null
}

// #validaciones de formularios
/**
 * Reglas de los formularios de la app, en un solo lugar y sin Android (TT-26).
 *
 * Los ViewModels llaman a estas funciones al guardar y copian los errores por campo
 * a su UiState; las pantallas solo los muestran. La fecha y hora de los recordatorios
 * se validan en [ValidadorRecordatorio].
 *
 * No se agregan campos personales: la app solo pide un alias, el nombre de un
 * dispositivo de prueba, selecciones y fechas.
 */
object ValidadorFormularios {

    const val LARGO_MINIMO = 2
    const val LARGO_MAXIMO = 30

    /** Desde esta cantidad de dígitos el texto parece un teléfono o un RUT. */
    const val DIGITOS_DATO_PERSONAL = 7

    const val ALIAS_VACIO = "Ingresa un alias ficticio."
    const val ALIAS_LARGO = "El alias debe tener entre 2 y 30 caracteres."
    const val ALIAS_PERSONAL = "Usa un alias ficticio: no ingreses correos, teléfonos ni RUT."
    const val EXPERIENCIA_VACIA = "Selecciona tu nivel de experiencia digital."

    const val NOMBRE_VACIO = "Ingresa un nombre ficticio."
    const val NOMBRE_LARGO = "El nombre debe tener entre 2 y 30 caracteres."
    const val NOMBRE_PERSONAL = "Usa un nombre de prueba: no ingreses correos, teléfonos ni RUT."
    const val NOMBRE_REPETIDO = "Ya existe un dispositivo con ese nombre."
    const val SISTEMA_VACIO = "Selecciona un sistema operativo."

    const val CATEGORIA_VACIA = "Selecciona una categoría."

    // TT-39: respuesta obligatoria y formulario de contenidos.
    const val RESPUESTA_VACIA = "Selecciona una respuesta para continuar."
    const val RESPUESTA_PENDIENTE = "Responde esta pregunta antes de revisar."

    const val TITULO_MINIMO = 3
    const val TITULO_MAXIMO = 60
    const val RESUMEN_MINIMO = 10
    const val RESUMEN_MAXIMO = 120
    const val CUERPO_MINIMO = 20
    const val CUERPO_MAXIMO = 1000

    const val TITULO_VACIO = "Ingresa un título."
    const val TITULO_LARGO = "El título debe tener entre 3 y 60 caracteres."
    const val RESUMEN_VACIO = "Ingresa un resumen."
    const val RESUMEN_LARGO = "El resumen debe tener entre 10 y 120 caracteres."
    const val CUERPO_VACIO = "Escribe el contenido."
    const val CUERPO_LARGO = "El texto debe tener entre 20 y 1000 caracteres."

    // TT-36: login y registro. Mismas reglas que usuarios-service (RegistroRequest).
    const val NOMBRE_USUARIO_MINIMO = 2
    const val NOMBRE_USUARIO_MAXIMO = 40
    const val CORREO_MAXIMO = 80
    const val CONTRASENA_MINIMA = 8
    const val CONTRASENA_MAXIMA = 64

    const val NOMBRE_USUARIO_VACIO = "Ingresa tu nombre."
    const val NOMBRE_USUARIO_LARGO = "El nombre debe tener entre 2 y 40 caracteres."
    const val CORREO_VACIO = "Ingresa tu correo."
    const val CORREO_INVALIDO = "Ingresa un correo válido, por ejemplo nombre@tiotec.cl."
    const val CONTRASENA_VACIA = "Ingresa tu contraseña."
    const val CONTRASENA_CORTA = "La contraseña debe tener entre 8 y 64 caracteres."
    const val CONTRASENA_DEBIL = "La contraseña debe tener letras y números."
    const val REPETIR_VACIO = "Repite la contraseña."
    const val REPETIR_DISTINTA = "Las contraseñas no coinciden."

    const val CODIGO_VACIO = "Ingresa el código de 6 dígitos."
    const val CODIGO_INVALIDO = "El código tiene 6 dígitos, solo números."
    const val ACTUAL_VACIA = "Ingresa tu contraseña actual."
    const val NUEVA_IGUAL_A_ACTUAL = "La contraseña nueva debe ser distinta de la actual."
    const val LARGO_CODIGO = 6

    private val FORMATO_CORREO = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

    /** Quita espacios al inicio y al final y deja uno solo entre palabras. */
    fun normalizar(texto: String): String = texto.trim().replace(Regex("\\s+"), " ")

    // #rechaza correos y telefonos (datos personales)
    /** Un correo (tiene @) o un número largo (teléfono, RUT) no corresponde a un alias ficticio. */
    fun pareceDatoPersonal(texto: String): Boolean =
        '@' in texto || texto.count { it.isDigit() } >= DIGITOS_DATO_PERSONAL

    // #valida alias y experiencia
    fun validarPerfil(alias: String, experiencia: ExperienciaDigital?): ValidacionPerfil {
        val limpio = normalizar(alias)
        return ValidacionPerfil(
            aliasLimpio = limpio,
            errorAlias = errorTexto(limpio, ALIAS_VACIO, ALIAS_LARGO, ALIAS_PERSONAL),
            errorExperiencia = if (experiencia == null) EXPERIENCIA_VACIA else null
        )
    }

    // #valida nombre y sistema operativo
    fun validarDispositivo(nombre: String, sistema: SistemaOperativo?): ValidacionDispositivo {
        val limpio = normalizar(nombre)
        return ValidacionDispositivo(
            nombreLimpio = limpio,
            errorNombre = errorTexto(limpio, NOMBRE_VACIO, NOMBRE_LARGO, NOMBRE_PERSONAL),
            errorSistemaOperativo = if (sistema == null) SISTEMA_VACIO else null
        )
    }

    // #valida correo y contrasena del login
    fun validarLogin(correo: String, contrasena: String): ValidacionLogin {
        val correoLimpio = correo.trim().lowercase()
        return ValidacionLogin(
            correoLimpio = correoLimpio,
            errorCorreo = errorCorreo(correoLimpio),
            errorContrasena = if (contrasena.isEmpty()) CONTRASENA_VACIA else null
        )
    }

    // #valida nombre, correo y contrasenas del registro
    fun validarRegistro(
        nombre: String,
        correo: String,
        contrasena: String,
        repetir: String
    ): ValidacionRegistro {
        val nombreLimpio = normalizar(nombre)
        val correoLimpio = correo.trim().lowercase()
        return ValidacionRegistro(
            nombreLimpio = nombreLimpio,
            correoLimpio = correoLimpio,
            errorNombre = when {
                nombreLimpio.isEmpty() -> NOMBRE_USUARIO_VACIO
                nombreLimpio.length !in NOMBRE_USUARIO_MINIMO..NOMBRE_USUARIO_MAXIMO -> NOMBRE_USUARIO_LARGO
                else -> null
            },
            errorCorreo = errorCorreo(correoLimpio),
            errorContrasena = errorContrasenaNueva(contrasena),
            errorRepetir = when {
                repetir.isEmpty() -> REPETIR_VACIO
                repetir != contrasena -> REPETIR_DISTINTA
                else -> null
            }
        )
    }

    /** Correo con formato válido; sin espacios y de hasta 80 caracteres. Null si está bien. */
    private fun errorCorreo(correoLimpio: String): String? =
        when {
            correoLimpio.isEmpty() -> CORREO_VACIO
            correoLimpio.length > CORREO_MAXIMO || !FORMATO_CORREO.matches(correoLimpio) -> CORREO_INVALIDO
            else -> null
        }

    /** Contraseña nueva: 8 a 64 caracteres con al menos una letra y un número. Null si está bien. */
    fun errorContrasenaNueva(contrasena: String): String? =
        when {
            contrasena.isEmpty() -> CONTRASENA_VACIA
            contrasena.length !in CONTRASENA_MINIMA..CONTRASENA_MAXIMA -> CONTRASENA_CORTA
            contrasena.none { it.isLetter() } || contrasena.none { it.isDigit() } -> CONTRASENA_DEBIL
            else -> null
        }

    // #valida el correo al pedir el codigo de recuperacion (TT-37)
    fun validarRecuperacion(correo: String): ValidacionRecuperacion {
        val correoLimpio = correo.trim().lowercase()
        return ValidacionRecuperacion(correoLimpio, errorCorreo(correoLimpio))
    }

    // #valida codigo y contrasena nueva al confirmar la recuperacion (TT-37)
    fun validarConfirmacion(correo: String, codigo: String, nueva: String, repetir: String): ValidacionConfirmacion {
        val codigoLimpio = codigo.trim()
        return ValidacionConfirmacion(
            correoLimpio = correo.trim().lowercase(),
            codigoLimpio = codigoLimpio,
            errorCodigo = when {
                codigoLimpio.isEmpty() -> CODIGO_VACIO
                codigoLimpio.length != LARGO_CODIGO || codigoLimpio.any { !it.isDigit() } -> CODIGO_INVALIDO
                else -> null
            },
            errorNueva = errorContrasenaNueva(nueva),
            errorRepetir = errorRepetir(nueva, repetir)
        )
    }

    // #valida nombre y correo al editar la cuenta (TT-37)
    fun validarEdicionCuenta(nombre: String, correo: String): ValidacionEdicionCuenta {
        val nombreLimpio = normalizar(nombre)
        val correoLimpio = correo.trim().lowercase()
        return ValidacionEdicionCuenta(
            nombreLimpio = nombreLimpio,
            correoLimpio = correoLimpio,
            errorNombre = when {
                nombreLimpio.isEmpty() -> NOMBRE_USUARIO_VACIO
                nombreLimpio.length !in NOMBRE_USUARIO_MINIMO..NOMBRE_USUARIO_MAXIMO -> NOMBRE_USUARIO_LARGO
                else -> null
            },
            errorCorreo = errorCorreo(correoLimpio)
        )
    }

    // #valida el cambio de contrasena (TT-37)
    fun validarCambioContrasena(actual: String, nueva: String, repetir: String): ValidacionCambioContrasena =
        ValidacionCambioContrasena(
            errorActual = if (actual.isEmpty()) ACTUAL_VACIA else null,
            errorNueva = errorContrasenaNueva(nueva)
                ?: if (nueva == actual) NUEVA_IGUAL_A_ACTUAL else null,
            errorRepetir = errorRepetir(nueva, repetir)
        )

    private fun errorRepetir(contrasena: String, repetir: String): String? =
        when {
            repetir.isEmpty() -> REPETIR_VACIO
            repetir != contrasena -> REPETIR_DISTINTA
            else -> null
        }

    // #respuesta obligatoria de la evaluacion (TT-39)
    fun validarRespuesta(respondida: Boolean): String? =
        if (respondida) null else RESPUESTA_VACIA

    /** Mismo criterio al intentar revisar con preguntas pendientes. */
    fun validarRespuestaAntesDeRevisar(respondida: Boolean): String? =
        if (respondida) null else RESPUESTA_PENDIENTE

    // #valida el formulario de contenidos (TT-39)
    fun validarContenido(
        categoria: Categoria?,
        titulo: String,
        resumen: String,
        cuerpo: String
    ): ValidacionContenido {
        val tituloLimpio = normalizar(titulo)
        val resumenLimpio = normalizar(resumen)
        // El cuerpo conserva sus saltos de línea.
        val cuerpoLimpio = cuerpo.trim()
        return ValidacionContenido(
            tituloLimpio = tituloLimpio,
            resumenLimpio = resumenLimpio,
            cuerpoLimpio = cuerpoLimpio,
            errorCategoria = if (categoria == null) CATEGORIA_VACIA else null,
            errorTitulo = when {
                tituloLimpio.isEmpty() -> TITULO_VACIO
                tituloLimpio.length !in TITULO_MINIMO..TITULO_MAXIMO -> TITULO_LARGO
                else -> null
            },
            errorResumen = when {
                resumenLimpio.isEmpty() -> RESUMEN_VACIO
                resumenLimpio.length !in RESUMEN_MINIMO..RESUMEN_MAXIMO -> RESUMEN_LARGO
                else -> null
            },
            errorCuerpo = when {
                cuerpoLimpio.isEmpty() -> CUERPO_VACIO
                cuerpoLimpio.length !in CUERPO_MINIMO..CUERPO_MAXIMO -> CUERPO_LARGO
                else -> null
            }
        )
    }

    // #valida alias y categoria al editar una solicitud (TT-40). Mismas reglas que solicitudes-service.
    fun validarEdicionSolicitud(alias: String, categoria: Categoria?): ValidacionSolicitud {
        val aliasLimpio = normalizar(alias)
        return ValidacionSolicitud(
            aliasLimpio = aliasLimpio,
            errorAlias = errorTexto(aliasLimpio, ALIAS_VACIO, ALIAS_LARGO, ALIAS_PERSONAL),
            errorCategoria = validarSolicitud(categoria)
        )
    }

    // #valida que haya categoria
    fun validarSolicitud(categoria: Categoria?): String? =
        if (categoria == null) CATEGORIA_VACIA else null

    /**
     * Al editar hay cambios si el nombre o el sistema son distintos al guardado;
     * al crear, si ya se escribió o eligió algo. Sirve para confirmar antes de descartar.
     */
    fun hayCambiosDispositivo(
        nombre: String,
        sistema: SistemaOperativo?,
        nombreGuardado: String?,
        sistemaGuardado: SistemaOperativo?
    ): Boolean =
        normalizar(nombre) != normalizar(nombreGuardado.orEmpty()) || sistema != sistemaGuardado

    /** Texto para el contador bajo el campo, por ejemplo "12/30". */
    fun contador(texto: String): String = "${texto.length}/$LARGO_MAXIMO"

    private fun errorTexto(limpio: String, vacio: String, largo: String, personal: String): String? =
        when {
            limpio.isEmpty() -> vacio
            limpio.length !in LARGO_MINIMO..LARGO_MAXIMO -> largo
            pareceDatoPersonal(limpio) -> personal
            else -> null
        }
}
