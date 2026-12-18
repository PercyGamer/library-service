package pe.intevex.library;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class LibraryServiceApplicationTests {
    private static final String CLEAN = "978-0132350884";
    private static final String EFFECTIVE = "978-0134685991";
    private static final String SPRING = "978-1617294945";
    private static final String HEAD = "978-0596009205";

    @Autowired
    private MockMvc mockMvc;

    private ResultActions solicitar(String memberId, String isbn) throws Exception {
        return mockMvc.perform(post("/loans").contentType(APPLICATION_JSON).content("""
                {"memberId":"%s","isbn":"%s"}
                """.formatted(memberId, isbn)));
    }

    private String prestar(String memberId, String isbn) throws Exception {
        String body = solicitar(memberId, isbn).andExpect(status().isCreated())
                .andExpect(jsonPath("$.fine").value(0.0))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    @Test
    void listaLosCuatroLibros() throws Exception {
        mockMvc.perform(get("/books")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[0].title").value("Clean Code"));
    }

    @Test
    void libroInexistenteRespondeProblemDetail404() throws Exception {
        mockMvc.perform(get("/books/000")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Recurso no encontrado"))
                .andExpect(jsonPath("$.instance").value("/books/000"));
    }

    @Test
    void creaUnLibro() throws Exception {
        mockMvc.perform(post("/books").contentType(APPLICATION_JSON).content("""
                {"isbn":"978-1491950357","title":"Building Microservices","author":"Sam Newman","copies":2}
                """)).andExpect(status().isCreated())
                .andExpect(header().string("Location", "/books/978-1491950357"))
                .andExpect(jsonPath("$.availableCopies").value(2));
    }

    @Test
    void rechazaUnLibroConDatosInvalidos() throws Exception {
        mockMvc.perform(post("/books").contentType(APPLICATION_JSON).content("""
                {"isbn":"978-1491950357","title":"","author":"Sam Newman","copies":0}
                """)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.length()").value(2));
        mockMvc.perform(post("/books").contentType(APPLICATION_JSON).content("""
                {"isbn":"123","title":"Building Microservices","author":"Sam Newman","copies":2}
                """)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].message").value("debe tener el formato 978-XXXXXXXXXX"));
    }

    @Test
    void rechazaUnIsbnRepetido() throws Exception {
        mockMvc.perform(post("/books").contentType(APPLICATION_JSON).content("""
                {"isbn":"978-0132350884","title":"Clean Code","author":"Robert C. Martin","copies":1}
                """)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Libro duplicado"));
    }

    @Test
    void prestaUnLibroYDescuentaUnaCopia() throws Exception {
        prestar("M-1", CLEAN);
        mockMvc.perform(get("/books/{isbn}", CLEAN)).andExpect(status().isOk())
                .andExpect(jsonPath("$.availableCopies").value(1));
    }

    @Test
    void noPrestaSiNoQuedanCopias() throws Exception {
        prestar("M-1", SPRING);
        solicitar("M-2", SPRING).andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Sin copias disponibles"))
                .andExpect(jsonPath("$.isbn").value(SPRING));
    }

    @Test
    void rechazaUnPrestamoSinSocio() throws Exception {
        mockMvc.perform(post("/loans").contentType(APPLICATION_JSON).content("""
                {"isbn":"978-0134685991"}
                """)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("memberId"));
    }

    @Test
    void noEliminaUnLibroConCopiasPrestadas() throws Exception {
        prestar("M-1", CLEAN);
        mockMvc.perform(delete("/books/{isbn}", CLEAN)).andExpect(status().isConflict());
    }

    @Test
    void listaLosPrestamosDeUnSocio() throws Exception {
        prestar("M-3", EFFECTIVE);
        prestar("M-1", CLEAN);
        mockMvc.perform(get("/members/M-3/loans")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].memberId").value("M-3"));
        mockMvc.perform(get("/members/M-99/loans")).andExpect(status().isNotFound());
    }

    @Test
    void unEstudianteNoPuedeTenerMasDeTresPrestamos() throws Exception {
        prestar("M-1", CLEAN);
        prestar("M-1", EFFECTIVE);
        prestar("M-1", HEAD);
        solicitar("M-1", CLEAN).andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Límite de préstamos"))
                .andExpect(jsonPath("$.maxLoans").value(3));
    }

    @Test
    void devuelveUnPrestamoYNoPermiteDevolverloOtraVez() throws Exception {
        String id = prestar("M-1", CLEAN);
        mockMvc.perform(post("/loans/{id}/return", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RETURNED"))
                .andExpect(jsonPath("$.fine").value(0.0));
        mockMvc.perform(post("/loans/{id}/return", id)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Operación no permitida"));
        mockMvc.perform(get("/books/{isbn}", CLEAN)).andExpect(jsonPath("$.availableCopies").value(2));
    }
}
