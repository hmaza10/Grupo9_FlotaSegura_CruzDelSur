package com.flotasegura.controller;

import com.flotasegura.dto.EscalarRequest;
import com.flotasegura.entities.Alerta;
import com.flotasegura.entities.AtencionAlerta;
import com.flotasegura.service.AlertaService;
import com.flotasegura.service.AtencionService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/alertas")
public class AlertaController {

    private final AlertaService alertaService;
    private final AtencionService atencionService;

    public AlertaController(AlertaService alertaService, AtencionService atencionService) {
        this.alertaService = alertaService;
        this.atencionService = atencionService;
    }

    @GetMapping
    public Page<Alerta> listarPaginado(@RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "5") int size,
                                       @RequestParam(required = false) String estado,
                                       @RequestParam(required = false) Integer idBus) {
        return alertaService.listarPaginado(page, size, estado, idBus);
    }

    @GetMapping("/resumen")
    public Map<String, Long> resumen() {
        return alertaService.resumen();
    }

    @GetMapping("/{id}")
    public Alerta obtenerPorId(@PathVariable Long id) {
        return alertaService.obtener(id);
    }

    @GetMapping("/{id}/atencion")
    public AtencionAlerta atencion(@PathVariable Long id) {
        return atencionService.obtenerPorAlerta(id);
    }

    @PatchMapping("/{id}/escalar")
    public AtencionAlerta escalar(@PathVariable Long id, @RequestBody EscalarRequest datos) {
        return atencionService.escalar(id, datos);
    }
    @GetMapping("/config")
    public Map<String, Object> config() {
        return alertaService.configuracion();
    }
}
