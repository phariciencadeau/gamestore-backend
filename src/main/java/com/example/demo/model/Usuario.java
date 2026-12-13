package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "usuarios")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El RUN es obligatorio.")
    @Pattern(regexp = "^\\d{6,8}[0-9kK]$", message = "RUN inválido: sin puntos ni guion, entre 7 y 9 caracteres.")
    @Column(unique = true, nullable = false)
    private String run;

    @NotBlank(message = "El nombre es obligatorio.")
    @Size(max = 50, message = "El nombre admite máximo 50 caracteres.")
    private String nombre;

    @NotBlank(message = "Los apellidos son obligatorios.")
    @Size(max = 100, message = "Los apellidos admiten máximo 100 caracteres.")
    private String apellidos;
    private String fechaNacimiento;


    @NotBlank(message = "El correo es obligatorio.")
    @Size(max = 100, message = "El correo admite máximo 100 caracteres.")
    @Email(message = "Correo inválido.")
    @Pattern(regexp = "^[^@\\s]+@(duoc\\.cl|profesor\\.duoc\\.cl|gmail\\.com)$",
             flags = Pattern.Flag.CASE_INSENSITIVE,
             message = "Solo se permiten correos @duoc.cl, @profesor.duoc.cl o @gmail.com.")
    @Column(unique = true, nullable = false)
    private String correo;

    // Se recibe desde el frontend, pero nunca se devuelve en las respuestas
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String contrasena;

    @Pattern(regexp = "administrador|vendedor|cliente", message = "Tipo de usuario inválido.")
    private String tipoUsuario = "cliente";

    private String region;
    private String comuna;
    @NotBlank(message = "La dirección es obligatoria.")
    @Size(max = 300, message = "La dirección admite máximo 300 caracteres.")
    private String direccion;
}