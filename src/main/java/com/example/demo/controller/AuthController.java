package com.example.demo.controller;

import com.example.demo.model.Usuario;
import com.example.demo.security.JwtService;
import com.example.demo.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    public record LoginRequest(String correo, String contrasena) {}

    public record LoginResponse(String token, Long id, String nombre, String correo, String tipoUsuario) {}

    private final UsuarioService usuarioService;
    private final JwtService jwtService;

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public Usuario registro(@Valid @RequestBody Usuario usuario) {
        return usuarioService.registrar(usuario);
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request) {
        Usuario u = usuarioService.login(request.correo(), request.contrasena());
        return new LoginResponse(jwtService.generar(u), u.getId(), u.getNombre(), u.getCorreo(), u.getTipoUsuario());
    }
}