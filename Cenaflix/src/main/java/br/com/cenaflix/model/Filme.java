package br.com.cenaflix.model;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/** ID zero representa um filme ainda não persistido; o banco gera sua identificação. */
public final class Filme implements java.io.Serializable {
    private static final long serialVersionUID=1L;
    private static final DateTimeFormatter FORMATO=DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    /** Identificação gerada pelo banco; zero antes da persistência.
     * @serial Identificação gerada pelo banco; zero antes da persistência.
     */
    private final int id;
    /** Nome do filme ou campo para digitar seu nome.
     * @serial Nome do filme ou campo para digitar seu nome.
     */
    private final String nome;
    /** Data válida de lançamento.
     * @serial Data válida de lançamento.
     */
    private final LocalDate dataLancamento;
    /** Categoria do filme ou campo de filtro por categoria.
     * @serial Categoria do filme ou campo de filtro por categoria.
     */
    private final String categoria;
    /**
     * Valida e cria uma representação imutável do filme.
     * @param id zero para cadastro novo, positivo para registro persistido
     * @param nome nome obrigatório, até 150 caracteres após strip
     * @param dataLancamento data existente, entre os anos 1000 e 9999
     * @param categoria categoria obrigatória, até 100 caracteres após strip
     * @throws IllegalArgumentException se algum campo for inválido
     */
    public Filme(int id,String nome,LocalDate dataLancamento,String categoria) {
        if(id<0) throw new IllegalArgumentException("A identificação não pode ser negativa.");
        if(nome==null || nome.isBlank() || nome.strip().length()>150)
            throw new IllegalArgumentException("Informe o nome do filme, com até 150 caracteres.");
        if(dataLancamento==null || dataLancamento.getYear()<1000 || dataLancamento.getYear()>9999)
            throw new IllegalArgumentException("Informe uma data entre os anos 1000 e 9999.");
        if(categoria==null || categoria.isBlank() || categoria.strip().length()>100)
            throw new IllegalArgumentException("Informe a categoria, com até 100 caracteres.");
        this.id=id;this.nome=nome.strip();this.dataLancamento=dataLancamento;this.categoria=categoria.strip();
    }
    /**
     * Valida os campos digitados e cria um filme sem ID.
     * @param nome nome do filme
     * @param data data no formato DD/MM/AAAA, com validação estrita
     * @param categoria categoria informada
     * @return novo filme pronto para cadastrar
     * @throws IllegalArgumentException se a data ou outro campo for inválido
     */
    public static Filme novo(String nome,String data,String categoria) {
        LocalDate lancamento;
        try {
            if(data==null || !data.strip().matches("[0-9]{2}/[0-9]{2}/[0-9]{4}"))
                throw new DateTimeParseException("Formato inválido","",0);
            lancamento=LocalDate.parse(data.strip(),FORMATO);
        } catch(DateTimeParseException ex) {
            throw new IllegalArgumentException("Informe uma data existente no formato DD/MM/AAAA.");
        }
        return new Filme(0,nome,lancamento,categoria);
    }
    /** Consulta o valor atual.
     * @return identificação do banco, ou zero antes do cadastro
     */
    public int getId(){return id;}
    /** Consulta o valor atual.
     * @return nome validado e sem espaços nas extremidades
     */
    public String getNome(){return nome;}
    /** Consulta o valor atual.
     * @return data de lançamento
     */
    public LocalDate getDataLancamento(){return dataLancamento;}
    /** Consulta o valor atual.
     * @return categoria validada e sem espaços nas extremidades
     */
    public String getCategoria(){return categoria;}
}
