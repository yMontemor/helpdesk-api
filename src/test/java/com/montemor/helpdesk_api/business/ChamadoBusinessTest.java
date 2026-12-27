package com.montemor.helpdesk_api.business;

import com.montemor.helpdesk_api.model.Chamado;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.montemor.helpdesk_api.model.Status.ABERTO;
import static com.montemor.helpdesk_api.model.Status.FINALIZADO;
import static org.junit.jupiter.api.Assertions.*;

public class ChamadoBusinessTest {

    private ChamadoBusiness chamadoBusiness;
    private Chamado chamado;

    @BeforeEach
    public void preparar() {
        chamadoBusiness = new ChamadoBusiness();
        chamado = new Chamado();
        chamado.setTitulo("Título do Chamado");
        chamado.setDescricao("Descrição do Chamado");
        chamado.setSolicitante("Gabriel Montemor");
    }

    @Test
    public void deveCadastrarChamadoComStatusAberto() {
        // Act
        Chamado chamadoCadastrado = chamadoBusiness.cadastrar(chamado);

        // Assert
        assertEquals(ABERTO, chamadoCadastrado.getStatus());
    }

    @Test
    public void deveGerarIdsSequenciais() {
        // Arrange
        Chamado chamado2 = new Chamado();

        // Act
        Chamado primeiroChamado = chamadoBusiness.cadastrar(chamado);
        Chamado segundoChamado = chamadoBusiness.cadastrar(chamado2);

        // Assert
        assertEquals(1, primeiroChamado.getId());
        assertEquals(2, segundoChamado.getId());
    }

    @Test
    public void deveValidarChamadoComDadosCorretos() {
        // Act
        boolean resultado = chamadoBusiness.validarChamado(chamado);

        // Assert
        assertTrue(resultado);
    }

    @Test
    public void deveRejeitarChamadoComTituloVazio() {
        // Arrange
        chamado.setTitulo("");

        // Act
        boolean resultado = chamadoBusiness.validarChamado(chamado);

        // Assert
        assertFalse(resultado);
    }

    @Test
    public void deveRejeitarChamadoComDescricaoNula() {
        // Arrange
        chamado.setDescricao(null);

        // Act
        boolean resultado = chamadoBusiness.validarChamado(chamado);

        // Assert
        assertFalse(resultado);
    }

    @Test
    public void deveRejeitarChamadoComSolicitanteEmBranco() {
        // Arrange
        chamado.setSolicitante("   ");

        // Act
        boolean resultado = chamadoBusiness.validarChamado(chamado);

        // Assert
        assertFalse(resultado);
    }

    @Test
    public void deveListarChamadosCadastrados() {
        // Arrange
        Chamado chamado2 = new Chamado();
        chamadoBusiness.cadastrar(chamado);
        chamadoBusiness.cadastrar(chamado2);

        // Act
        List<Chamado> chamados = chamadoBusiness.listar();

        // Assert
        assertEquals(2, chamados.size());
    }

    @Test
    public void deveBuscarChamadoExistentePorId() {
        // Arrange
        Chamado chamadoExistente = chamadoBusiness.cadastrar(chamado);

        // Act
        Chamado chamadoEncontrado = chamadoBusiness.buscarPorId(chamadoExistente.getId());

        // Assert
        assertEquals(chamadoExistente.getId(), chamadoEncontrado.getId());
    }

    @Test
    public void deveRetornarNullAoBuscarChamadoInexistente() {
        // Act
        Chamado chamadoInexistente = chamadoBusiness.buscarPorId(99);

        // Assert
        assertNull(chamadoInexistente);
    }

    @Test
    public void deveFinalizarChamadoAberto() {
        // Arrange
        Chamado chamadoCadastrado = chamadoBusiness.cadastrar(chamado);

        // Act
        Chamado chamadoFinalizado = chamadoBusiness.finalizar(chamadoCadastrado.getId());

        // Assert
        assertEquals(FINALIZADO, chamadoFinalizado.getStatus());
    }

    @Test
    public void deveImpedirFinalizacaoDuplicada() {
        // Arrange
        chamadoBusiness.cadastrar(chamado);
        chamadoBusiness.finalizar(chamado.getId());

        // Act e Assert
        assertThrows(IllegalStateException.class, () -> chamadoBusiness.finalizar(chamado.getId()));
    }

    @Test
    public void deveRetornarNullAoFinalizarChamadoInexistente() {
        // Act
        Chamado chamadoInexistente = chamadoBusiness.finalizar(99);

        // Assert
        assertNull(chamadoInexistente);
    }

    @Test
    public void deveRejeitarChamadoComTituloNulo() {
        // Arrange
        chamado.setTitulo(null);

        // Act
        boolean resultado = chamadoBusiness.validarChamado(chamado);

        // Assert
        assertFalse(resultado);
    }

    @Test
    public void deveRejeitarChamadoComDescricaoVazia() {
        // Arrange
        chamado.setDescricao("");

        // Act
        boolean resultado = chamadoBusiness.validarChamado(chamado);

        // Assert
        assertFalse(resultado);
    }

    @Test
    public void deveRejeitarChamadoComSolicitanteNulo() {
        // Arrange
        chamado.setSolicitante(null);

        // Act
        boolean resultado = chamadoBusiness.validarChamado(chamado);

        // Assert
        assertFalse(resultado);
    }

    @Test
    public void deveBuscarSegundoChamadoDaLista() {
        // Arrange
        Chamado novoChamado = new Chamado();
        novoChamado.setTitulo("Novo chamado");
        novoChamado.setDescricao("Nova descrição");
        novoChamado.setSolicitante("Novo solicitante");
        chamadoBusiness.cadastrar(chamado);
        Chamado segundoChamado = chamadoBusiness.cadastrar(novoChamado);

        // Act
        Chamado chamadoEncontrado = chamadoBusiness.buscarPorId(segundoChamado.getId());

        // Assert
        assertEquals(segundoChamado.getId(), chamadoEncontrado.getId());
    }
}
