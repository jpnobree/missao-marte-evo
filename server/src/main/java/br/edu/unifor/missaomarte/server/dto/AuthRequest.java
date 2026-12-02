package br.edu.unifor.missaomarte.server.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AuthRequest(
        @NotBlank(message = "Usuário é obrigatório")
        @Size(min = 3, max = 12, message = "Usuário deve ter entre 3 e 12 caracteres")
        @Pattern(regexp = "^[a-zA-Z0-9_-]+$", message = "Use apenas letras, números, _ ou -")
        String usuario,

        @NotBlank(message = "Senha é obrigatória")
        @Size(min = 4, max = 64, message = "Senha deve ter entre 4 e 64 caracteres")
        String senha
) {}