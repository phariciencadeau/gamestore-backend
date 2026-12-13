package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SeguridadTests {

    @Autowired
    MockMvc mvc;

    private String token(String correo, String clave) throws Exception {
        MvcResult r = mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"correo\":\"" + correo + "\",\"contrasena\":\"" + clave + "\"}"))
                .andExpect(status().isOk()).andReturn();
        String body = r.getResponse().getContentAsString();
        assertThat(body).contains("\"token\"").doesNotContain("contrasena");
        return body.split("\"token\":\"")[1].split("\"")[0];
    }

    @Test
    void loginInvalidoDa401() throws Exception {
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"correo\":\"admin@duoc.cl\",\"contrasena\":\"mala\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void listarSinTokenDa401() throws Exception {
        mvc.perform(get("/api/v1/usuarios")).andExpect(status().isUnauthorized());
    }

    @Test
    void listarConTokenInvalidoDa401() throws Exception {
        mvc.perform(get("/api/v1/usuarios").header("Authorization", "Bearer basura"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void clienteNoPuedeListarUsuarios() throws Exception {
        mvc.perform(get("/api/v1/usuarios").header("Authorization", "Bearer " + token("ana@gmail.com", "1234")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminPuedeListarUsuarios() throws Exception {
        mvc.perform(get("/api/v1/usuarios").header("Authorization", "Bearer " + token("admin@duoc.cl", "admin123")))
                .andExpect(status().isOk());
    }
}
