package agendador.agendadortarefas.business;

import agendador.agendadortarefas.business.ai.interfaces.TarefaGerador;
import agendador.agendadortarefas.business.dto.tarefa.TarefaAdicionarDTO;
import agendador.agendadortarefas.business.dto.tarefa.TarefaAtualizarDTO;
import agendador.agendadortarefas.business.dto.tarefa.TarefaResponseDTO;
import agendador.agendadortarefas.business.mapper.TarefaMapper;
import agendador.agendadortarefas.exception.TarefaNotFound;
import agendador.agendadortarefas.infraestructure.entity.Tarefa;
import agendador.agendadortarefas.infraestructure.enums.StatusNotificacaoEnum;
import agendador.agendadortarefas.infraestructure.messaging.TaskPublisher;
import agendador.agendadortarefas.infraestructure.repository.TarefaRepository;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@RequiredArgsConstructor
@Service
@Slf4j
public class TarefaService {
    private final TarefaRepository tarefaRepository;
    private final TarefaMapper tarefaMapper;
    private final TaskPublisher taskPublisher;
    private final UsuarioService usuarioService;
    private final TarefaGerador tarefaGerador;
    private final Validator validator;

    private Tarefa getTarefaByIdAndEmail(Long id, String email) {
        return tarefaRepository.findByIdAndEmailUsuario(id, email).orElseThrow(
                () -> new TarefaNotFound("Tarefa com ID " + id + " não encontrada.")
        );
    }

    private Tarefa getTarefaById(Long id) {
        return tarefaRepository.findById(id).orElseThrow(
                () -> new TarefaNotFound("Tarefa com ID " + id + " não encontrada.")
        );
    }

    /**
     * Persiste uma tarefa para o usuário identificado pelo token e solicita a publicação do evento de criação.
     *
     * @param tarefaAdicionarDTO dados da tarefa enviados pelo cliente
     * @param token token bearer
     * @return tarefa persistida
     */
    public TarefaResponseDTO adicionarTarefa(TarefaAdicionarDTO tarefaAdicionarDTO, String token) {
        String emailUsuario = usuarioService.getEmailUsuario(token);
        Tarefa tarefaAdicionar = tarefaMapper.toTarefa(tarefaAdicionarDTO);

        // Setando valores que não são passados por parâmetros
        tarefaAdicionar.setEmailUsuario(emailUsuario);
        tarefaAdicionar.setDataCriacao(LocalDateTime.now());
        tarefaAdicionar.setStatus(StatusNotificacaoEnum.PENDENTE);

        TarefaResponseDTO tarefaCriada = tarefaMapper.toTarefaResponseDTO(tarefaRepository.save(tarefaAdicionar));
        taskPublisher.publisher(TaskPublisher.TASK_CREATED_TOPIC, tarefaCriada);
        return tarefaCriada;
    }

    /**
     * Retorna todas as tarefas do usuário identificado pelo token.
     *
     * @param token token bearer
     * @return tarefas do usuário ou uma lista vazia quando não houver tarefas
     */
    public List<TarefaResponseDTO> buscarTarefasPorEmail(String token) {
        String email = usuarioService.getEmailUsuario(token);
        return tarefaMapper.toTarefasResponseDTO(tarefaRepository.findByEmailUsuario(email));
    }

    /**
     * Retorna as tarefas do usuário autenticado dentro do período informado.
     *
     * @param dataInicio início inclusivo do período
     * @param dataFim fim inclusivo do período
     * @param token token bearer
     * @return tarefas encontradas no período ou uma lista vazia
     */
    public List<TarefaResponseDTO> buscarTarefasPorIntervaloDatas(
            LocalDateTime dataInicio,
            LocalDateTime dataFim,
            String token
    ) {
        String email = usuarioService.getEmailUsuario(token);
        return tarefaMapper.toTarefasResponseDTO(
                tarefaRepository.findByEmailUsuarioAndDataEventoBetween(email, dataInicio, dataFim)
        );
    }

    /**
     * Exclui uma tarefa pertencente ao usuário identificado pelo token.
     *
     * @param id identificador da tarefa
     * @param token token bearer
     * @throws TarefaNotFound quando a tarefa não existe ou não pertence ao usuário
     */
    public void deletarTarefa(Long id, String token){
        tarefaRepository.delete(getTarefaByIdAndEmail(id, usuarioService.getEmailUsuario(token)));
    }

    /**
     * Altera o status de uma tarefa para 'Cancelada'.
     *
     * @param id identificador da tarefa
     * @param token token bearer
     * @throws TarefaNotFound quando a tarefa não existe ou não pertence ao usuário
     * @throws IllegalStateException quando a tarefa não estiver pendente
     */
    @Transactional
    public void cancelarTarefa(Long id, String token){
        Tarefa tarefa = getTarefaByIdAndEmail(id, usuarioService.getEmailUsuario(token));
        tarefa.cancelar();
    }

