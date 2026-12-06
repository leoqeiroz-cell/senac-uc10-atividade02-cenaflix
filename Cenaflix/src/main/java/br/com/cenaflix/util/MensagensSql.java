package br.com.cenaflix.util;
import java.sql.SQLException;

/** Traduz falhas SQL para orientações curtas, sem expor credenciais na tela. */
public final class MensagensSql {
    private MensagensSql() { }
    /**
     * Produz orientação conforme a classe SQLState da causa.
     * @param falha exceção capturada no trabalho em segundo plano
     * @return mensagem para apresentação à pessoa usuária
     */
    public static String orientar(Throwable falha) {
        for (Throwable causa=falha;causa!=null;causa=causa.getCause()) {
            if (causa instanceof SQLException sql) {
                String estado=sql.getSQLState();
                if (estado!=null && estado.startsWith("08"))
                    return "Verifique se o MySQL está ligado e confira a conexão em db.properties.";
                if (estado!=null && estado.startsWith("22"))
                    return "Confira a data e os limites de tamanho dos campos.";
                if (estado!=null && estado.startsWith("23"))
                    return "Confira os dados informados e as restrições do banco.";
                if (estado!=null && estado.startsWith("42"))
                    return "Confira a instalação da base ATIVIDADE1 e as permissões do usuário.";
            }
        }
        return "Confira db.properties, o acesso ao MySQL e a instalação da base ATIVIDADE1.";
    }
}
