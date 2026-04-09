package desafio.alura.CarroAPI.principal;

import desafio.alura.CarroAPI.model.Dados;
import desafio.alura.CarroAPI.model.Modelos;
import desafio.alura.CarroAPI.model.Veiculo;
import desafio.alura.CarroAPI.service.ConsumoAPI;
import desafio.alura.CarroAPI.service.ConverteDados;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public class Principal {
    public void exibeMenu() {
        Scanner leitura = new Scanner(System.in);
        ConsumoAPI consumoAPI = new ConsumoAPI();
        ConverteDados conversor = new ConverteDados();
        final String URL_BASE = "https://parallelum.com.br/fipe/api/v1/";

        var menu = """
                *** OPÇÕES ***
                Carro
                Moto
                Caminhão
                
                Digite uma das opções para consultar: 
                """;
        System.out.println(menu);
        String opcao = leitura.nextLine();
        String endereco = "";

        if (opcao.toUpperCase().contains("CARR")) {
            endereco = URL_BASE + "carros/marcas";
        } else if (opcao.toUpperCase().contains("MOT")) {
            endereco = URL_BASE + "motos/marcas";
        } else if (opcao.toUpperCase().contains("CAMINH")) {
            endereco = URL_BASE + "caminhoes/marcas";
        } else {
            System.out.println("Essa opção não exite");
        }

        var json = consumoAPI.obterDadosAPI(endereco);
        System.out.println(json);

        var marcas = conversor.obterLista(json, Dados.class);
        marcas.stream()
                .sorted(Comparator.comparing(Dados::nome))
                .forEach(System.out::println);
        System.out.println("Informe o código da marca: ");
        String codigo = leitura.nextLine();

        endereco =endereco + "/" + codigo + "/modelos";
        json = consumoAPI.obterDadosAPI(endereco);
        var modeloLista = conversor.obterDados(json, Modelos.class);
        System.out.println("\nModelos da marca: ");
        modeloLista.modelos().stream()
                .sorted(Comparator.comparing(Dados::nome))
                .forEach(System.out::println);
        System.out.println("\nDigite o nome do modelo desejado: ");
        var nomeVeiculo = leitura.nextLine();

        List<Dados> modelosFiltrados = modeloLista.modelos().stream()
                .filter(m -> m.nome().toLowerCase().contains(nomeVeiculo.toLowerCase()))
                .collect(Collectors.toList());

        System.out.println("\nModelos filtrados: ");
        modelosFiltrados.forEach(System.out::println);

        System.out.println("Digite o código do modelo: ");
        String codigoModelo = leitura.nextLine();
        endereco = endereco + "/" + codigoModelo + "/anos";
        json = consumoAPI.obterDadosAPI(endereco);
        List<Dados> anos = conversor.obterLista(json, Dados.class);
        List<Veiculo> veiculos = new ArrayList<>();

        for (int i = 0; i < anos.size(); i++) {
            var enderecoAnos = endereco + "/" + anos.get(i).codigo();
            json = consumoAPI.obterDadosAPI(enderecoAnos);
            Veiculo veiculo = conversor.obterDados(json, Veiculo.class);
            veiculos.add(veiculo);
        }
        System.out.println("\nTodos os veículos filtrados com avaliações por ano: ");
        veiculos.forEach(System.out::println);

    }
}
