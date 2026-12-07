package agendador.agendadortarefas.business.ai.interfaces;

import agendador.agendadortarefas.business.dto.tarefa.TarefaAdicionarDTO;

public interface TarefaGerador {
    TarefaAdicionarDTO gerar(String prompt);
}