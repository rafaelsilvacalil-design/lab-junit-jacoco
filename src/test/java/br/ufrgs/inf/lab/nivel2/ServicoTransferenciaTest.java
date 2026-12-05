package br.ufrgs.inf.lab.nivel2;

import static org.junit.jupiter.api.Assertions.*;

import br.ufrgs.inf.lab.nivel1.Conta;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/**
 * NÍVEL 2 (semi-guiado): ServicoTransferencia.
 *
 * Aqui NÃO há os asserts: cada teste abaixo diz o CENÁRIO e o que deve
 * ser verificado. Você decide como escrever (assertEquals, assertTrue...).
 * Leia as regras R1..R5 em ServicoTransferencia.java.
 *
 * Remova o @Disabled e o fail(...) de cada teste à medida que o implementar.
 * Sinta-se livre para ACRESCENTAR testes (e usar @ParameterizedTest).
 */
class ServicoTransferenciaTest {

    private static final double DELTA = 0.001;

    private ServicoTransferencia servico;
    private Conta origem;
    private Conta destino;

    // Roda ANTES de cada teste: garante contas "limpas" (testes independentes)
    @BeforeEach
    void preparar() {
        servico = new ServicoTransferencia();
        origem = new Conta("Origem", 10_000.0);
        destino = new Conta("Destino", 0.0);
    }

    // ---------------------------------------------------------------
    // PRONTO (exemplo)
    // ---------------------------------------------------------------

    @Test
    void transferenciaPequenaDeveSerAceitaSemTarifa() {
        StatusTransferencia status = servico.transferir(origem, destino, 200.0);

        assertEquals(StatusTransferencia.OK, status);
        assertEquals(9_800.0, origem.getSaldo(), DELTA);
        assertEquals(200.0, destino.getSaldo(), DELTA);
    }

    // ---------------------------------------------------------------
    // PARA VOCÊ ESCREVER
    // ---------------------------------------------------------------

    @Test
    void transferenciaAcimaDe1000PagaTarifaDe1Porcento() {
        // act
        StatusTransferencia status = servico.transferir(origem, destino, 2000.0);
        // assert
        assertEquals(StatusTransferencia.OK, status);
        assertEquals(20.0, servico.calcularTarifa(2000.0), DELTA);
        assertEquals(7_980.0, origem.getSaldo(), DELTA);
        assertEquals(2_000.0, destino.getSaldo(), DELTA);

    }

    @Test
    void transferenciaDeExatamente1000NaoPagaTarifa() {
        // act
        StatusTransferencia status = servico.transferir(origem, destino, 1000.0);
        // assert
        assertEquals(StatusTransferencia.OK, status);
        assertEquals(0.0, servico.calcularTarifa(1000.0), DELTA);
        assertEquals(9_000.0, origem.getSaldo(), DELTA);
        assertEquals(1_000.0, destino.getSaldo(), DELTA);
    }

    @Test
    void transferenciaAcimaDoLimiteDeveSerRecusada() {
        // act
        StatusTransferencia status = servico.transferir(origem, destino, 20_000.0);
        // assert
        assertEquals(StatusTransferencia.ACIMA_DO_LIMITE, status);
        assertEquals(10_000.0, origem.getSaldo(), DELTA);
        assertEquals(0.0, destino.getSaldo(), DELTA);

    }

    @Test
    void saldoInsuficienteParaValorMaisTarifaNaoAlteraNenhumaConta() {
        // arrange
        origem = new Conta("Origem", 2_000.0);

        // act
        StatusTransferencia status = servico.transferir(origem, destino, 2_000.0);

        // assert
        assertEquals(StatusTransferencia.SALDO_INSUFICIENTE, status);
        assertEquals(2_000.0, origem.getSaldo(), DELTA);
        assertEquals(0.0, destino.getSaldo(), DELTA);
    }

    @Test
    void mesmaContaEValorInvalidoDevemSerRecusados() {
        // Cubra R1 (mesma conta) e R2 (valor zero e valor negativo).
        // Quantos testes/asserts você precisa para exercitar os DOIS lados de cada
        // "if"?
        // Em todos os casos, confira o status E que os saldos não mudaram.
        // arrange
        origem = new Conta("Origem", 2_000.0);
        // act
        StatusTransferencia statusMsmConta = servico.transferir(origem, origem, 1000.0);
        StatusTransferencia statusValorZero = servico.transferir(origem, destino, 0.0);
        StatusTransferencia statusValorNegativo = servico.transferir(origem, destino, -1000.0);

        // assert
        assertTrue(statusMsmConta == StatusTransferencia.MESMA_CONTA);
        assertTrue(statusValorZero == StatusTransferencia.VALOR_INVALIDO);
        assertTrue(statusValorNegativo == StatusTransferencia.VALOR_INVALIDO);
        assertEquals(2_000.0, origem.getSaldo(), DELTA);
        assertEquals(0.0, destino.getSaldo(), DELTA);

    }
}
