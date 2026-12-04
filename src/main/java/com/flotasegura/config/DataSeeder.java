package com.flotasegura.config;

import com.flotasegura.entities.Bus;
import com.flotasegura.entities.Conductor;
import com.flotasegura.entities.Rol;
import com.flotasegura.entities.Usuario;
import com.flotasegura.repository.BusRepository;
import com.flotasegura.repository.ConductorRepository;
import com.flotasegura.repository.RolRepository;
import com.flotasegura.repository.UsuarioRepository;
import jakarta.transaction.Transactional;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {
    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final ConductorRepository conductorRepository;
    private final BusRepository busRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(RolRepository rolRepository, UsuarioRepository usuarioRepository,
                      ConductorRepository conductorRepository, BusRepository busRepository,
                      PasswordEncoder passwordEncoder) {
        this.rolRepository = rolRepository;
        this.usuarioRepository = usuarioRepository;
        this.conductorRepository = conductorRepository;
        this.busRepository = busRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    @Override
    public void run(String... args) {
        if (rolRepository.count() > 0)
            return;

        Rol admin = nuevoRol("ADMINISTRADOR", "Gestiona buses, conductores y usuarios");
        Rol operador = nuevoRol("OPERADOR", "Monitorea la flota y atiende las alertas en el centro de control");
        Rol supervisor = nuevoRol("SUPERVISOR", "Recibe las alertas escaladas y supervisa a los conductores");

        nuevoUsuario("Administrador", "Sistema", "admin@flotasegura.com", "admin123", admin);
        nuevoUsuario("Rosa", "Medina", "operador@flotasegura.com", "operador123", operador);
        nuevoUsuario("Luis", "Quispe", "supervisor@flotasegura.com", "supervisor123", supervisor);

        List<Conductor> conductores = new ArrayList<>();
        conductores.add(nuevoConductor("Jorge", "Paredes Soto", "45871236", "Q45871236", "987654321"));
        conductores.add(nuevoConductor("Miguel", "Ramos Vega", "41258796", "Q41258796", "956741258"));
        conductores.add(nuevoConductor("Pedro", "Castillo Rojas", "40963214", "Q40963214", "965412387"));

        nuevoBus("ABC-123", "Mercedes-Benz", "O-500 RSD", 52, conductores.get(0));
        nuevoBus("D4F-567", "Volvo", "B8R", 48, conductores.get(1));
        nuevoBus("XYZ-890", "Scania", "K410", 50, conductores.get(2));
    }

    private Rol nuevoRol(String nombre, String descripcion) {
        Rol r = new Rol();
        r.setNombre(nombre);
        r.setDescripcion(descripcion);
        r.setActivo(true);
        return rolRepository.save(r);
    }

    private Usuario nuevoUsuario(String nombres, String apellidos, String email, String clave, Rol rol) {
        Usuario u = new Usuario();
        u.setNombres(nombres);
        u.setApellidos(apellidos);
        u.setEmail(email);
        u.setPassword(passwordEncoder.encode(clave));
        u.setRol(rol);
        u.setActivo(true);
        return usuarioRepository.save(u);
    }

    private Conductor nuevoConductor(String nombres, String apellidos, String dni, String licencia, String telefono) {
        Conductor c = new Conductor();
        c.setNombres(nombres);
        c.setApellidos(apellidos);
        c.setDni(dni);
        c.setLicencia(licencia);
        c.setTelefono(telefono);
        c.setActivo(true);
        return conductorRepository.save(c);
    }

    private Bus nuevoBus(String placa, String marca, String modelo, int asientos, Conductor conductor) {
        Bus b = new Bus();
        b.setPlaca(placa);
        b.setMarca(marca);
        b.setModelo(modelo);
        b.setNumeroAsientos(asientos);
        b.setConductor(conductor);
        return busRepository.save(b);
    }
}
