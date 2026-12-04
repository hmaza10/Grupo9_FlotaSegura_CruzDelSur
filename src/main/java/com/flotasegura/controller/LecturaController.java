package com.flotasegura.controller;

import com.flotasegura.dto.LecturaRequest;
import com.flotasegura.entities.Lectura;
import com.flotasegura.service.LecturaService;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/lecturas")
public class LecturaController {

    private final LecturaService lecturaService;

    public LecturaController(LecturaService lecturaService) {
        this.lecturaService = lecturaService;
    }

    @PostMapping
    public Lectura registrar(@RequestBody LecturaRequest lectura) {
        return lecturaService.registrar(lectura);
    }

    @GetMapping("/flota")
    public List<Lectura> flota() {
        return lecturaService.flota();
    }

    @GetMapping("/bus/{idBus}/ultima")
    public Lectura ultimaDelBus(@PathVariable Integer idBus) {
        return lecturaService.ultimaDelBus(idBus);
    }

    @GetMapping("/bus/{idBus}")
    public Page<Lectura> historial(@PathVariable Integer idBus,
                                   @RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "10") int size) {
        return lecturaService.historial(idBus, page, size);
    }

    @GetMapping("/bus/{idBus}/rango")
    public List<Lectura> porRango(@PathVariable Integer idBus,
                                  @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
                                  @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta) {
        return lecturaService.porRango(idBus, desde, hasta);
    }
}
