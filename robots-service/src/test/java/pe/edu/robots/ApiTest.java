package pe.edu.robots;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ApiTest {
  @Autowired MockMvc mvc;

  @Test
  void catalogo() throws Exception {
    mvc.perform(get("/api/robots"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value(1));
  }

  @Test
  void inexistente() throws Exception {
    mvc.perform(get("/api/robots/99999")).andExpect(status().isNotFound());
  }

  @Test
  void cambioInvalido() throws Exception {
    mvc.perform(
            patch("/api/robots/1/estado")
                .contentType("application/json")
                .content("{\"estado\":\"NO_VALIDO\"}"))
        .andExpect(status().isBadRequest());
  }
}
