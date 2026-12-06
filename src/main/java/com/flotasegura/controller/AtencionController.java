package com.flotasegura.controller;

import com.flotasegura.dto.AtencionRequest;
import com.flotasegura.dto.ResolverRequest;
import com.flotasegura.entities.AtencionAlerta;
import com.flotasegura.entities.Usuario;
import com.flotasegura.service.AtencionService;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/atenciones")
public class AtencionController {

    private final AtencionService atencionService;

    public AtencionController(AtencionService atencionService) {
        this.atencionService = atencionService;
    }

    @PostMapping
    public AtencionAlerta registrar(Authentication auth, @RequestBody AtencionRequest atencion) {
        return atencionService.registrar(atencion, auth.getName());
    }

    @GetMapping
    public Page<AtencionAlerta> listarPaginado(@RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "5") int size,
                                               @RequestParam(required = false) String resultado) {
        return atencionService.listarPaginado(page, size, resultado);
    }

    @GetMapping("/supervisores")
    public List<Usuario> supervisores() {
        return atencionService.listarSupervisores();
    }

    @PatchMapping("/{idAlerta}/respuesta")
    public AtencionAlerta confirmarRespuesta(@PathVariable Long idAlerta) {
        return atencionService.confirmarRespuesta(idAlerta);
    }

    @GetMapping("/escaladas")
    public Page<AtencionAlerta> escaladas(Authentication auth,
                                          @RequestParam(defaultValue = "0") int page,
                                          @RequestParam(defaultValue = "5") int size,
                                          @RequestParam(required = false) String estado) {
        return atencionService.listarEscaladas(auth.getName(), estado, page, size);
    }

    @GetMapping("/escaladas/resumen")
    public Map<String, Long> resumenEscaladas(Authentication auth) {
        return atencionService.resumenEscaladas(auth.getName());
    }

    @PatchMapping("/{idAlerta}/resolucion")
    public AtencionAlerta resolver(Authentication auth, @PathVariable Long idAlerta,
                                   @RequestBody ResolverRequest datos) {
        return atencionService.resolver(idAlerta, datos, auth.getName());
    }
}