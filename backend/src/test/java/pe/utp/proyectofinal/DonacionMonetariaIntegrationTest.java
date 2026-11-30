package pe.utp.proyectofinal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import pe.utp.proyectofinal.entity.Campana;
import pe.utp.proyectofinal.repository.CampanaRepository;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:donaciones;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect"
})
class DonacionMonetariaIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private CampanaRepository campanaRepository;

    private Long campanaId;

    @BeforeEach
    void preparar() {
        Campana campana = new Campana();
        campana.setNombre("Campaña de prueba");
        campana.setDescripcion("Prueba de progreso");
        campana.setMetaDias(10);
        campana.setPorcentaje(0);
        campana.setUbicacion("Lima");
        campana.setBeneficiarios(10);
        campana.setMeta(1000);
        campanaId = campanaRepository.save(campana).getId();
    }

    @Test
    @WithMockUser(username = "donante", roles = "USER")
    void registrarVerificarYRecalcularProgreso() throws Exception {
        String cuerpo = """
                {
                  "nombreDonante": "Ana Pérez",
                  "monto": 250.00,
                  "codigoOperacion": "555777",
                  "metodoPago": "yape",
                  "campanaId": %d
                }
                """.formatted(campanaId);

        String respuesta = mockMvc.perform(post("/api/donaciones-monetarias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.exito").value(true))
                .andExpect(jsonPath("$.data.estado").value("REGISTRADO"))
                .andReturn().getResponse().getContentAsString();

        JsonNode datos = objectMapper.readTree(respuesta);
        long donacionId = datos.path("data").path("id").asLong();

        mockMvc.perform(get("/api/campanas/" + campanaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.porcentaje").value(0));

        mockMvc.perform(post("/api/donaciones-monetarias/" + donacionId + "/verificar")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors
                                .user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.estado").value("VERIFICADO"));

        mockMvc.perform(get("/api/campanas/" + campanaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.porcentaje").value(25))
                .andExpect(jsonPath("$.recaudado").value(250.00));

        mockMvc.perform(get("/api/reportes/kpis"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalMontoRecaudado",
                        org.hamcrest.Matchers.greaterThanOrEqualTo(250.0)));
    }
}
