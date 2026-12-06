package br.com.cenaflix;
import br.com.cenaflix.model.Filme;
import java.time.LocalDate;

/** Valida os limites do script original e o preenchimento da tela. */
public final class VerificacaoCadastro {
    private static int aprovados;
    private static void conferir(boolean ok,String descricao){
        if(!ok)throw new AssertionError(descricao);
        System.out.println("OK - "+descricao);aprovados++;
    }
    private static void rejeitar(String nome,String data,String categoria,String descricao){
        try{Filme.novo(nome,data,categoria);}
        catch(IllegalArgumentException ex){conferir(true,descricao);return;}
        throw new AssertionError("Entrada inválida aceita: "+descricao);
    }
    public static void main(String[] args){
        Filme filme=Filme.novo("  Filme de teste  ","15/03/2025","  Drama  ");
        conferir(filme.getId()==0 && filme.getNome().equals("Filme de teste") && filme.getCategoria().equals("Drama"),"Novo filme sem ID manual e com espaços externos removidos");
        conferir(Filme.novo("Filme","29/02/2024","Drama").getDataLancamento().equals(LocalDate.of(2024,2,29)),"Ano bissexto aceito");
        conferir(Filme.novo("x".repeat(150),"01/01/2025","Drama").getNome().length()==150,"Nome com 150 caracteres aceito");
        conferir(Filme.novo("Filme","01/01/2025","x".repeat(100)).getCategoria().length()==100,"Categoria com 100 caracteres aceita");
        conferir(Filme.novo("Filme","01/01/2025","x".repeat(61)).getCategoria().length()==61,"Categoria acima de 60 caracteres aceita conforme banco original");
        rejeitar("  ","01/01/2025","Drama","Nome vazio rejeitado");
        rejeitar("x".repeat(151),"01/01/2025","Drama","Nome acima de 150 caracteres rejeitado");
        rejeitar("Filme","01/01/2025"," ","Categoria vazia rejeitada");
        rejeitar("Filme","01/01/2025","x".repeat(101),"Categoria acima de 100 caracteres rejeitada");
        rejeitar("Filme","31/02/2025","Drama","Dia inexistente rejeitado");
        rejeitar("Filme","29/02/2025","Drama","29 de fevereiro em ano não bissexto rejeitado");
        rejeitar("Filme","2025-03-15","Drama","Formato diferente de DD/MM/AAAA rejeitado");
        rejeitar("Filme","01/01/0999","Drama","Data fora do intervalo MySQL rejeitada");
        rejeitar("Filme","__/__/____","Drama","Máscara de data incompleta rejeitada");
        rejeitar("Filme",null,"Drama","Data ausente rejeitada");
        rejeitar(null,"01/01/2025","Drama","Nome ausente rejeitado");
        rejeitar("Filme","01/01/2025",null,"Categoria ausente rejeitada");
        conferir(new Filme(7,"Filme",LocalDate.of(2025,1,1),"Drama").getId()==7,"Modelo preserva ID de um registro consultado");
        System.out.println("TOTAL: "+aprovados+" verificações de cadastro aprovadas.");
    }
}
