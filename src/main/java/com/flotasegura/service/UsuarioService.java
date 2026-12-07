package com.flotasegura.service;

import com.flotasegura.entities.Rol;
import com.flotasegura.entities.Usuario;
import com.flotasegura.exception.ApiException;
import com.flotasegura.repository.RolRepository;
import com.flotasegura.repository.UsuarioRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.regex.Pattern;

@Service
public class UsuarioService {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, RolRepository rolRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Page<Usuario> listarPaginado(int page, int size, Integer idRol) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.max(1, Math.min(size, 50)),
                Sort.by("idUsuario").ascending());
        if (idRol != null) {
            return usuarioRepository.findByRol_IdRol(idRol, pageable);
        }
        return usuarioRepository.findAll(pageable);
    }

    public Usuario obtener(Integer id) {
        return usuarioRepository.findById(id).orElseThrow(() -> ApiException.noEncontrado("El usuario no existe"));
    }

    @Transactional
    public Usuario crear(Usuario usuario) {
        validar(usuario, null);
        validarPassword(usuario.getPassword());
        Rol rol = buscarRol(usuario);
        usuario.setIdUsuario(null);
        usuario.setNombres(usuario.getNombres().trim());
        usuario.setApellidos(usuario.getApellidos().trim());
        usuario.setEmail(usuario.getEmail().trim().toLowerCase());
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        usuario.setRol(rol);
        usuario.setActivo(true);
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario actualizar(Integer id, Usuario datos, String emailActual) {
        validar(datos, id);
        Rol rol = buscarRol(datos);
        Usuario usuario = obtener(id);

        boolean esElMismo = usuario.getEmail().equalsIgnoreCase(emailActual);
        if (esElMismo && !usuario.getRol().getIdRol().equals(rol.getIdRol())) {
            throw invalido("rol", "No puedes cambiar tu propio rol");
        }

        usuario.setNombres(datos.getNombres().trim());
        usuario.setApellidos(datos.getApellidos().trim());
        usuario.setEmail(datos.getEmail().trim().toLowerCase());
        usuario.setRol(rol);
        if (datos.getPassword() != null && !datos.getPassword().isBlank()) {
            validarPassword(datos.getPassword());
            usuario.setPassword(passwordEncoder.encode(datos.getPassword()));
        }
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario desactivar(Integer id, String emailActual) {
        Usuario usuario = obtener(id);
        if (usuario.getEmail().equalsIgnoreCase(emailActual)) {
            throw ApiException.conflicto("No puedes desactivar tu propia cuenta");
        }
        usuario.setActivo(false);
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario activar(Integer id) {
        Usuario usuario = obtener(id);
        usuario.setActivo(true);
        return usuarioRepository.save(usuario);
    }

    private void validar(Usuario usuario, Integer idActual) {
        if (usuario.getNombres() == null || usuario.getNombres().isBlank()) {
            throw invalido("nombres", "Los nombres son obligatorios");
        }
        if (usuario.getApellidos() == null || usuario.getApellidos().isBlank()) {
            throw invalido("apellidos", "Los apellidos son obligatorios");
        }
        if (usuario.getEmail() == null || usuario.getEmail().isBlank()) {
            throw invalido("email", "El correo es obligatorio");
        }
        String email = usuario.getEmail().trim().toLowerCase();
        if (!EMAIL.matcher(email).matches()) {
            throw invalido("email", "El correo no tiene un formato válido");
        }
        boolean repetido = idActual == null
                ? usuarioRepository.existsByEmail(email)
                : usuarioRepository.existsByEmailAndIdUsuarioNot(email, idActual);
        if (repetido) {
            throw invalido("email", "Ya existe un usuario con ese correo");
        }
    }

    private void validarPassword(String password) {
        if (password == null || password.length() < 6) {
            throw invalido("password", "La contraseña debe tener al menos 6 caracteres");
        }
    }

    private Rol buscarRol(Usuario usuario) {
        if (usuario.getRol() == null || usuario.getRol().getIdRol() == null) {
            throw invalido("rol", "Debe seleccionar un rol");
        }
        Rol rol = rolRepository.findById(usuario.getRol().getIdRol()).orElse(null);
        if (rol == null || !Boolean.TRUE.equals(rol.getActivo())) {
            throw invalido("rol", "El rol no existe o esta inactivo");
        }
        return rol;
    }

    private ApiException invalido(String campo, String mensaje) {
        return ApiException.validacion(Map.of(campo, mensaje));
    }
}
