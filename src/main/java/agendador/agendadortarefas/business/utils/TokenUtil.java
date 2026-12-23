package agendador.agendadortarefas.business.utils;

public class TokenUtil {
    private static final String PREFIXO_BEARER = "Bearer ";

    /**
     * Remove o prefixo "Bearer " do token, caso exista.
     *
     * @param token token com prefixo Bearer
     * @return token sem o prefixo Bearer
     */
    public static String removerBearer(String token){
        if(token != null && token.startsWith(PREFIXO_BEARER)){
            return token.substring(PREFIXO_BEARER.length());
        }

        return token;
    }

    /**
     * Adiciona o prefixo "Bearer " ao token, caso ainda não exista.
     *
     * @param token token sem prefixo Bearer
     * @return token com o prefixo Bearer
     */
    public static String adicionarBearer(String token){
        if(token != null && !token.startsWith(PREFIXO_BEARER)){
            return PREFIXO_BEARER + token;
        }

        return token;
    }
}