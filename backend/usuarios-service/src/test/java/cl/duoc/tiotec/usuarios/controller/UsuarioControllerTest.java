package cl.duoc.tiotec.usuarios.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import cl.duoc.tiotec.usuarios.model.Rol;
import cl.duoc.tiotec.usuarios.model.Usuario;
import cl.duoc.tiotec.usuarios.repository.UsuarioRepository;

// #pruebas de los endpoints de usuarios (base H2 en memoria)
/** Pruebas de punta a punta: controlador + servicio + H2 en memoria. */
@SpringBootTest
@AutoConfigureMockMvc
class UsuarioControllerTest {

    private static final String CLAVE = "Demo1234";

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;
    @Autowired private UsuarioRepository repositorio;
    @Autowired private PasswordEncoder codificador;

    private long idAdmin;

    @BeforeEach
    void limpiar() {
        repositorio.deleteAll();
        idAdmin = guardar("Admin", "admin@tiotec.cl", Rol.ADMINISTRADOR);
    }

    private long guardar(String nombre, String correo, Rol rol) {
        return repositorio.save(new Usuario(nombre, correo, codificador.encode(CLAVE), rol, 1L)).getId();
    }

    private String cuerpoRegistro(String nombre, String correo, String clave) {
        return "{\"nombre\":\"" + nombre + "\",\"correo\":\"" + correo + "\",\"contrasena\":\"" + clave + "\"}";
    }

    private String cuerpoAdmin(String nombre, String correo, String rol, String clave) {
        return "{\"nombre\":\"" + nombre + "\",\"correo\":\"" + correo + "\",\"rol\":\"" + rol + "\""
                + (clave == null ? "" : ",\"contrasena\":\"" + clave + "\"") + "}";
    }

    // ---------- registro ----------

    @Test
    void registroCreaUsuarioConRolUsuarioSinExponerLaContrasena() throws Exception {
        mvc.perform(post("/api/usuarios/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoRegistro("  Ana   Perez ", "ANA@Correo.cl", "Clave1234")))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.nombre").value("Ana Perez"))
                .andExpect(jsonPath("$.correo").value("ana@correo.cl"))
                .andExpect(jsonPath("$.rol").value("USUARIO"))
                .andExpect(jsonPath("$.permisos", hasSize(2)))
                .andExpect(content().string(not(containsString("contrasena"))));
    }

    @Test
    void registroValidaCadaCampo() throws Exception {
        mvc.perform(post("/api/usuarios/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoRegistro("A", "no-es-correo", "corta")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nombre").exists())
                .andExpect(jsonPath("$.campos.correo").exists())
                .andExpect(jsonPath("$.campos.contrasena").exists());
    }

    @Test
    void registroRechazaContrasenaSinNumeros() throws Exception {
        mvc.perform(post("/api/usuarios/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoRegistro("Ana", "ana@correo.cl", "SoloLetras")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.contrasena").exists());
    }

