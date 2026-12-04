package com.flotasegura.service;

import com.flotasegura.entities.Rol;
import com.flotasegura.exception.ApiException;
import com.flotasegura.repository.RolRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RolService {

    private final RolRepository rolRepository;

    public RolService(RolRepository rolRepository) {
        this.rolRepository = rolRepository;
    }

    public List<Rol> listarActivos() {
        return rolRepository.findByActivoTrue();
    }

    public Rol obtener(Integer id) {
        return rolRepository.findById(id).orElseThrow(() -> ApiException.noEncontrado("El rol no existe"));
    }
}
