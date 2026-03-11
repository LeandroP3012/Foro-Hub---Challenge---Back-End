package med.voll.api.infra.security;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Respuesta con token JWT")
public record DatosJWTToken(
	@Schema(description = "Token JWT para consumir endpoints protegidos", example = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbkBmb3JvaHViLmNvbSIsImlzcyI6InZvbGwgbWVkIn0.signature")
	String jwTtoken) {
}
