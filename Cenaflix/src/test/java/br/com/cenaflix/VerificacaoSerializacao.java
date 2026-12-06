package br.com.cenaflix;

import br.com.cenaflix.model.Filme;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Regressão do modelo serializável usado nas coleções do catálogo. */
public final class VerificacaoSerializacao {
    private static Filme exemplo() {
        return new Filme(37,"O Diário d'Ana",LocalDate.of(2024,2,29),"Drama");
    }
    private static byte[] gravar(Object objeto) throws Exception {
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();
        try(ObjectOutputStream saida=new ObjectOutputStream(bytes)){saida.writeObject(objeto);}
        return bytes.toByteArray();
    }
    private static Object ler(byte[] bytes) throws Exception {
        try(ObjectInputStream entrada=new ObjectInputStream(new ByteArrayInputStream(bytes))){return entrada.readObject();}
    }
    private static void conferirFilme(Object objeto) {
        if(!(objeto instanceof Filme filme) || filme.getId()!=37 || !filme.getNome().equals("O Diário d'Ana")
                || !filme.getDataLancamento().equals(LocalDate.of(2024,2,29)) || !filme.getCategoria().equals("Drama"))
            throw new AssertionError("Dados do filme não foram preservados.");
    }
    private static void conferirLista(Object objeto) {
        if(!(objeto instanceof ArrayList<?> lista) || lista.size()!=1)
            throw new AssertionError("Coleção do catálogo não foi preservada.");
        conferirFilme(lista.get(0));
    }
    public static void main(String[] args) throws Exception {
        ArrayList<Filme> filmes=new ArrayList<>(List.of(exemplo()));
        if(args.length==2 && args[0].equals("--gravar")) {
            Files.write(Path.of(args[1]),gravar(filmes));
            System.out.println("OK - Coleção gravada para leitura em outro JDK.");return;
        }
        if(args.length==2 && args[0].equals("--ler")) {
            conferirLista(ler(Files.readAllBytes(Path.of(args[1]))));
            System.out.println("OK - Coleção e atributos preservados na leitura entre JDKs.");return;
        }
        conferirFilme(ler(gravar(exemplo())));
        System.out.println("OK - Filme preserva identificação, nome, data e categoria após serialização.");
        conferirLista(ler(gravar(filmes)));
        System.out.println("OK - Coleção do catálogo preserva os filmes após serialização.");
        System.out.println("TOTAL: 2 verificações de serialização aprovadas.");
    }
}
