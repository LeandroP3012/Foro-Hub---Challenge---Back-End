package med.voll.api.domain.usuarios;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Credenciales para autenticación")
public record DatosAutenticacionUsuario(
	@Schema(description = "Usuario/login registrado", example = "admin@forohub.com")
	String login,
	@Schema(description = "Contraseña del usuario", example = "123456")
	String clave) {
}
