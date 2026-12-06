package br.com.cenaflix.util;

import br.com.cenaflix.model.Filme;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Exporta uma cópia dos resultados sem modificar o banco. */
public final class ExportadorCsv {
    private ExportadorCsv() { }

    /**
     * Gera CSV com BOM UTF-8, ponto e vírgula e proteção contra fórmulas.
     * @param filmes registros na ordem em que devem aparecer
     * @return conteúdo completo, incluindo cabeçalho
     */
    public static String gerar(List<Filme> filmes) {
        StringBuilder csv = new StringBuilder("\uFEFFID;Nome;Data de lançamento;Categoria\r\n");
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/uuuu");
        for (Filme f : filmes) {
            csv.append(f.getId()).append(';').append(celula(f.getNome())).append(';')
                    .append(celula(f.getDataLancamento().format(formato))).append(';')
                    .append(celula(f.getCategoria())).append("\r\n");
        }
        return csv.toString();
    }

    /**
     * Grava o CSV no caminho escolhido, substituindo seu conteúdo se existir.
     * @param destino caminho do arquivo
     * @param filmes registros a exportar
     * @throws IOException se não for possível gravar
     */
    public static void salvar(Path destino, List<Filme> filmes) throws IOException {
        Files.writeString(destino, gerar(filmes), StandardCharsets.UTF_8);
    }

    static String celula(String valor) {
        // Uma planilha não deve executar como fórmula um título digitado no cadastro.
        String inicio = valor.stripLeading();
        boolean formula = !inicio.isEmpty() && "=+-@".indexOf(inicio.charAt(0)) >= 0;
        if (formula || valor.startsWith("\t") || valor.startsWith("\r") || valor.startsWith("\n")) valor = "'" + valor;
        return "\"" + valor.replace("\"", "\"\"") + "\"";
    }
}
