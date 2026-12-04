package com.flotasegura.controller;

import com.flotasegura.entities.Usuario;
import com.flotasegura.service.UsuarioService;
import org.springframework.data.domain.Page;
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
    public Usuario actualizar(@PathVariable Integer id, @RequestBody Usuario usuario) {
        return usuarioService.actualizar(id, usuario);
    }

    @DeleteMapping("/{id}")
    public Usuario eliminar(@PathVariable Integer id) {
        return usuarioService.desactivar(id);
    }

    @PatchMapping("/{id}/activar")
    public Usuario activar(@PathVariable Integer id) {
        return usuarioService.activar(id);
    }
}
