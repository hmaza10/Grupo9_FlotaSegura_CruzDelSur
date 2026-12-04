package com.flotasegura.controller;

import com.flotasegura.entities.Bus;
import com.flotasegura.service.BusService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/buses")
public class BusController {

    private final BusService busService;

    public BusController(BusService busService) {
        this.busService = busService;
    }

    @PostMapping
    public Bus crear(@RequestBody Bus bus) {
        return busService.crear(bus);
    }

    @GetMapping
    public List<Bus> listar() {
        return busService.listarActivos();
    }

    @GetMapping("/paginado")
    public Page<Bus> listarPaginado(@RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "5") int size,
                                    @RequestParam(defaultValue = "placa") String criterio,
                                    @RequestParam(required = false) String texto,
                                    @RequestParam(required = false) String estado) {
        return busService.listarPaginado(page, size, criterio, texto, estado);
    }

    @GetMapping("/{id}")
    public Bus obtenerPorId(@PathVariable Integer id) {
        return busService.obtener(id);
    }

    @GetMapping("/placa/{placa}")
    public Bus obtenerPorPlaca(@PathVariable String placa) {
        return busService.obtenerPorPlaca(placa);
    }

    @PutMapping("/{id}")
    public Bus actualizar(@PathVariable Integer id, @RequestBody Bus bus) {
        return busService.actualizar(id, bus);
    }

    @PatchMapping("/{id}/estado")
    public Bus cambiarEstado(@PathVariable Integer id, @RequestParam String estado) {
        return busService.cambiarEstado(id, estado);
    }

    @DeleteMapping("/{id}")
    public Bus eliminar(@PathVariable Integer id) {
        return busService.cambiarEstado(id, "INACTIVO");
    }
}
