package cl.duoc.tiotecpreventivo.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation

// #campo de texto con error (icono + mensaje)
/**
 * Campo de formulario con la misma retroalimentación que el resto de la app: borde y texto de error,
 * más un ícono de alerta. Sirve para nombre y correo (TT-36).
 */
@Composable
fun CampoFormulario(
    valor: String,
    onValorChange: (String) -> Unit,
    etiqueta: String,
    error: String?,
    ayuda: String,
    habilitado: Boolean,
    modifier: Modifier = Modifier,
    tipoTeclado: KeyboardType = KeyboardType.Text,
    accionTeclado: ImeAction = ImeAction.Next
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onValorChange,
        label = { Text(etiqueta) },
        singleLine = true,
        enabled = habilitado,
        isError = error != null,
        supportingText = { Text(error ?: ayuda) },
        trailingIcon = { if (error != null) IconoError() },
        keyboardOptions = KeyboardOptions(keyboardType = tipoTeclado, imeAction = accionTeclado),
        modifier = modifier.fillMaxWidth()
    )
}

// #campo de contrasena con boton mostrar/ocultar
/** Campo de contraseña: oculta el texto y permite mostrarlo con un botón. El estado de "mostrar" no sale de aquí. */
@Composable
fun CampoContrasena(
    valor: String,
    onValorChange: (String) -> Unit,
    etiqueta: String,
    error: String?,
    ayuda: String,
    habilitado: Boolean,
    modifier: Modifier = Modifier,
    accionTeclado: ImeAction = ImeAction.Next
) {
    var visible by rememberSaveable { mutableStateOf(false) }

    OutlinedTextField(
        value = valor,
        onValueChange = onValorChange,
        label = { Text(etiqueta) },
        singleLine = true,
        enabled = habilitado,
        isError = error != null,
        supportingText = { Text(error ?: ayuda) },
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (error != null) IconoError()
                TextButton(onClick = { visible = !visible }) {
                    Text(if (visible) "Ocultar" else "Mostrar")
                }
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = accionTeclado),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun IconoError() {
    Icon(
        painter = painterResource(android.R.drawable.ic_dialog_alert),
        contentDescription = null,
        tint = MaterialTheme.colorScheme.error
    )
}
