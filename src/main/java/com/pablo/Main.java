package com.pablo;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;
import java.util.Scanner;
import com.google.gson.Gson;

public class Main {

    public static class ExchangeResponse {
        public Map<String, Double> rates;

        public ExchangeResponse() {
            this.rates = Map.of(); // inicializa vazio para evitar aviso
        }
    }

    public static ExchangeResponse getRates() {
        try {
            URI uri = URI.create("https://api.exchangerate-api.com/v4/latest/USD");
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder(uri).GET().build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            return new Gson().fromJson(response.body(), ExchangeResponse.class);

        } catch (Exception e) {
            System.out.println("Erro ao buscar taxas: " + e.getMessage());
            return null;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        ExchangeResponse exchange = getRates();
        if (exchange == null || exchange.rates.isEmpty()) {
            System.out.println("Não foi possível obter as taxas de câmbio.");
            scanner.close();
            return;
        }

        while (true) {
            System.out.println("\n=== Conversor de Moedas ===");
            System.out.println("1. USD -> BRL");
            System.out.println("2. BRL -> USD");
            System.out.println("3. USD -> EUR");
            System.out.println("4. EUR -> USD");
            System.out.println("5. USD -> GBP");
            System.out.println("6. USD -> JPY");
            System.out.println("0. Sair");
            System.out.print("Escolha uma opção: ");
            int opcao = scanner.nextInt();

            if (opcao == 0) break;

            System.out.print("Digite o valor: ");
            double valor = scanner.nextDouble();

            switch (opcao) {
                case 1 -> System.out.printf("%.2f USD = %.2f BRL\n", valor, valor * exchange.rates.get("BRL"));
                case 2 -> System.out.printf("%.2f BRL = %.2f USD\n", valor, valor / exchange.rates.get("BRL"));
                case 3 -> System.out.printf("%.2f USD = %.2f EUR\n", valor, valor * exchange.rates.get("EUR"));
                case 4 -> System.out.printf("%.2f EUR = %.2f USD\n", valor, valor / exchange.rates.get("EUR"));
                case 5 -> System.out.printf("%.2f USD = %.2f GBP\n", valor, valor * exchange.rates.get("GBP"));
                case 6 -> System.out.printf("%.2f USD = %.2f JPY\n", valor, valor * exchange.rates.get("JPY"));
                default -> System.out.println("Opção inválida!");
            }
        }

        System.out.println("Programa encerrado!");
        scanner.close();
    }
}
