package com.flotasegura.controller;

import com.flotasegura.entities.Usuario;
import com.flotasegura.service.UsuarioService;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping
    public Usuario crear(@RequestBody Usuario usuario) {
        return usuarioService.crear(usuario);
    }

    @GetMapping
    public Page<Usuario> listarPaginado(@RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "5") int size,
                                        @RequestParam(required = false) Integer idRol) {
        return usuarioService.listarPaginado(page, size, idRol);
    }

    @GetMapping("/{id}")
    public Usuario obtenerPorId(@PathVariable Integer id) {
        return usuarioService.obtener(id);
    }

    @PutMapping("/{id}")
    public Usuario actualizar(Authentication auth, @PathVariable Integer id, @RequestBody Usuario usuario) {
        return usuarioService.actualizar(id, usuario, auth.getName());
    }

    @DeleteMapping("/{id}")
    public Usuario eliminar(Authentication auth, @PathVariable Integer id) {
        return usuarioService.desactivar(id, auth.getName());
    }

    @PatchMapping("/{id}/activar")
    public Usuario activar(@PathVariable Integer id) {
        return usuarioService.activar(id);
    }
}
