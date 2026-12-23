package domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Estado privado de uma pessoa sobre uma obra, com datas controladas por Clock.
 * Registros do fluxo de conversão legado podem permanecer sem usuarioId.
 */
public final class Registro {
    private static final BigDecimal NOTA_MINIMA = new BigDecimal("0.5");
    private static final BigDecimal NOTA_MAXIMA = new BigDecimal("5.0");
    private static final BigDecimal PASSO_NOTA = new BigDecimal("0.5");

    private final UUID id;
    private final UUID obraId;
    private final UUID usuarioId;
    private final Clock clock;
    private StatusRegistro status;
    private BigDecimal nota;
    private String resenha;
    private final LocalDateTime dataCriacao;
    private LocalDateTime dataAtualizacao;
    private LocalDate dataConclusao;

    /**
     * Cria um registro e inicializa datas usando o relógio recebido.
     *
     * @param id identificador UUID do registro
     * @param obraId identificador UUID da obra existente
     * @param usuarioId UUID obrigatório do proprietário; ausência de usuário só existe nos modelos do terminal legado
     * @param status status inicial do registro
     * @param nota nota opcional entre 0,5 e 5 em passos de 0,5
     * @param resenha resenha opcional
     * @param clock relógio para datas determinísticas
     * @throws IllegalArgumentException quando os dados iniciais forem inválidos
     */
    public Registro(
            UUID id,
            UUID obraId,
            UUID usuarioId,
            StatusRegistro status,
            BigDecimal nota,
            String resenha,
            Clock clock) {
        this(id, obraId, usuarioId, status, nota, resenha, clock,
                null, false, true);
    }

    /**
     * Cria um registro legado sem proprietário. O acesso público é necessário porque
     * o conversor fica em {@code domain.legacy}, que é um pacote distinto em Java.
     */
    public static Registro legadoSemDono(
            UUID id,
            UUID obraId,
            StatusRegistro status,
            BigDecimal nota,
            String resenha,
            LocalDate dataConclusao,
            Clock clock) {
        return new Registro(id, obraId, null, status, nota, resenha, clock,
                dataConclusao, true, false);
    }

    private Registro(
            UUID id,
            UUID obraId,
            UUID usuarioId,
            StatusRegistro status,
            BigDecimal nota,
            String resenha,
            Clock clock,
            LocalDate dataConclusao,
            boolean permiteSemDono,
            boolean usarDataAtual) {
        if (id == null) {
            throw new IllegalArgumentException("O identificador UUID do registro é obrigatório.");
        }
        if (obraId == null) {
            throw new IllegalArgumentException("O identificador UUID da obra é obrigatório.");
        }
        if (usuarioId == null && !permiteSemDono) {
            throw new IllegalArgumentException("O identificador do usuário é obrigatório.");
        }
        if (status == null) {
            throw new IllegalArgumentException("O status do registro é obrigatório.");
        }
        if (clock == null) {
            throw new IllegalArgumentException("O relógio é obrigatório.");
        }
        this.id = id;
        this.obraId = obraId;
        this.status = status;
        this.nota = validarNota(nota);
        this.resenha = normalizarResenha(resenha);
        this.clock = clock;
        this.dataCriacao = LocalDateTime.now(clock);
        this.dataAtualizacao = dataCriacao;
        this.dataConclusao = status == StatusRegistro.CONCLUIDO
                ? (usarDataAtual ? LocalDate.now(clock) : dataConclusao)
                : null;
        this.usuarioId = usuarioId;
    }

    /** Altera o status e mantém somente a data de conclusão atual. */
    public void alterarStatus(StatusRegistro novoStatus) {
        if (novoStatus == null) {
            throw new IllegalArgumentException("O status do registro é obrigatório.");
        }
        LocalDateTime agora = LocalDateTime.now(clock);
        LocalDate novaDataConclusao = dataConclusao;
        if (novoStatus == StatusRegistro.CONCLUIDO && status != StatusRegistro.CONCLUIDO) {
            novaDataConclusao = LocalDate.now(clock);
        } else if (novoStatus != StatusRegistro.CONCLUIDO) {
            novaDataConclusao = null;
        }
        status = novoStatus;
        dataConclusao = novaDataConclusao;
        dataAtualizacao = agora;
    }

    /** Define ou remove a nota, sem depender do status. */
    public void definirNota(BigDecimal novaNota) {
        BigDecimal notaValidada = validarNota(novaNota);
        nota = notaValidada;
        dataAtualizacao = LocalDateTime.now(clock);
    }

    /** Define ou remove a resenha; texto em branco é normalizado para null. */
    public void definirResenha(String novaResenha) {
        String resenhaNormalizada = normalizarResenha(novaResenha);
        resenha = resenhaNormalizada;
        dataAtualizacao = LocalDateTime.now(clock);
    }

    public UUID getId() {
        return id;
    }

    public UUID getObraId() {
        return obraId;
    }

    public UUID getUsuarioId() {
        return usuarioId;
    }

    public StatusRegistro getStatus() {
        return status;
    }

    public BigDecimal getNota() {
        return nota;
    }

    public String getResenha() {
        return resenha;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public LocalDateTime getDataAtualizacao() {
        return dataAtualizacao;
    }

    public LocalDate getDataConclusao() {
        return dataConclusao;
    }

    private static BigDecimal validarNota(BigDecimal valor) {
        if (valor == null) {
            return null;
        }
        final BigDecimal normalizada;
        try {
            normalizada = valor.setScale(1, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("A nota deve avançar em passos de 0,5.", e);
        }
        if (normalizada.compareTo(NOTA_MINIMA) < 0 || normalizada.compareTo(NOTA_MAXIMA) > 0) {
            throw new IllegalArgumentException("A nota deve estar entre 0,5 e 5.");
        }
        if (normalizada.remainder(PASSO_NOTA).compareTo(BigDecimal.ZERO) != 0) {
            throw new IllegalArgumentException("A nota deve avançar em passos de 0,5.");
        }
        return normalizada;
    }

    private static String normalizarResenha(String valor) {
        return valor == null || valor.isBlank() ? null : valor;
    }
}
