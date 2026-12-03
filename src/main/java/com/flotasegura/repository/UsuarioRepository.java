package com.flotasegura.repository;

import com.flotasegura.entities.Usuario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdUsuarioNot(String email, Integer idUsuario);

    List<Usuario> findByRol_NombreAndActivoTrue(String nombreRol);

    Page<Usuario> findByActivoTrue(Pageable pageable);

    Page<Usuario> findByRol_IdRol(Integer idRol, Pageable pageable);
}