    /**
     * Reativa uma tarefa cancelada, alterando seu status para 'Pendente',
     * desde que respeite a antecedência mínima de 1 hora do evento.
     *
     * @param id identificador da tarefa
     * @param token token bearer
     * @throws TarefaNotFound quando a tarefa não existe ou não pertence ao usuário
     * @throws IllegalStateException quando a tarefa não puder ser reativada
     */
    @Transactional
    public void reativarTarefa(Long id, String token){
        Tarefa tarefa = getTarefaByIdAndEmail(id, usuarioService.getEmailUsuario(token));
        tarefa.reativar();
    }

    /**
     * Marca uma tarefa 'Pendente' como 'Notificada'
     * Este método é invocado logo após o usuário ter sido notificado via e-mail
     *
     * @param id identificador da tarefa
     * @throws TarefaNotFound quando a tarefa não existe ou não pertence ao usuário
     * @throws IllegalStateException quando a tarefa não puder ser marcada como 'Notificada'
     */
    @Transactional
    public void marcarNotificacaoComoEnviada(Long id){
        log.info("Solicitada atualização do status de notificação da tarefa ID: {}", id);

        Tarefa tarefa = getTarefaById(id);
        tarefa.marcarNotificacaoComoEnviada();

        log.info("Status da tarefa ID: {} atualizado para NOTIFICADO", id);
    }

    /**
     * Atualiza os campos informados de uma tarefa pertencente ao usuário autenticado.
     *
     * @param tarefaAtualizarDTO valores para atualização
     * @param id identificador da tarefa
     * @param token token bearer
     * @return tarefa atualizada
     * @throws TarefaNotFound quando a tarefa não existe ou não pertence ao usuário
     */
    public TarefaResponseDTO atualizarDadosTarefa(TarefaAtualizarDTO tarefaAtualizarDTO, Long id, String token) {
        Tarefa tarefa = getTarefaByIdAndEmail(id, usuarioService.getEmailUsuario(token));

        // Atualizando os dados da tarefa
        if(tarefaAtualizarDTO.nomeTarefa() != null && !tarefaAtualizarDTO.nomeTarefa().isBlank()){
            tarefa.setNomeTarefa(tarefaAtualizarDTO.nomeTarefa());
        }

        if(tarefaAtualizarDTO.descricaoTarefa() != null && !tarefaAtualizarDTO.descricaoTarefa().isBlank()){
            tarefa.setDescricaoTarefa(tarefaAtualizarDTO.descricaoTarefa());
        }

        if(tarefaAtualizarDTO.dataEvento() != null){
            tarefa.setDataEvento(tarefaAtualizarDTO.dataEvento());
        }

        return tarefaMapper.toTarefaResponseDTO(tarefaRepository.save(tarefa));
    }

    private List<TarefaResponseDTO> getTarefasNotificar() {
        LocalDateTime dataInicio = LocalDateTime.now();
        LocalDateTime dataFim = dataInicio.plusHours(1);
        return tarefaMapper.toTarefasResponseDTO(
                tarefaRepository.findByDataEventoBetweenAndStatus(
                        dataInicio,
                        dataFim,
                        StatusNotificacaoEnum.PENDENTE
                )
        );
    }

    /**
     * Publica os eventos das tarefas pendentes previstas para a próxima hora
     * para consumo pelo serviço notificador.
     *
     * @param token token bearer
     */
    public void notificarProximasTarefas(String token) {
        log.info("Iniciando processamento de notificações de próximas tarefas");
        List<TarefaResponseDTO> tarefasNotificar = getTarefasNotificar();
        log.info("Quantidade de tarefas a notificar: {}", tarefasNotificar.size());

        tarefasNotificar.forEach(tarefa -> {
            log.debug("Publicando evento de notificação para a tarefa ID: {}", tarefa.id());
            taskPublisher.publisher(TaskPublisher.NEXT_TASK_TOPIC, tarefa);
        });

        log.info("Processamento de notificações de próximas tarefas finalizado");
    }

    /**
     * Gera uma ou mais tarefas a partir de um prompt utilizando inteligência artificial,
     * valida os dados gerados e persiste as tarefas no banco de dados.
     *
     * @param prompt descrição das tarefas que devem ser geradas
     * @param token token de autenticação do usuário
     * @return lista de tarefas criadas
     */
    public List<TarefaResponseDTO> gerarTarefaAI(String prompt, String token){
        List<TarefaAdicionarDTO> tarefaAdicionarDTOList = tarefaGerador.gerar(prompt);
        if(tarefaAdicionarDTOList == null || tarefaAdicionarDTOList.isEmpty()){
            throw new IllegalStateException(
                    "Não conseguimos identificar tarefas válidas na sua solicitação. Reformule o prompt com mais detalhes e tente novamente."
            );
        }

        // Verificando as regras definidas no DTO
        tarefaAdicionarDTOList.forEach(tarefa ->{
            Set<ConstraintViolation<TarefaAdicionarDTO>> camposInvalidos = validator.validate(tarefa);
            if(!camposInvalidos.isEmpty()) {
                throw new ConstraintViolationException(camposInvalidos);
            }
        });

        return tarefaAdicionarDTOList.stream()
                .map(tarefaAdicionar->adicionarTarefa(tarefaAdicionar, token))
                .toList();
    }
}