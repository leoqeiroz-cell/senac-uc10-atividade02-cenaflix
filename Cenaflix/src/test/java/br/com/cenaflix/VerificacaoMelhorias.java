package br.com.cenaflix;
import br.com.cenaflix.config.Conexao;
import br.com.cenaflix.dao.FilmeDAO;
import br.com.cenaflix.model.Filme;
import br.com.cenaflix.util.ExportadorCsv;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

/** Integração apenas em base vazia cujo nome termina em _TESTES. */
public final class VerificacaoMelhorias {
    private static int aprovados;
    private static void conferir(boolean ok,String descricao){
        if(!ok)throw new AssertionError(descricao);
        System.out.println("OK - "+descricao);aprovados++;
    }
    public static void main(String[] args)throws Exception{
        List<Filme> exemplo=List.of(new Filme(1,"Título; com \"aspas\"",LocalDate.of(2024,2,29),"Drama"),
                new Filme(2,"=SOMA(1;2)",LocalDate.of(2025,1,1),"Outros"),new Filme(3,"  @teste",LocalDate.of(2025,1,2),"Outros"));
        String csv=ExportadorCsv.gerar(exemplo);
        conferir(csv.startsWith("\uFEFFID;Nome;Data de lançamento;Categoria\r\n"),"Cabeçalho e BOM UTF-8 presentes");
        conferir(csv.contains("\"Título; com \"\"aspas\"\"\""),"Separador e aspas escapados no CSV");
        conferir(csv.contains("\"29/02/2024\""),"CSV apresenta datas brasileiras");
        conferir(csv.contains("\"'=SOMA(1;2)\""),"Fórmula neutralizada como texto");
        conferir(csv.contains("\"'@teste\""),"Fórmula precedida de espaços neutralizada após validação");
        conferir(ExportadorCsv.gerar(List.of()).lines().count()==1,"Exportação vazia contém somente cabeçalho");
        Path arquivo=Files.createTempFile("cenaflix-csv-", ".csv");
        try{ExportadorCsv.salvar(arquivo,exemplo);conferir(Files.readString(arquivo,StandardCharsets.UTF_8).equals(csv),"CSV salvo e relido sem perda de dados");}
        finally{Files.deleteIfExists(arquivo);}
        if(args.length>0 && args[0].equals("--integracao")){
            try(Connection c=Conexao.abrir();Statement s=c.createStatement()){
                if(c.getCatalog()==null || !c.getCatalog().endsWith("_TESTES"))
                    throw new IllegalStateException("Use uma base de testes vazia com sufixo _TESTES.");
                try(ResultSet rs=s.executeQuery("SELECT COUNT(*) FROM filmes")){
                    if(!rs.next() || rs.getInt(1)!=0)throw new IllegalStateException("A base de testes precisa estar vazia.");
                }
                try(ResultSet rs=c.getMetaData().getColumns(c.getCatalog(),null,"filmes","datalancamento")){
                    conferir(rs.next() && rs.getInt("DATA_TYPE")==java.sql.Types.DATE,"Coluna oficial datalancamento do tipo DATE");
                }
                try(ResultSet rs=c.getMetaData().getColumns(c.getCatalog(),null,"filmes","categoria")){
                    conferir(rs.next() && rs.getInt("COLUMN_SIZE")==100,"Categoria VARCHAR(100) do banco original");
                }
                try(ResultSet rs=c.getMetaData().getColumns(c.getCatalog(),null,"filmes","nome")){
                    conferir(rs.next() && rs.getInt("COLUMN_SIZE")==150,"Nome VARCHAR(150) do banco original");
                }
                try(ResultSet rs=c.getMetaData().getColumns(c.getCatalog(),null,"filmes","id")){
                    conferir(rs.next() && "YES".equals(rs.getString("IS_AUTOINCREMENT")),"ID AUTO_INCREMENT conforme script original");
                }
                try(ResultSet rs=c.getMetaData().getPrimaryKeys(c.getCatalog(),null,"filmes")){
                    conferir(rs.next() && "id".equals(rs.getString("COLUMN_NAME")) && !rs.next(),"ID é a única chave primária");
                }
            }
            FilmeDAO dao=new FilmeDAO();
            int a=dao.cadastrar(Filme.novo("O Diário d'Ana","04/10/2024","Romance"));
            int b=dao.cadastrar(Filme.novo("Cinema em 100%_Ação","02/12/2026","Documentário"));
            int d=dao.cadastrar(Filme.novo("Categoria extensa","01/01/2025","c".repeat(100)));
            conferir(a>0 && b>a && d>b,"Três IDs distintos gerados pelo banco sem informar ID no INSERT");
            conferir(dao.listar("","").size()==3,"Três inserções confirmadas com SELECT");
            Filme ana=dao.listar("Diário","Romance").get(0);
            conferir(ana.getId()==a && ana.getNome().equals("O Diário d'Ana") && ana.getDataLancamento().equals(LocalDate.of(2024,10,4)),"Apóstrofo, acentos, data e ID preservados na consulta");
            conferir(dao.listar("Diário","Drama").isEmpty(),"Filtros de nome e categoria aplicados juntos");
            conferir(dao.listar("' OR 1=1 --","").isEmpty(),"SQL digitado é tratado como dado");
            conferir(dao.listar("%","").size()==1 && dao.listar("%","").get(0).getId()==b,"Percentual pesquisado como caractere literal");
            conferir(dao.listar("_","").size()==1 && dao.listar("_","").get(0).getId()==b,"Sublinhado pesquisado como caractere literal");
            conferir(dao.listar("Categoria extensa","c".repeat(100)).get(0).getCategoria().length()==100,"Categoria com 100 caracteres gravada e recuperada");
            conferir(dao.listar("inexistente-12345","").isEmpty(),"Pesquisa sem correspondência retorna lista vazia");
            try{dao.cadastrar(new Filme(99,"ID manual",LocalDate.of(2025,1,1),"Drama"));throw new AssertionError("ID manual aceito");}
            catch(IllegalArgumentException ex){conferir(true,"DAO recusa ID manual em novo cadastro");}
        }
        System.out.println("TOTAL: "+aprovados+" verificações de melhorias aprovadas.");
    }
}
