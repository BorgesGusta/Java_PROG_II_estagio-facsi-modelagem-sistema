package br.edu.unifesspa.facsi.estagio.model;

import br.edu.unifesspa.facsi.estagio.enums.AmbitoEstagio;
import br.edu.unifesspa.facsi.estagio.enums.ModalidadeEstagio;
import br.edu.unifesspa.facsi.estagio.enums.OrigemEstagio;
import br.edu.unifesspa.facsi.estagio.enums.StatusEstagio;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EstagioTest {

    private static final LocalDate SEGUNDA_FEIRA = LocalDate.of(2026, 3, 9);
    private static final LocalDate INICIO_PERIODO = LocalDate.of(2026, 3, 1);
    private static final LocalDate FIM_PERIODO = LocalDate.of(2026, 6, 30);

    private final Aluno aluno = new Aluno(1L, "Aluno Teste", "000.000.000-00", "aluno@teste.com",
            "(94) 99999-0000", "2026000000", "Sistemas de Informação", "ATIVO");
    private final Concedente concedente = new Concedente(
            "Empresa Teste",
            "00.000.000/0001-00",
            AmbitoEstagio.EXTERNO);

    @Test
    void deveSomarRegistrosDaMesmaData() {
        Estagio estagio = criarEstagioAtivo();
        registrarHoras(estagio, SEGUNDA_FEIRA, 2);
        registrarHoras(estagio, SEGUNDA_FEIRA, 4);
        registrarHoras(estagio, SEGUNDA_FEIRA.plusDays(1), 5);

        assertEquals(6, estagio.calcularHorasNaData(SEGUNDA_FEIRA));
    }

    @Test
    void deveSomarRegistrosDeSegundaASextaDaMesmaSemana() {
        Estagio estagio = criarEstagioAtivo();
        for (int dia = 0; dia < 5; dia++) {
            registrarHoras(estagio, SEGUNDA_FEIRA.plusDays(dia), 6);
        }
        registrarHoras(estagio, SEGUNDA_FEIRA.plusDays(7), 6);

        assertEquals(30, estagio.calcularHorasNaSemana(SEGUNDA_FEIRA));
    }

    @Test
    void deveIdentificarPeriodosSobrepostos() {
        Estagio primeiro = criarEstagio(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 6, 30));
        Estagio segundo = criarEstagio(LocalDate.of(2026, 5, 1), LocalDate.of(2026, 8, 31));

        assertTrue(primeiro.possuiPeriodoSobreposto(segundo));
        assertTrue(segundo.possuiPeriodoSobreposto(primeiro));
    }

    @Test
    void naoDeveIdentificarSobreposicaoEmPeriodosSeparados() {
        Estagio primeiro = criarEstagio(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 6, 30));
        Estagio segundo = criarEstagio(LocalDate.of(2026, 7, 1), LocalDate.of(2026, 8, 31));

        assertFalse(primeiro.possuiPeriodoSobreposto(segundo));
        assertFalse(segundo.possuiPeriodoSobreposto(primeiro));
    }

    @Test
    void deveConsiderarSobreposicaoQuandoUmTerminaNoDiaEmQueOutroComeca() {
        Estagio primeiro = criarEstagio(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 6, 30));
        Estagio segundo = criarEstagio(LocalDate.of(2026, 6, 30), LocalDate.of(2026, 8, 31));

        assertTrue(primeiro.possuiPeriodoSobreposto(segundo));
    }

    @Test
    void deveUsarDataFimRealNoLugarDaDataFimPrevista() {
        Estagio encerradoAntes = criarEstagio(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 8, 31));
        encerradoAntes.setDataFimReal(LocalDate.of(2026, 4, 30));
        Estagio posterior = criarEstagio(LocalDate.of(2026, 5, 1), LocalDate.of(2026, 8, 31));

        assertFalse(encerradoAntes.possuiPeriodoSobreposto(posterior));
    }

    @Test
    void deveRegistrarFrequenciaDentroDoPeriodo() {
        Estagio estagio = criarEstagioAtivo();

        assertTrue(estagio.adicionarRegistroFrequencia(criarRegistro(estagio, SEGUNDA_FEIRA, 4)));
        assertEquals(1, estagio.getRegistrosFrequencia().size());
        assertEquals(4, estagio.calcularHorasRealizadas());
    }

    @Test
    void deveRegistrarFrequenciaNoPrimeiroENoUltimoDiaDoPeriodo() {
        Estagio estagio = criarEstagioAtivo();

        assertTrue(estagio.adicionarRegistroFrequencia(criarRegistro(estagio, INICIO_PERIODO, 4)));
        assertTrue(estagio.adicionarRegistroFrequencia(criarRegistro(estagio, FIM_PERIODO, 4)));
        assertEquals(2, estagio.getRegistrosFrequencia().size());
    }

    @Test
    void naoDeveRegistrarFrequenciaAntesDoInicio() {
        Estagio estagio = criarEstagioAtivo();

        assertFalse(estagio.adicionarRegistroFrequencia(criarRegistro(estagio, INICIO_PERIODO.minusDays(1), 4)));
        assertTrue(estagio.getRegistrosFrequencia().isEmpty());
    }

    @Test
    void naoDeveRegistrarFrequenciaDepoisDoFimPrevisto() {
        Estagio estagio = criarEstagioAtivo();

        assertFalse(estagio.adicionarRegistroFrequencia(criarRegistro(estagio, FIM_PERIODO.plusDays(1), 4)));
        assertTrue(estagio.getRegistrosFrequencia().isEmpty());
    }

    @Test
    void naoDeveRegistrarFrequenciaSemData() {
        Estagio estagio = criarEstagioAtivo();

        assertFalse(estagio.adicionarRegistroFrequencia(criarRegistro(estagio, null, 4)));
        assertTrue(estagio.getRegistrosFrequencia().isEmpty());
    }

    @Test
    void naoDeveRegistrarFrequenciaComZeroHoras() {
        Estagio estagio = criarEstagioAtivo();

        assertFalse(estagio.adicionarRegistroFrequencia(criarRegistro(estagio, SEGUNDA_FEIRA, 0)));
        assertTrue(estagio.getRegistrosFrequencia().isEmpty());
    }

    @Test
    void naoDeveRegistrarFrequenciaComHorasNegativas() {
        Estagio estagio = criarEstagioAtivo();

        assertFalse(estagio.adicionarRegistroFrequencia(criarRegistro(estagio, SEGUNDA_FEIRA, -2)));
        assertTrue(estagio.getRegistrosFrequencia().isEmpty());
    }

    @Test
    void naoDeveRegistrarFrequenciaQuandoEstagioNaoEstaAtivo() {
        Estagio estagio = criarEstagio(INICIO_PERIODO, FIM_PERIODO);

        assertEquals(StatusEstagio.EM_FORMALIZACAO, estagio.getStatus());
        assertFalse(estagio.adicionarRegistroFrequencia(criarRegistro(estagio, SEGUNDA_FEIRA, 4)));
        assertTrue(estagio.getRegistrosFrequencia().isEmpty());
    }

    @Test
    void deveRegistrarFrequenciaQueExcedeLimiteDiarioESinalizarIrregularidade() {
        Estagio estagio = criarEstagioAtivo();
        registrarHoras(estagio, SEGUNDA_FEIRA, 6);

        assertTrue(estagio.adicionarRegistroFrequencia(criarRegistro(estagio, SEGUNDA_FEIRA, 2)));
        assertEquals(8, estagio.calcularHorasNaData(SEGUNDA_FEIRA));
        assertFalse(estagio.respeitaLimiteDiario());
    }

    // Testes da associação entre Aluno e Estagio

    @Test
    void alunoDeveIniciarSemEstagios() {
        assertTrue(aluno.getEstagios().isEmpty());
    }

    @Test
    void deveVincularEstagioAoAluno() {
        Estagio estagio = criarEstagio(INICIO_PERIODO, FIM_PERIODO);

        assertSame(aluno, estagio.getAluno());
        assertTrue(aluno.getEstagios().contains(estagio));
    }

    @Test
    void alunoDevePossuirVariosEstagios() {
        Estagio primeiro = criarEstagio(INICIO_PERIODO, FIM_PERIODO);
        Estagio segundo = criarEstagio(INICIO_PERIODO, FIM_PERIODO);

        assertEquals(2, aluno.getEstagios().size());
        assertTrue(aluno.getEstagios().contains(primeiro));
        assertTrue(aluno.getEstagios().contains(segundo));
    }

    @Test
    void naoDeveDuplicarEstagioNaLista() {
        Estagio estagio = criarEstagio(INICIO_PERIODO, FIM_PERIODO);

        estagio.setAluno(aluno);

        assertEquals(1, aluno.getEstagios().size());
    }

    @Test
    void deveAtualizarVinculoAoTrocarAluno() {
        Estagio estagio = criarEstagio(INICIO_PERIODO, FIM_PERIODO);

        Aluno outroAluno = new Aluno(2L, "Outro Aluno",
                "111.111.111-11", "outro@teste.com",
                "(94) 99999-1111", "2026000001",
                "Sistemas de Informação", "ATIVO");

        estagio.setAluno(outroAluno);

        assertTrue(aluno.getEstagios().isEmpty());
        assertTrue(outroAluno.getEstagios().contains(estagio));
        assertSame(outroAluno, estagio.getAluno());
    }

    @Test
    void naoDeveAceitarAlunoNulo() {
        Estagio estagio = criarEstagio(INICIO_PERIODO, FIM_PERIODO);

        assertThrows(IllegalArgumentException.class,
                () -> estagio.setAluno(null));

        assertSame(aluno, estagio.getAluno());
    }

    @Test
    void naoDevePermitirAlteracaoDiretaDaLista() {
        criarEstagio(INICIO_PERIODO, FIM_PERIODO);

        assertThrows(UnsupportedOperationException.class,
                () -> aluno.getEstagios().clear());

        assertEquals(1, aluno.getEstagios().size());
    }

    // Testes da associação entre Profissional e Estagio

    @Test
    void deveVincularSupervisorDaMesmaConcedente() {
        Estagio estagio = criarEstagio(INICIO_PERIODO, FIM_PERIODO);
        Profissional supervisor = new Profissional(
                3L, "Carlos", "111.111.111-11", "carlos@teste.com",
                "99999-1111", "Analista de Sistemas", "Analista",
                "REG-001", concedente);

        estagio.setSupervisor(supervisor);

        assertSame(supervisor, estagio.getSupervisor());
    }

    @Test
    void naoDeveAceitarSupervisorDeOutraConcedente() {
        Estagio estagio = criarEstagio(INICIO_PERIODO, FIM_PERIODO);
        Concedente outraEmpresa = new Concedente(
                "Outra Empresa", "11.111.111/0001-11",
                AmbitoEstagio.EXTERNO);
        Profissional supervisor = new Profissional(
                3L, "Carlos", "111.111.111-11", "carlos@teste.com",
                "99999-1111", "Analista de Sistemas", "Analista",
                "REG-001", outraEmpresa);

        assertThrows(IllegalArgumentException.class,
                () -> estagio.setSupervisor(supervisor));
    }

    @Test
    void naoDeveCriarProfissionalSemConcedente() {
        assertThrows(IllegalArgumentException.class,
                () -> new Profissional(
                        3L, "Carlos", "111.111.111-11", "carlos@teste.com",
                        "99999-1111", "Analista de Sistemas", "Analista",
                        "REG-001", null));
    }

    @Test
    void naoDeveTrocarConcedenteComSupervisorVinculado() {
        Estagio estagio = criarEstagio(INICIO_PERIODO, FIM_PERIODO);
        Profissional supervisor = new Profissional(
                3L, "Carlos", "111.111.111-11", "carlos@teste.com",
                "99999-1111", "Analista de Sistemas", "Analista",
                "REG-001", concedente);
        estagio.setSupervisor(supervisor);
        Concedente outraEmpresa = new Concedente(
                "Outra Empresa",
                "11.111.111/0001-11",
                AmbitoEstagio.EXTERNO);

        assertThrows(IllegalArgumentException.class,
                () -> estagio.setConcedente(outraEmpresa));
        assertSame(concedente, estagio.getConcedente());
    }

    @Test
    void deveObterAmbitoDaConcedente() {
        Estagio estagio = criarEstagio(INICIO_PERIODO, FIM_PERIODO);

        assertEquals(AmbitoEstagio.EXTERNO, estagio.getAmbito());
    }

    @Test
    void deveAtualizarAmbitoAoTrocarConcedente() {
        Estagio estagio = criarEstagio(INICIO_PERIODO, FIM_PERIODO);

        Concedente universidade = new Concedente(
                "Unifesspa",
                "DOCUMENTO-TESTE",
                AmbitoEstagio.INTERNO);

        estagio.setConcedente(universidade);

        assertEquals(AmbitoEstagio.INTERNO, estagio.getAmbito());
    }

    @Test
    void deveAceitarProfessorComoSupervisorInterno() {
        Estagio estagio = criarEstagio(INICIO_PERIODO, FIM_PERIODO);

        Concedente universidade = new Concedente(
                "Unifesspa", "DOCUMENTO-TESTE",
                AmbitoEstagio.INTERNO);

        estagio.setConcedente(universidade);

        Professor professor = new Professor(
                4L, "Professor Teste", "222.222.222-22",
                "professor@teste.com", "99999-2222",
                "SIAPE-001", "FACSI");

        estagio.setSupervisor(professor);

        assertSame(professor, estagio.getSupervisor());
    }

    @Test
    void naoDeveAceitarProfessorComoSupervisorExterno() {
        Estagio estagio = criarEstagio(INICIO_PERIODO, FIM_PERIODO);

        Professor professor = new Professor(
                4L, "Professor Teste", "222.222.222-22",
                "professor@teste.com", "99999-2222",
                "SIAPE-001", "FACSI");

        assertThrows(IllegalArgumentException.class,
                () -> estagio.setSupervisor(professor));
    }

    @Test
    void naoDeveAceitarAlunoComoSupervisor() {
        Estagio estagio = criarEstagio(INICIO_PERIODO, FIM_PERIODO);

        assertThrows(IllegalArgumentException.class,
                () -> estagio.setSupervisor(aluno));
    }

    @Test
    void naoDeveTrocarParaConcedenteExternaComProfessor() {
        Estagio estagio = criarEstagio(INICIO_PERIODO, FIM_PERIODO);

        Concedente universidade = new Concedente(
                "Unifesspa", "DOCUMENTO-TESTE",
                AmbitoEstagio.INTERNO);

        estagio.setConcedente(universidade);

        Professor professor = new Professor(
                4L, "Professor Teste", "222.222.222-22",
                "professor@teste.com", "99999-2222",
                "SIAPE-001", "FACSI");

        estagio.setSupervisor(professor);

        assertThrows(IllegalArgumentException.class,
                () -> estagio.setConcedente(concedente));

        assertSame(universidade, estagio.getConcedente());
    }

    private Estagio criarEstagio(LocalDate dataInicio, LocalDate dataFimPrevista) {
        Estagio estagio = new Estagio(
                aluno, concedente,
                ModalidadeEstagio.OBRIGATORIO,
                OrigemEstagio.CONTATO_DIRETO);

        estagio.setDataInicio(dataInicio);
        estagio.setDataFimPrevista(dataFimPrevista);

        return estagio;
    }

    private Estagio criarEstagioAtivo() {
        Estagio estagio = criarEstagio(INICIO_PERIODO, FIM_PERIODO);

        Convenio convenio = new Convenio("CONV-TESTE", concedente);
        convenio.setDataInicio(LocalDate.of(2026, 1, 1));
        convenio.setDataFim(LocalDate.of(2030, 12, 31));
        estagio.setConvenio(convenio);

        estagio.setTermoCompromisso(new TermoCompromisso(estagio, INICIO_PERIODO));
        estagio.adicionarPlanoAtividades(new PlanoAtividades(estagio, "Desenvolvimento de Software"));

        ApoliceSeguro apolice = new ApoliceSeguro("AP-TESTE", "Seguradora Teste");
        apolice.setDataInicio(LocalDate.of(2026, 1, 1));
        apolice.setDataFim(LocalDate.of(2026, 12, 31));
        estagio.adicionarApolice(apolice);

        assertTrue(estagio.iniciar(), "O estágio de teste deveria iniciar com a documentação completa");
        return estagio;
    }

    private RegistroFrequencia criarRegistro(Estagio estagio, LocalDate data, int horas) {
        return new RegistroFrequencia(data, horas, "Atividade de teste", estagio);
    }

    private void registrarHoras(Estagio estagio, LocalDate data, int horas) {
        estagio.adicionarRegistroFrequencia(criarRegistro(estagio, data, horas));
    }
}
