package agendador.agendadortarefas.business.ai;

import agendador.agendadortarefas.business.ai.interfaces.TarefaGerador;
import agendador.agendadortarefas.business.dto.tarefa.TarefaAdicionarDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RequiredArgsConstructor
@Service
public class GeminiAI implements TarefaGerador {
    private final ChatClient chatClient;
    private static final String PROMPT_GERAR_TAREFA = """
            PAPEL:
            Você é um assistente especializado em organização de tarefas.
            
            TAREFA:
            A partir da solicitação do usuário, gere uma tarefa com os seguintes campos:
            - nomeTarefa;
            - descricaoTarefa;
            - dataEvento.

            REGRAS:
            - nomeTarefa deve possuir entre 10 e 100 caracteres.
            - descricaoTarefa deve possuir entre 10 e 100 caracteres.
            - dataEvento deve seguir o padrão dd-MM-yyyy HH:mm:ss.
            - Caso o usuário não informe uma data, utilize uma data coerente
              com o contexto ou solicite esclarecimento.
            
            FORMATO:
            Retorne os dados estruturados conforme o DTO solicitado.
            
            DATA/HORA ATUAL: %s
            
            SOLICITAÇÃO DO USUÁRIO:
            """;

    @Override
    public TarefaAdicionarDTO gerar(String prompt){
        String dataAtual = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));

        return chatClient.prompt()
                .user(PROMPT_GERAR_TAREFA.formatted(dataAtual) + "\n" + prompt)
                .call()
                .entity(TarefaAdicionarDTO.class);
    }
}