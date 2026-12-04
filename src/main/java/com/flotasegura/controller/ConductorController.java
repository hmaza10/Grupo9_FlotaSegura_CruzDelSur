package com.flotasegura.controller;

import com.flotasegura.entities.Conductor;
import com.flotasegura.service.ConductorService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/conductores")
public class ConductorController {

    private final ConductorService conductorService;

    public ConductorController(ConductorService conductorService) {
        this.conductorService = conductorService;
    }

    @PostMapping
    public Conductor crear(@RequestBody Conductor conductor) {
        return conductorService.crear(conductor);
    }

    @GetMapping
    public List<Conductor> listar() {
        return conductorService.listarActivos();
    }

    @GetMapping("/paginado")
    public Page<Conductor> listarPaginado(@RequestParam(defaultValue = "0") int page,
                                          @RequestParam(defaultValue = "5") int size,
                                          @RequestParam(required = false) String texto) {
        return conductorService.listarPaginado(page, size, texto);
    }

    @GetMapping("/{id}")
    public Conductor obtenerPorId(@PathVariable Integer id) {
        return conductorService.obtener(id);
    }

    @PutMapping("/{id}")
    public Conductor actualizar(@PathVariable Integer id, @RequestBody Conductor conductor) {
        return conductorService.actualizar(id, conductor);
    }

    @DeleteMapping("/{id}")
    public Conductor eliminar(@PathVariable Integer id) {
        return conductorService.desactivar(id);
    }

    @PatchMapping("/{id}/activar")
    public Conductor activar(@PathVariable Integer id) {
        return conductorService.activar(id);
    }
}
