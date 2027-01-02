package agendador.agendadortarefas.infraestructure.entity;

import agendador.agendadortarefas.infraestructure.enums.StatusNotificacaoEnum;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Entity
@Getter
@Setter
@Table(name = "tarefa")
@Builder
public class Tarefa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nome_tarefa", length = 100)
    private String nomeTarefa;

    @Column(name = "descricao_tarefa")
    private String descricaoTarefa;

    @Column(name = "data_criacao")
    private LocalDateTime dataCriacao;

    @Column(name = "data_evento")
    private LocalDateTime dataEvento;

    @Column(name = "email_usuario")
    private String emailUsuario;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private StatusNotificacaoEnum status;

    /**
     * Altera o status de uma tarefa de 'Cancelada' para 'Pendente',
     * desde que ela esteja a pelo menos 1 hora do horário do evento.
     *
     * @throws IllegalStateException quando a tarefa não estiver cancelada
     * ou não possuir pelo menos 1 hora de antecedência.
     */
    public void reativar(){
        if(!this.status.equals(StatusNotificacaoEnum.CANCELADO)){
            throw new IllegalStateException("Não é possível reativar uma tarefa que está pendente ou já foi notificada.");
        }

        // Considera um intervalo de 1h
        if(LocalDateTime.now().plusHours(1).isAfter(this.dataEvento)){
            throw new IllegalStateException("Não é possível reativar uma tarefa com menos de 1 hora de antecedência.");
        }

        this.status = StatusNotificacaoEnum.PENDENTE;
    }

    /**
     * Altera o status de uma tarefa de 'Pendente' para 'Cancelada'.
     *
     * @throws IllegalStateException quando a tarefa já estiver cancelada ou notificada.
     */
    public void cancelar(){
        if(!this.status.equals(StatusNotificacaoEnum.PENDENTE)){
            throw new IllegalStateException("Não é possível cancelar uma tarefa que já foi cancelada ou notificada.");
        }

        this.status = StatusNotificacaoEnum.CANCELADO;
    }

    /**
     * Altera o status de uma tarefa de 'Pendente' para 'Notificada'.
     *
     * @throws IllegalStateException quando a tarefa não estiver pendente de notificação
     */
    public void marcarNotificacaoComoEnviada(){
        if(!this.status.equals(StatusNotificacaoEnum.PENDENTE)){
            throw new IllegalStateException("Não é possível marcar uma tarefa como notificada se ela não estiver pendente.");
        }

        this.status = StatusNotificacaoEnum.NOTIFICADO;
    }

    /**
     * Inicializa valores padrão de uma tarefa ao ser criada
     *
     * @param emailUsuario e-mail do usuário dono da tarefa
     */
    public void inicializar(String emailUsuario){
        this.emailUsuario = emailUsuario;
        this.dataCriacao = LocalDateTime.now();
        this.status = StatusNotificacaoEnum.PENDENTE;
    }

    /**
     * Atualiza os dados de uma tarefa, modificando somente os campos
     * que receberam valores diferentes de null.
     *
     * @param nomeTarefa novo nome da tarefa, ou null para manter o atual.
     * @param descricaoTarefa nova descrição da tarefa, ou null para manter a atual.
     * @param dataEvento nova data do evento, ou null para manter a atual.
     */
    public void atualizar(String nomeTarefa, String descricaoTarefa, LocalDateTime dataEvento){
        if(nomeTarefa != null) this.nomeTarefa = nomeTarefa;
        if(descricaoTarefa != null) this.descricaoTarefa = descricaoTarefa;
        if(dataEvento != null) this.dataEvento = dataEvento;
    }
}