package br.com.alura.screenmatch.main;

import br.com.alura.screenmatch.exception.YearConversionException;
import br.com.alura.screenmatch.model.Title;
import br.com.alura.screenmatch.model.TitleOmdb;
import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.FileWriter;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class MainSearch {
    public static void main(String[] args) throws IOException, InterruptedException {
        Scanner scanner = new Scanner(System.in);

        Gson gson = new GsonBuilder()
                .setFieldNamingPolicy(FieldNamingPolicy.UPPER_CAMEL_CASE)
                .setPrettyPrinting()
                .create();

        List<Title> titles = new ArrayList<>();

        while (true) {
            System.out.println("Enter a movie to search:");
            String inputUser = scanner.nextLine();

            if (inputUser.equalsIgnoreCase("exit")) {
                break;
            }

            String searchMovie = URLEncoder.encode(inputUser);

            String omdbKey = "8e293ff7";  // 8e293ff7

            String searchAddress = "https://www.omdbapi.com/?t=" + searchMovie + "&apikey=" + omdbKey;

            try {
                HttpClient client = HttpClient.newHttpClient();
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(searchAddress))
                        .build();
                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

                String json = response.body();

                TitleOmdb userTitleOmdb = gson.fromJson(json, TitleOmdb.class);

                Title userTitle = new Title(userTitleOmdb);

                titles.add(userTitle);
            } catch (NumberFormatException e) {
                System.out.println("It happened a error: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("It happened some error in the search, check the address (url)");
            } catch (YearConversionException e) {
                System.out.println(e.getMessage());
            }

        }

        FileWriter writer = new FileWriter("titles.json");
        writer.write(gson.toJson(titles));
        writer.close();

        System.out.println("The program was completed correctly");

        scanner.close();
    }
}
