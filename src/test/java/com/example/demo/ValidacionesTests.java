package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ValidacionesTests {

    @Autowired
    MockMvc mvc;

    private String tokenAdmin() throws Exception {
        String body = mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"correo\":\"admin@duoc.cl\",\"contrasena\":\"admin123\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return body.split("\"token\":\"")[1].split("\"")[0];
    }

    private String json(String run, String correo, String clave) {
        return "{\"run\":\"" + run + "\",\"nombre\":\"Prueba\",\"apellidos\":\"Test\",\"correo\":\"" + correo
                + "\",\"contrasena\":\"" + clave + "\",\"tipoUsuario\":\"cliente\","
                + "\"region\":\"Metropolitana de Santiago\",\"comuna\":\"Huechuraba\",\"direccion\":\"Calle 1\"}";
    }

    private int crear(String cuerpo) throws Exception {
        return mvc.perform(post("/api/v1/usuarios").header("Authorization", "Bearer " + tokenAdmin())
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo)).andReturn().getResponse().getStatus();
    }

    @Test
    void rechazaRunConDigitoVerificadorMalo() throws Exception {
        assertThat(crear(json("199999999", "valido1@gmail.com", "1234"))).isEqualTo(400);
    }

    @Test
    void rechazaCorreoDeOtroDominio() throws Exception {
        assertThat(crear(json("155001046", "alguien@hotmail.com", "1234"))).isEqualTo(400);
    }

    @Test
    void rechazaContrasenaCorta() throws Exception {
        assertThat(crear(json("155001046", "valido2@gmail.com", "123"))).isEqualTo(400);
    }

    @Test
    void rechazaContrasenaLarga() throws Exception {
        assertThat(crear(json("155001046", "valido3@gmail.com", "12345678901"))).isEqualTo(400);
    }

    @Test
    void creaUsuarioValido() throws Exception {
        assertThat(crear(json("155001046", "valido4@duoc.cl", "1234"))).isEqualTo(201);
    }
}