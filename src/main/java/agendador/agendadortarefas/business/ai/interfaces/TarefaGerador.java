package agendador.agendadortarefas.business.ai.interfaces;

import agendador.agendadortarefas.business.dto.tarefa.TarefaAdicionarDTO;

import java.util.List;

public interface TarefaGerador {
    List<TarefaAdicionarDTO> gerar(String prompt);
}