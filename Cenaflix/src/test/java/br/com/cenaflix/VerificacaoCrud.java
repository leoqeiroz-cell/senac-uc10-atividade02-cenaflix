package br.com.cenaflix;

import br.com.cenaflix.config.Conexao;
import br.com.cenaflix.dao.FilmeDAO;
import br.com.cenaflix.model.Filme;
import br.com.cenaflix.util.MensagensSql;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

/** Verificação real do CRUD; recusa bases sem sufixo _TESTES e bases não vazias. */
public final class VerificacaoCrud {
    private static int total;
    private VerificacaoCrud() { }
    private static void conferir(boolean valor,String caso) {
        if(!valor)throw new AssertionError(caso);
        System.out.println("OK - "+caso);total++;
    }
    private static Filme obter(FilmeDAO dao,int id) throws SQLException {
        return dao.listar("","").stream().filter(f->f.getId()==id).findFirst().orElseThrow();
    }
    /** @param args não utilizados @throws Exception se qualquer verificação falhar */
    public static void main(String[] args) throws Exception {
        try(Connection c=Conexao.abrir();Statement s=c.createStatement()) {
            if(c.getCatalog()==null || !c.getCatalog().endsWith("_TESTES"))throw new IllegalStateException("Use base isolada com sufixo _TESTES.");
            try(ResultSet rs=s.executeQuery("SELECT COUNT(*) FROM filmes")) {
                if(!rs.next() || rs.getInt(1)!=0)throw new IllegalStateException("A base de teste deve estar vazia.");
            }
        }
        FilmeDAO dao=new FilmeDAO();
        int a=dao.cadastrar(Filme.novo("O Diário d'Ana","29/02/2024","Drama"));
        int b=dao.cadastrar(Filme.novo("Cinema em 100%_Ação!","01/12/2026","Ação e aventura"));
        int c=dao.cadastrar(Filme.novo("Título para editar","05/12/2026","Drama histórico"));
        conferir(a>0 && b!=a && c!=a && c!=b,"CREATE: IDs automáticos distintos");
        conferir(dao.listar("","").size()==3,"READ: três registros persistidos");
        conferir(dao.listar("diário","dra").get(0).getId()==a,"Filtros parciais de nome e categoria combinados");
        conferir(dao.listar("","DRA").size()==2,"Categoria parcial sem distinguir maiúsculas, conforme collation original");
        conferir(dao.listar("","avent").size()==1,"Trecho no meio da categoria");
        conferir(dao.listar("inexistente","").isEmpty(),"Consulta sem correspondência retorna vazio");
        conferir(dao.listar("' OR 1=1 --","").isEmpty(),"Nome com SQL é tratado literalmente");
        conferir(dao.listar("","' OR 1=1 --").isEmpty(),"Categoria com SQL é tratada literalmente");
        conferir(dao.listar("%","").size()==1,"Percentual literal no nome");
        conferir(dao.listar("_","").size()==1,"Sublinhado literal no nome");
        conferir(dao.listar("!","").size()==1,"Escape literal no nome");
        Filme antes=obter(dao,c);
        Filme depois=new Filme(c,"Memórias d'Água",LocalDate.of(2024,2,29),"Documentário 100%_!");
        conferir(dao.atualizar(antes,depois),"UPDATE: registro selecionado alterado");
        Filme lido=obter(dao,c);
        conferir(lido.getId()==c && lido.getNome().equals(depois.getNome()) && lido.getCategoria().equals(depois.getCategoria()) && lido.getDataLancamento().equals(depois.getDataLancamento()),"SELECT confirma nome, data, categoria e mesmo ID após UPDATE");
        conferir(obter(dao,a).getNome().equals("O Diário d'Ana") && obter(dao,b).getNome().equals("Cinema em 100%_Ação!"),"UPDATE preserva os outros filmes");
        conferir(dao.listar("","%").size()==1 && dao.listar("","_").size()==1 && dao.listar("","!").size()==1,"Caracteres especiais literais na categoria");
        conferir(!dao.atualizar(antes,new Filme(c,"Desatualizado",LocalDate.of(2025,1,1),"Outro")),"UPDATE recusa cópia desatualizada");
        conferir(!dao.excluir(antes),"DELETE recusa cópia desatualizada");
        conferir(dao.atualizar(lido,lido),"Salvar sem mudanças mantém confirmação consistente");
        try {dao.atualizar(lido,new Filme(a,"Outro",LocalDate.of(2025,1,1),"Drama"));throw new AssertionError("Troca de ID aceita");}
        catch(IllegalArgumentException ex){conferir(true,"UPDATE recusa troca do ID");}
        try {dao.excluir(Filme.novo("Novo","01/01/2025","Drama"));throw new AssertionError("ID zero aceito");}
        catch(IllegalArgumentException ex){conferir(true,"DELETE recusa ID zero");}
        conferir(dao.excluir(lido),"DELETE exclui o registro selecionado");
        conferir(dao.listar("Memórias","").isEmpty() && dao.listar("","").size()==2,"SELECT confirma exclusão e preservação dos outros registros");
        conferir(!dao.excluir(lido),"DELETE repetido não informa sucesso indevido");
        conferir(!dao.atualizar(lido,lido),"UPDATE de registro removido não informa sucesso");
        conferir(MensagensSql.orientar(new SQLException("teste","08001")).contains("ligado"),"Mensagem sugere verificar conexão em falha de rede");
        conferir(MensagensSql.orientar(new SQLException("teste","42000")).contains("permissões"),"Mensagem sugere verificar instalação e permissões");
        System.out.println("TOTAL: "+total+" verificações CRUD aprovadas.");
    }
}