    @Test
    void registroConCorreoRepetidoDevuelve409() throws Exception {
        mvc.perform(post("/api/usuarios/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoRegistro("Otro", "admin@tiotec.cl", "Clave1234")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("Ya existe una cuenta con ese correo."));
    }

    // ---------- login ----------

    @Test
    void loginCorrectoDevuelveElUsuarioConSusPermisos() throws Exception {
        mvc.perform(post("/api/usuarios/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\" Admin@Tiotec.cl \",\"contrasena\":\"" + CLAVE + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(idAdmin))
                .andExpect(jsonPath("$.rol").value("ADMINISTRADOR"))
                .andExpect(jsonPath("$.permisos", hasSize(7)));
    }

    @Test
    void loginConContrasenaIncorrectaOCorreoInexistenteDevuelve401() throws Exception {
        mvc.perform(post("/api/usuarios/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"admin@tiotec.cl\",\"contrasena\":\"Incorrecta1\"}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/usuarios/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"nadie@tiotec.cl\",\"contrasena\":\"" + CLAVE + "\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("Correo o contrasena incorrectos."));
    }

    @Test
    void loginSinCamposDevuelve400() throws Exception {
        mvc.perform(post("/api/usuarios/login").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.correo").exists())
                .andExpect(jsonPath("$.campos.contrasena").exists());
    }

    @Test
    void cuentaDesactivadaNoPuedeEntrar() throws Exception {
        long id = guardar("Tec", "tec@tiotec.cl", Rol.TECNICO);
        mvc.perform(put("/api/usuarios/" + id).header("X-Usuario-Id", idAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Tec\",\"correo\":\"tec@tiotec.cl\",\"rol\":\"TECNICO\",\"activo\":false}"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/usuarios/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"tec@tiotec.cl\",\"contrasena\":\"" + CLAVE + "\"}"))
                .andExpect(status().isForbidden());
    }

    // ---------- recuperacion de contrasena ----------

    @Test
    void recuperacionPermiteEntrarConLaNuevaContrasena() throws Exception {
        String respuesta = mvc.perform(post("/api/usuarios/recuperacion").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"admin@tiotec.cl\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigoDemo").exists())
                .andReturn().getResponse().getContentAsString();
        String codigo = json.readTree(respuesta).get("codigoDemo").asText();

        mvc.perform(post("/api/usuarios/recuperacion/confirmar").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"admin@tiotec.cl\",\"codigo\":\"" + codigo + "\",\"nueva\":\"Nueva5678\"}"))
                .andExpect(status().isNoContent());

        mvc.perform(post("/api/usuarios/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"admin@tiotec.cl\",\"contrasena\":\"Nueva5678\"}"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/usuarios/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"admin@tiotec.cl\",\"contrasena\":\"" + CLAVE + "\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void recuperacionNoRevelaSiElCorreoExiste() throws Exception {
        mvc.perform(post("/api/usuarios/recuperacion").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"nadie@tiotec.cl\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").exists())
                .andExpect(jsonPath("$.codigoDemo").doesNotExist());
    }

    @Test
    void codigoIncorrectoODeUnSoloUsoDevuelve409() throws Exception {
        String respuesta = mvc.perform(post("/api/usuarios/recuperacion").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"admin@tiotec.cl\"}")).andReturn().getResponse().getContentAsString();
        String codigo = json.readTree(respuesta).get("codigoDemo").asText();
        String malo = codigo.equals("000000") ? "111111" : "000000";

        mvc.perform(post("/api/usuarios/recuperacion/confirmar").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"admin@tiotec.cl\",\"codigo\":\"" + malo + "\",\"nueva\":\"Nueva5678\"}"))
                .andExpect(status().isConflict());

        String bueno = "{\"correo\":\"admin@tiotec.cl\",\"codigo\":\"" + codigo + "\",\"nueva\":\"Nueva5678\"}";
        mvc.perform(post("/api/usuarios/recuperacion/confirmar").contentType(MediaType.APPLICATION_JSON).content(bueno))
                .andExpect(status().isNoContent());
        // el codigo ya se uso
        mvc.perform(post("/api/usuarios/recuperacion/confirmar").contentType(MediaType.APPLICATION_JSON).content(bueno))
                .andExpect(status().isConflict());
    }

    // ---------- perfil ----------

    @Test
    void usuarioEditaSuPerfilYNoElDeOtro() throws Exception {
        long ana = guardar("Ana", "ana@tiotec.cl", Rol.USUARIO);
        long beto = guardar("Beto", "beto@tiotec.cl", Rol.USUARIO);

        mvc.perform(put("/api/usuarios/" + ana + "/perfil").header("X-Usuario-Id", ana)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Ana Maria\",\"correo\":\"ana.maria@tiotec.cl\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Ana Maria"));

        mvc.perform(put("/api/usuarios/" + beto + "/perfil").header("X-Usuario-Id", ana)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Hackeado\",\"correo\":\"x@tiotec.cl\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void perfilConCorreoDeOtraCuentaDevuelve409() throws Exception {
        long ana = guardar("Ana", "ana@tiotec.cl", Rol.USUARIO);
        mvc.perform(put("/api/usuarios/" + ana + "/perfil").header("X-Usuario-Id", ana)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Ana\",\"correo\":\"admin@tiotec.cl\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void sinCabeceraDeUsuarioDevuelve401() throws Exception {
        mvc.perform(get("/api/usuarios/" + idAdmin)).andExpect(status().isUnauthorized());
    }

    @Test
    void cambiarContrasenaExigeLaActualYSoloElDueno() throws Exception {
        long ana = guardar("Ana", "ana@tiotec.cl", Rol.USUARIO);
        mvc.perform(patch("/api/usuarios/" + ana + "/contrasena").header("X-Usuario-Id", ana)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"actual\":\"Equivocada1\",\"nueva\":\"Nueva5678\"}"))
                .andExpect(status().isConflict());
        mvc.perform(patch("/api/usuarios/" + ana + "/contrasena").header("X-Usuario-Id", idAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"actual\":\"" + CLAVE + "\",\"nueva\":\"Nueva5678\"}"))
                .andExpect(status().isForbidden());
        mvc.perform(patch("/api/usuarios/" + ana + "/contrasena").header("X-Usuario-Id", ana)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"actual\":\"" + CLAVE + "\",\"nueva\":\"Nueva5678\"}"))
                .andExpect(status().isNoContent());
        mvc.perform(post("/api/usuarios/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"ana@tiotec.cl\",\"contrasena\":\"Nueva5678\"}"))
                .andExpect(status().isOk());
    }

    // ---------- roles y gestion ----------

    @Test
    void soloElAdministradorListaYCreaUsuarios() throws Exception {
        long ana = guardar("Ana", "ana@tiotec.cl", Rol.USUARIO);
        long sup = guardar("Sup", "sup@tiotec.cl", Rol.SUPERVISOR);

        mvc.perform(get("/api/usuarios").header("X-Usuario-Id", ana)).andExpect(status().isForbidden());
        mvc.perform(get("/api/usuarios").header("X-Usuario-Id", sup)).andExpect(status().isForbidden());
        mvc.perform(get("/api/usuarios").header("X-Usuario-Id", idAdmin))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(3)));
        mvc.perform(get("/api/usuarios?rol=SUPERVISOR").header("X-Usuario-Id", idAdmin))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));

        mvc.perform(post("/api/usuarios").header("X-Usuario-Id", ana).contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoAdmin("Nuevo", "n@tiotec.cl", "ADMINISTRADOR", "Clave1234")))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/usuarios").header("X-Usuario-Id", idAdmin).contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoAdmin("Tecnica", "tecnica@tiotec.cl", "TECNICO", "Clave1234")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rol").value("TECNICO"))
                .andExpect(jsonPath("$.permisos", hasSize(3)));
    }

    @Test
    void crearUsuarioComoAdminExigeContrasena() throws Exception {
        mvc.perform(post("/api/usuarios").header("X-Usuario-Id", idAdmin).contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoAdmin("Sin Clave", "sc@tiotec.cl", "USUARIO", null)))
                .andExpect(status().isConflict());
    }

    @Test
    void cadaRolTieneSusPermisos() throws Exception {
        long tec = guardar("Tec", "tec@tiotec.cl", Rol.TECNICO);
        long sup = guardar("Sup", "sup@tiotec.cl", Rol.SUPERVISOR);
        mvc.perform(get("/api/usuarios/" + tec).header("X-Usuario-Id", tec))
                .andExpect(jsonPath("$.permisos", hasSize(3)));
        mvc.perform(get("/api/usuarios/" + sup).header("X-Usuario-Id", sup))
                .andExpect(jsonPath("$.permisos", hasSize(5)));
    }

    @Test
    void adminCambiaElRolDeUnUsuario() throws Exception {
        long ana = guardar("Ana", "ana@tiotec.cl", Rol.USUARIO);
        mvc.perform(put("/api/usuarios/" + ana).header("X-Usuario-Id", idAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoAdmin("Ana", "ana@tiotec.cl", "SUPERVISOR", null)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("SUPERVISOR"));
    }

    @Test
    void noSePuedeDejarElSistemaSinAdministradorActivo() throws Exception {
        mvc.perform(put("/api/usuarios/" + idAdmin).header("X-Usuario-Id", idAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoAdmin("Admin", "admin@tiotec.cl", "USUARIO", null)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("Debe quedar al menos un administrador activo."));
    }

    @Test
    void adminNoPuedeEliminarseASiMismoPeroSiAOtros() throws Exception {
        long ana = guardar("Ana", "ana@tiotec.cl", Rol.USUARIO);
        mvc.perform(delete("/api/usuarios/" + idAdmin).header("X-Usuario-Id", idAdmin))
                .andExpect(status().isConflict());
        mvc.perform(delete("/api/usuarios/" + ana).header("X-Usuario-Id", idAdmin))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/usuarios/" + ana).header("X-Usuario-Id", idAdmin))
                .andExpect(status().isNotFound());
    }

    @Test
    void usuarioInexistenteDevuelve404() throws Exception {
        mvc.perform(delete("/api/usuarios/9999").header("X-Usuario-Id", idAdmin))
                .andExpect(status().isNotFound());
    }

    @Test
    void rolInvalidoDevuelve400() throws Exception {
        mvc.perform(post("/api/usuarios").header("X-Usuario-Id", idAdmin).contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoAdmin("X", "x@tiotec.cl", "SUPERHEROE", "Clave1234")))
                .andExpect(status().isBadRequest());
    }
}
