package br.com.cenaflix.dao;

import br.com.cenaflix.config.Conexao;
import br.com.cenaflix.model.Filme;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * CRUD JDBC da tabela oficial {@code filmes}, sem modificar seu esquema.
 * Cada operação abre e fecha sua conexão. Valores são parâmetros de SQL.
 * Atualizações e exclusões comparam o registro lido para detectar alterações
 * concorrentes; a interface deve consultar novamente quando retornarem false.
 */
public final class FilmeDAO {
    private static final String ORIGINAL = "id=? AND CAST(nome AS BINARY)=CAST(? AS BINARY) "
            + "AND datalancamento=? AND CAST(categoria AS BINARY)=CAST(? AS BINARY)";

    /** Cria o acesso aos filmes; a conexão é aberta somente em cada operação. */
    public FilmeDAO() { }

    /**
     * Insere um novo filme e recupera a identificação AUTO_INCREMENT.
     * @param filme filme validado, com ID zero
     * @return identificação gerada pelo MySQL
     * @throws IllegalArgumentException se o ID já estiver preenchido
     * @throws SQLException se a gravação ou a confirmação do ID falhar
     */
    public int cadastrar(Filme filme) throws SQLException {
        if (filme.getId()!=0) throw new IllegalArgumentException("O banco deve gerar o ID de um novo cadastro.");
        String sql="INSERT INTO filmes (nome,datalancamento,categoria) VALUES (?,?,?)";
        try (Connection c=Conexao.abrir(); PreparedStatement p=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)) {
            dados(p,filme,1);
            if (p.executeUpdate()!=1) throw new SQLException("A inserção não confirmou uma linha gravada.");
            try (ResultSet rs=p.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
                throw new SQLException("ID não confirmado. Consulte o catálogo antes de reenviar.");
            }
        }
    }

    /**
     * Consulta por trechos de nome e categoria simultaneamente, ordenando por nome e ID.
     * A collation do banco original define a comparação de maiúsculas e acentos.
     * Caracteres %, _ e ! são pesquisados literalmente, sem ampliar o filtro.
     * @param nome trecho do nome; nulo ou vazio não restringe
     * @param categoria trecho da categoria; nulo ou vazio não restringe
     * @return lista independente de filmes, possivelmente vazia
     * @throws SQLException se a consulta falhar
     */
    public List<Filme> listar(String nome,String categoria) throws SQLException {
        String sql="SELECT id,nome,datalancamento,categoria FROM filmes "
                + "WHERE nome LIKE ? ESCAPE '!' AND categoria LIKE ? ESCAPE '!' ORDER BY nome,id";
        List<Filme> filmes=new ArrayList<>();
        try (Connection c=Conexao.abrir(); PreparedStatement p=c.prepareStatement(sql)) {
            p.setString(1,padrao(nome));p.setString(2,padrao(categoria));
            try (ResultSet rs=p.executeQuery()) {
                while (rs.next()) filmes.add(new Filme(rs.getInt("id"),rs.getString("nome"),
                        rs.getDate("datalancamento").toLocalDate(),rs.getString("categoria")));
            }
        }
        return filmes;
    }

    /**
     * Atualiza somente o filme cujo ID e dados ainda correspondem ao original.
     * @param original registro obtido na consulta
     * @param alterado novos valores, mantendo o mesmo ID positivo
     * @return true se o registro foi encontrado e atualizado; false se mudou ou foi removido
     * @throws IllegalArgumentException se os IDs não forem iguais e positivos
     * @throws SQLException se houver falha de comunicação ou SQL
     */
    public boolean atualizar(Filme original,Filme alterado) throws SQLException {
        persistido(original);
        if (original.getId()!=alterado.getId()) throw new IllegalArgumentException("A identificação do filme deve ser preservada.");
        try (Connection c=Conexao.abrir(); PreparedStatement p=c.prepareStatement(
                "UPDATE filmes SET nome=?,datalancamento=?,categoria=? WHERE "+ORIGINAL)) {
            dados(p,alterado,1);p.setInt(4,original.getId());dados(p,original,5);
            return p.executeUpdate()==1;
        }
    }

    /**
     * Exclui um único registro se os dados ainda correspondem à seleção.
     * A confirmação da pessoa usuária é responsabilidade da interface.
     * @param original registro selecionado, com ID positivo
     * @return true se excluído; false se mudou ou deixou de existir
     * @throws IllegalArgumentException se o ID não for positivo
     * @throws SQLException se a exclusão falhar
     */
    public boolean excluir(Filme original) throws SQLException {
        persistido(original);
        try (Connection c=Conexao.abrir(); PreparedStatement p=c.prepareStatement("DELETE FROM filmes WHERE "+ORIGINAL)) {
            p.setInt(1,original.getId());dados(p,original,2);
            return p.executeUpdate()==1;
        }
    }
    private static void persistido(Filme f) {
        if (f.getId()<=0) throw new IllegalArgumentException("Selecione um filme já cadastrado.");
    }
    private static void dados(PreparedStatement p,Filme f,int inicio) throws SQLException {
        p.setString(inicio,f.getNome());p.setDate(inicio+1,Date.valueOf(f.getDataLancamento()));p.setString(inicio+2,f.getCategoria());
    }
    private static String padrao(String valor) {
        String texto=valor==null ? "" : valor.strip();
        return "%"+texto.replace("!","!!").replace("%","!%").replace("_","!_")+"%";
    }
}
