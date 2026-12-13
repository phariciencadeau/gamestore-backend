package com.example.demo.config;

import com.example.demo.model.Usuario;
import com.example.demo.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner cargarUsuarios(UsuarioRepository repo, PasswordEncoder encoder) {
        return args -> {
            crear(repo, encoder, "111111111", "Administrador", "GameStore", "admin@duoc.cl", "admin123", "administrador");
            crear(repo, encoder, "123456785", "Ana", "Pérez", "ana@gmail.com", "1234", "cliente");
            crear(repo, encoder, "222222222", "Luis", "Soto", "luis@duoc.cl", "1234", "vendedor");
            crear(repo, encoder, "133333339", "María", "Rojas", "maria@gmail.com", "1234", "cliente");
            crear(repo, encoder, "144444442", "Carlos", "Díaz", "carlos@profesor.duoc.cl", "1234", "cliente");
        };
    }

    private void crear(UsuarioRepository repo, PasswordEncoder encoder, String run, String nombre,
                       String apellidos, String correo, String contrasena, String tipoUsuario) {
        if (repo.existsByCorreo(correo)) return;
        Usuario u = new Usuario();
        u.setRun(run);
        u.setNombre(nombre);
        u.setApellidos(apellidos);
        u.setCorreo(correo);
        u.setContrasena(encoder.encode(contrasena));
        u.setTipoUsuario(tipoUsuario);
        u.setRegion("Metropolitana de Santiago");
        u.setComuna("Huechuraba");
        u.setDireccion("Av. Libertador 123");
        repo.save(u);
    }
}