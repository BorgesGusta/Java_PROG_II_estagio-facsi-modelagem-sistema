package br.edu.unifesspa.facsi.estagio.controller;

import br.edu.unifesspa.facsi.estagio.repository.AlunoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AlunoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AlunoRepository alunoRepository;

    @BeforeEach
    void limparBanco() {
        alunoRepository.deleteAll();
    }

    @Test
    void deveCadastrarAluno() throws Exception {
        String json = """
                {
                    "nome": "Gustavo Borges",
                    "cpf": "12345678900",
                    "email": "gustavo@exemplo.com",
                    "telefone": "94999999999",
                    "matricula": "20260001",
                    "curso": "Sistemas de Informação",
                    "situacaoAcademica": "ATIVO"
                }
                """;

        mockMvc.perform(post("/api/alunos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nome").value("Gustavo Borges"))
                .andExpect(jsonPath("$.matricula").value("20260001"));
    }

    @Test
    void deveListarAlunos() throws Exception {
        cadastrarAluno();

        mockMvc.perform(get("/api/alunos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Gustavo Borges"));
    }

    @Test
    void deveBuscarAlunoPorId() throws Exception {
        cadastrarAluno();

        Long id = alunoRepository.findAll().get(0).getId();

        mockMvc.perform(get("/api/alunos/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.nome").value("Gustavo Borges"));
    }

    @Test
    void deveRetornar404AoBuscarAlunoInexistente() throws Exception {
        mockMvc.perform(get("/api/alunos/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveAtualizarAluno() throws Exception {
        cadastrarAluno();

        Long id = alunoRepository.findAll().get(0).getId();

        String jsonAtualizado = """
                {
                    "nome": "Gustavo Borges Atualizado",
                    "cpf": "12345678900",
                    "email": "gustavo@facsi.edu.br",
                    "telefone": "94988888888",
                    "matricula": "20260001",
                    "curso": "Sistemas de Informação",
                    "situacaoAcademica": "ATIVO"
                }
                """;

        mockMvc.perform(put("/api/alunos/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonAtualizado))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Gustavo Borges Atualizado"))
                .andExpect(jsonPath("$.email").value("gustavo@facsi.edu.br"));
    }

    @Test
    void deveExcluirAluno() throws Exception {
        cadastrarAluno();

        Long id = alunoRepository.findAll().get(0).getId();

        mockMvc.perform(delete("/api/alunos/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/alunos/{id}", id))
                .andExpect(status().isNotFound());
    }

    private void cadastrarAluno() throws Exception {
        String json = """
                {
                    "nome": "Gustavo Borges",
                    "cpf": "12345678900",
                    "email": "gustavo@exemplo.com",
                    "telefone": "94999999999",
                    "matricula": "20260001",
                    "curso": "Sistemas de Informação",
                    "situacaoAcademica": "ATIVO"
                }
                """;

        mockMvc.perform(post("/api/alunos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());
    }
}
