package utilitario;

import modelo.Evento;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class EventoDAO {
    private static final String ARQUIVO = "events.data"; // arquivo será criado na pasta do projeto
    private static final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // Salvar lista de eventos no arquivo
    public static void salvar(List<Evento> eventos) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ARQUIVO))) {
            for (Evento e : eventos) {
                // salvar campos separados por |
                bw.write(e.getNome() + "|" + e.getEndereco() + "|" + e.getCategoria() + "|" +
                        e.getHorario().format(fmt) + "|" + e.getDescricao());
                bw.newLine();
            }
        } catch (IOException ex) {
            System.out.println("Erro ao salvar eventos: " + ex.getMessage());
        }
    }

    // Carregar lista de eventos do arquivo
    public static List<Evento> carregar() {
        List<Evento> eventos = new ArrayList<>();
        File f = new File(ARQUIVO);

        eventos.sort(Comparator.comparing(Evento::getHorario));

        if (!f.exists()) {
            try {
                f.createNewFile(); // cria o arquivo caso não exista
            } catch (IOException e) {
                System.out.println("Erro ao criar o arquivo events.data: " + e.getMessage());
            }
            return eventos;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                String[] partes = linha.split("\\|");
                if (partes.length < 5) continue; // ignorar linhas inválidas

                String nome = partes[0];
                String endereco = partes[1];
                Evento.Categoria categoria = Evento.Categoria.valueOf(partes[2]);
                LocalDateTime horario = LocalDateTime.parse(partes[3], fmt);
                String descricao = partes[4];

                eventos.add(new Evento(nome, endereco, categoria, horario, descricao));
            }
        } catch (IOException e) {
            System.out.println("Erro ao carregar eventos: " + e.getMessage());
        }

        return eventos;
    }
}
