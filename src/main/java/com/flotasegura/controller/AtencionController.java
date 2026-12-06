package com.flotasegura.controller;

import com.flotasegura.dto.AtencionRequest;
import com.flotasegura.entities.AtencionAlerta;
import com.flotasegura.entities.Usuario;
import com.flotasegura.service.AtencionService;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
}