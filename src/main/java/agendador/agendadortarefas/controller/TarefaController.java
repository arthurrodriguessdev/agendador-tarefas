package agendador.agendadortarefas.controller;

import agendador.agendadortarefas.business.TarefaService;
import agendador.agendadortarefas.business.dto.tarefa.TarefaAdicionarDTO;
import agendador.agendadortarefas.business.dto.tarefa.TarefaAtualizarDTO;
import agendador.agendadortarefas.business.dto.tarefa.TarefaResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/tarefas")
public class TarefaController {
    private final TarefaService tarefaService;

    /**
     * Cria uma tarefa para o usuário autenticado e solicita a publicação do evento de criação.
     *
     * @param tarefaAdicionarDTO dados da tarefa enviados pelo cliente
     * @param token token bearer do cabeçalho Authorization
     * @return a tarefa criada
     */
    @PostMapping
    public ResponseEntity<TarefaResponseDTO> adicionarTarefa(
            @RequestBody @Valid TarefaAdicionarDTO tarefaAdicionarDTO,
            @RequestHeader("Authorization") String token
    ) {
        TarefaResponseDTO response = tarefaService.adicionarTarefa(tarefaAdicionarDTO, token);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Lista as tarefas do usuário autenticado.
     *
     * @param token token bearer do cabeçalho Authorization
     * @return tarefas do usuário
     */
    @GetMapping
    public ResponseEntity<List<TarefaResponseDTO>> buscarTarefasPorEmail(
            @RequestHeader("Authorization") String token
    ) {
        return ResponseEntity.ok(tarefaService.buscarTarefasPorEmail(token));
    }

    /**
     * Lista as tarefas do usuário autenticado cuja data do evento está no período informado.
     *
     * @param dataInicio início inclusivo do período
     * @param dataFim fim inclusivo do período
     * @param token token bearer do cabeçalho Authorization
     * @return tarefas encontradas no período
     */
    @GetMapping("/eventos")
    public ResponseEntity<List<TarefaResponseDTO>> buscarTarefasPorIntervaloDatas(
            @RequestParam("dataInicio")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataInicio,
            @RequestParam("dataFim")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataFim,
            @RequestHeader("Authorization") String token
    ) {
        return ResponseEntity.ok(
                tarefaService.buscarTarefasPorIntervaloDatas(dataInicio, dataFim, token)
        );
    }

    /**
     * Exclui uma tarefa pertencente ao usuário autenticado.
     *
     * @param id identificador da tarefa
     * @param token token bearer do cabeçalho Authorization
     * @return HTTP 204 após a exclusão
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarTarefa(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token
    ) {
        tarefaService.deletarTarefa(id, token);
        return ResponseEntity.noContent().build();
    }

    /**
     * Atualiza os campos informados de uma tarefa pertencente ao usuário autenticado.
     *
     * @param tarefaAtualizarDTO valores para atualização
     * @param id identificador da tarefa
     * @param token token bearer do cabeçalho Authorization
     * @return tarefa atualizada
     */
    @PutMapping("/{id}")
    public ResponseEntity<TarefaResponseDTO> atualizarDadosTarefa(
            @RequestBody @Valid TarefaAtualizarDTO tarefaAtualizarDTO,
            @PathVariable Long id,
            @RequestHeader("Authorization") String token
    ) {
        return ResponseEntity.ok(tarefaService.atualizarDadosTarefa(tarefaAtualizarDTO, id, token));
    }

    /**
     * Altera o status de uma tarefa pertencente ao usuário autenticado.
     *
     * @param id identificador da tarefa
     * @param token token bearer do cabeçalho Authorization
     * @return HTTP 200 após o cancelamento da tarefa
     */
    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<Void> cancelarTarefa(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token
    ){
        tarefaService.cancelarTarefa(id, token);
        return ResponseEntity.noContent().build();
    }

    /**
     * Reativa uma tarefa cancelada pertencente ao usuário autenticado,
     * alterando seu status para 'Pendente'.
     *
     * @param id identificador da tarefa
     * @param token token bearer do cabeçalho Authorization
     * @return HTTP 204 após a reativação da tarefa
     */
    @PatchMapping("/{id}/reativar")
    public ResponseEntity<Void> reativarTarefa(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token
    ){
        tarefaService.reativarTarefa(id, token);
        return ResponseEntity.noContent().build();
    }

    /**
     * Marca uma tarefa como 'Notificada' após o envio do e-mail para o usuário
     *
     * @param id identificador da tarefa
     * @param token token bearer do cabeçalho Authorization
     * @return HTTP 204 após a alteração do status para 'Notificada' da tarefa
     */
    @PatchMapping("/{id}/notificada")
    public ResponseEntity<Void> marcarNotificacaoComoEnviada(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token
    ){
        tarefaService.marcarNotificacaoComoEnviada(id);
        return ResponseEntity.noContent().build();
    }


    /**
     * Solicita a publicação das tarefas pendentes do usuário autenticado previstas para a próxima hora.
     *
     * @param token token bearer do cabeçalho Authorization
     * @return HTTP 200 após o envio das solicitações de publicação
     */
    @PostMapping("/proximas/notificar")
    public ResponseEntity<Void> notificarProximasTarefas(
            @RequestHeader("Authorization") String token
    ) {
        tarefaService.notificarProximasTarefas(token);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/gerar")
    public ResponseEntity<List<TarefaResponseDTO>> gerarTarefaAI(
            @RequestBody String prompt,
            @RequestHeader("Authorization") String token){
        return ResponseEntity.status(HttpStatus.CREATED).body(tarefaService.gerarTarefaAI(prompt, token));
    }
}