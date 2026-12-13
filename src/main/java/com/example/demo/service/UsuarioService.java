package com.example.demo.service;

import com.example.demo.model.Usuario;
import com.example.demo.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    // ---------- CRUD (panel admin) ----------

    public List<Usuario> listar() {
        return usuarioRepository.findAll();
    }

    public Usuario obtener(Long id) {
        return usuarioRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    // ---------- Reglas de negocio (enunciado EFT) ----------

    /** Valida el dígito verificador del RUN (módulo 11). Formato: sin puntos ni guion, ej. 19011022K. */
    static boolean runValido(String run) {
        if (run == null || !run.matches("^\\d{6,8}[0-9kK]$")) return false;
        String cuerpo = run.substring(0, run.length() - 1);
        char dv = Character.toUpperCase(run.charAt(run.length() - 1));
        int suma = 0, factor = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * factor;
            factor = (factor == 7) ? 2 : factor + 1;
        }
        int resto = 11 - (suma % 11);
        char esperado = (resto == 11) ? '0' : (resto == 10) ? 'K' : (char) ('0' + resto);
        return dv == esperado;
    }

    private void validarReglas(Usuario u, boolean contrasenaObligatoria) {
        if (!runValido(u.getRun())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "RUN inválido: revisa el dígito verificador.");
        }
        String c = u.getContrasena();
        boolean hayContrasena = c != null && !c.isBlank();
        if (hayContrasena ? (c.length() < 4 || c.length() > 10) : contrasenaObligatoria) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña debe tener entre 4 y 10 caracteres.");
        }
        u.setRun(u.getRun().toUpperCase());
    }

    public Usuario crear(Usuario usuario) {
        validarReglas(usuario, true);
        if (usuarioRepository.existsByCorreo(usuario.getCorreo())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una cuenta con este correo.");
        }
        if (usuarioRepository.existsByRun(usuario.getRun())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un usuario con este RUN.");
        }
        if (usuario.getContrasena() == null || usuario.getContrasena().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña es obligatoria.");
        }
        usuario.setId(null);
        usuario.setContrasena(passwordEncoder.encode(usuario.getContrasena()));
        return usuarioRepository.save(usuario);
    }

    public Usuario actualizar(Long id, Usuario datos) {
        Usuario existente = obtener(id);
        validarReglas(datos, false);

        if (!existente.getCorreo().equalsIgnoreCase(datos.getCorreo())
                && usuarioRepository.existsByCorreo(datos.getCorreo())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una cuenta con este correo.");
        }
        if (!existente.getRun().equalsIgnoreCase(datos.getRun())
                && usuarioRepository.existsByRun(datos.getRun())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un usuario con este RUN.");
        }

        existente.setRun(datos.getRun());
        existente.setNombre(datos.getNombre());
        existente.setApellidos(datos.getApellidos());
        existente.setFechaNacimiento(datos.getFechaNacimiento());
        existente.setCorreo(datos.getCorreo());
        existente.setTipoUsuario(datos.getTipoUsuario());
        existente.setRegion(datos.getRegion());
        existente.setComuna(datos.getComuna());
        existente.setDireccion(datos.getDireccion());

        // Contraseña en blanco = no cambiarla
        if (datos.getContrasena() != null && !datos.getContrasena().isBlank()) {
            existente.setContrasena(passwordEncoder.encode(datos.getContrasena()));
        }
        return usuarioRepository.save(existente);
    }

    public void eliminar(Long id) {
        if (!usuarioRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado");
        }
        usuarioRepository.deleteById(id);
    }

    // ---------- Registro y login ----------

    public Usuario registrar(Usuario usuario) {
        usuario.setTipoUsuario("cliente"); // nadie puede auto-registrarse como administrador
        return crear(usuario);
    }

    public Usuario login(String correo, String contrasena) {
        Usuario usuario = usuarioRepository.findByCorreo(correo).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas"));
        if (!passwordEncoder.matches(contrasena, usuario.getContrasena())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas");
        }
        return usuario;
    }
}