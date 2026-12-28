package agendador.agendadortarefas.business.ai;

import agendador.agendadortarefas.business.ai.interfaces.TarefaGerador;
import agendador.agendadortarefas.business.dto.tarefa.TarefaAdicionarDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RequiredArgsConstructor
@Service
public class GeminiAI implements TarefaGerador {
    private final ChatClient chatClient;
    private static final String PROMPT_GERAR_TAREFA = """
            <contexto>
                <papel>
                    Você é um assistente especializado em organização de tarefas.
                </papel>

                <objetivo>
                    Transformar a solicitação do usuário em uma tarefa estruturada.
                </objetivo>
            </contexto>

            <regras>
                <nome_tarefa>
                    Deve possuir entre 10 e 100 caracteres.
                </nome_tarefa>

                <descricao_tarefa>
                    Deve possuir entre 10 e 500 caracteres.
                </descricao_tarefa>

                <data_evento>
                    Deve ser uma data futura.
                    Utilize obrigatoriamente o formato dd-MM-yyyy HH:mm:ss.
                    Se o usuário informar apenas a data, utilize 12:00:00.
                    Se não informar data, não invente uma data.
                </data_evento>

                <validacao>
                    Todos os campos são obrigatórios.
                    Caso não seja possível gerar uma tarefa válida,
                    retorne uma lista vazia.
                </validacao>           

                <multiplas_tarefas>
                    Identifique todas as atividades distintas mencionadas pelo usuário.
                    Gere uma tarefa para cada atividade identificada.
                    Mesmo quando houver apenas uma atividade, retorne uma lista
                    contendo uma única tarefa.
                    Não divida uma mesma atividade em várias tarefas sem necessidade.
                </multiplas_tarefas>
                
            </regras>

            <formato_saida>
                Retorne os dados estruturados conforme o DTO TarefaAdicionarDTO.
            </formato_saida>
            """;

    @Override
    public List<TarefaAdicionarDTO> gerar(String prompt){
        String dataActual = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));

        String userPrompt = """
                <data_hora_atual>
                    %s
                </data_hora_atual>
                
                <solicitacao_usuario>
                    %s
                </solicitacao_usuario>
                """.formatted(dataActual, prompt);

        return chatClient.prompt()
                .system(PROMPT_GERAR_TAREFA)
                .user(userPrompt)
                .call()
                .entity(new ParameterizedTypeReference<List<TarefaAdicionarDTO>>(){});
    }
}