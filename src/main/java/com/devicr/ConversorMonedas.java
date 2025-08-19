package com.devicr;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class ConversorMonedas {

    private static final String API_URL = "https://api.exchangerate-api.com/v4/latest/";
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=== CONVERSOR DE MONEDAS ===");
        System.out.println("Bienvenido al conversor de monedas");
        System.out.println("================================");

        while (true) {
            try {
                mostrarMenu();
                int opcion = scanner.nextInt();
                scanner.nextLine();

                switch (opcion) {
                    case 1:
                        convertirMoneda();
                        break;
                    case 2:
                        mostrarMonedasPopulares();
                        break;
                    case 3:
                        System.out.println("¡Gracias por usar el conversor de monedas!");
                        return;
                    default:
                        System.out.println("Opción incorrecta. Intente nuevamente.");
                }

                System.out.println("\nPresione Enter para continuar...");
                scanner.nextLine();

            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
                scanner.nextLine();
            }
        }
    }

    private static void mostrarMenu() {
        System.out.println("\n=== MENÚ PRINCIPAL ===");
        System.out.println("1. Convertir moneda");
        System.out.println("2. Ver monedas populares");
        System.out.println("3. Salir");
        System.out.print("Seleccione una opción: ");
    }

    private static void convertirMoneda() {
        try {
            System.out.print("Ingrese la moneda de origen (ej: USD, EUR, COP): ");
            String monedaOrigen = scanner.nextLine().toUpperCase();

            System.out.print("Ingrese la moneda de destino (ej: USD, EUR, COP): ");
            String monedaDestino = scanner.nextLine().toUpperCase();

            System.out.print("Ingrese la cantidad a convertir: ");
            double cantidad = scanner.nextDouble();

            double tasaCambio = obtenerTasaCambio(monedaOrigen, monedaDestino);

            if (tasaCambio > 0) {
                double resultado = cantidad * tasaCambio;

                System.out.println("\n=== RESULTADO DE LA CONVERSIÓN ===");
                System.out.printf("%.2f %s = %.2f %s%n",
                        cantidad, monedaOrigen, resultado, monedaDestino);
                System.out.printf("Tasa de cambio: 1 %s = %.4f %s%n",
                        monedaOrigen, tasaCambio, monedaDestino);
            } else {
                System.out.println("No se pudo obtener la tasa de cambio. Verifique las monedas ingresadas.");
            }

        } catch (Exception e) {
            System.out.println("Error al convertir moneda: " + e.getMessage());
        }
    }

    private static double obtenerTasaCambio(String monedaOrigen, String monedaDestino) {
        try {
            String urlString = API_URL + monedaOrigen;
            URL url = new URL(urlString);

            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);

            int responseCode = connection.getResponseCode();

            if (responseCode == 200) {
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(connection.getInputStream())
                );

                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                JsonObject jsonObject = JsonParser.parseString(response.toString()).getAsJsonObject();
                JsonObject rates = jsonObject.getAsJsonObject("rates");

                if (rates.has(monedaDestino)) {
                    return rates.get(monedaDestino).getAsDouble();
                } else {
                    System.out.println("Moneda de destino no encontrada: " + monedaDestino);
                    return -1;
                }

            } else {
                System.out.println("Error al conectar con la API. Código de respuesta: " + responseCode);
                return -1;
            }

        } catch (IOException e) {
            System.out.println("Error de conexión: " + e.getMessage());
            return -1;
        } catch (Exception e) {
            System.out.println("Error al procesar la respuesta: " + e.getMessage());
            return -1;
        }
    }

    private static void mostrarMonedasPopulares() {
        System.out.println("\n=== MONEDAS POPULARES ===");
        System.out.println("USD - Dólar Estadounidense");
        System.out.println("EUR - Euro");
        System.out.println("GBP - Libra Esterlina");
        System.out.println("JPY - Yen Japonés");
        System.out.println("CAD - Dólar Canadiense");
        System.out.println("AUD - Dólar Australiano");
        System.out.println("COP - Peso Colombiano");
        System.out.println("MXN - Peso Mexicano");
        System.out.println("BRL - Real Brasileño");
        System.out.println("ARS - Peso Argentino");
        System.out.println("CLP - Peso Chileno");
        System.out.println("PEN - Sol Peruano");

        System.out.println("\nPuede usar cualquier código de moneda ISO 4217 válido.");
    }
}