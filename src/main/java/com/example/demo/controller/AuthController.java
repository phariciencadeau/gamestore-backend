package com.example.demo.controller;

import com.example.demo.model.Usuario;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.security.JwtService;
import com.example.demo.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    public record LoginRequest(String correo, String contrasena) {}

    public record LoginResponse(String token, Long id, String nombre, String correo, String tipoUsuario) {}

    private final UsuarioService usuarioService;
    private final UsuarioRepository usuarioRepository;
    private final JwtService jwtService;

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public Usuario registro(@Valid @RequestBody Usuario usuario) {
        return usuarioService.registrar(usuario);
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request) {
        Usuario u = usuarioService.login(request.correo(), request.contrasena());
        return respuesta(u);
    }

    // Renovación: recibe un token vigente y entrega uno nuevo con 1 hora más de vida.
    // SecurityConfig exige estar autenticado en esta ruta, así que un token vencido o falso recibe 401.
    @PostMapping("/refresh")
    public LoginResponse refresh(Authentication autenticacion) {
        Usuario u = usuarioRepository.findByCorreo(autenticacion.getName()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sesión no válida."));
        return respuesta(u);
    }

    private LoginResponse respuesta(Usuario u) {
        return new LoginResponse(jwtService.generar(u), u.getId(), u.getNombre(), u.getCorreo(), u.getTipoUsuario());
    }
}