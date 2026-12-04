package com.flotasegura.service;

import com.flotasegura.dto.LoginRequest;
import com.flotasegura.dto.LoginResponse;
import com.flotasegura.entities.Usuario;
import com.flotasegura.exception.ApiException;
import com.flotasegura.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public LoginResponse login(LoginRequest datos) {
        if (datos.getEmail() == null || datos.getEmail().isBlank()) {
            throw ApiException.validacion(Map.of("email", "El correo es obligatorio"));
        }
        if (datos.getPassword() == null || datos.getPassword().isBlank()) {
            throw ApiException.validacion(Map.of("password", "La contraseña es obligatoria"));
        }

        Usuario usuario = usuarioRepository.findByEmail(datos.getEmail().trim().toLowerCase())
                .orElseThrow(this::credencialesInvalidas);

        if (!Boolean.TRUE.equals(usuario.getActivo()) || !Boolean.TRUE.equals(usuario.getRol().getActivo())
                || !passwordEncoder.matches(datos.getPassword(), usuario.getPassword())) {
            throw credencialesInvalidas();
        }

        return new LoginResponse(usuario.getIdUsuario(), usuario.getNombres(), usuario.getApellidos(),
                usuario.getEmail(), usuario.getRol().getNombre());
    }

    private ApiException credencialesInvalidas() {
        String mensaje = "Correo o contraseña incorrectos";
        return new ApiException(HttpStatus.UNAUTHORIZED, mensaje, Map.of("mensaje", mensaje));
    }
}
