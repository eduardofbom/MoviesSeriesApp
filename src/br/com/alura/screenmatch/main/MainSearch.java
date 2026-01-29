package br.com.alura.screenmatch.main;

import br.com.alura.screenmatch.exception.YearConversionException;
import br.com.alura.screenmatch.model.Title;
import br.com.alura.screenmatch.model.TitleOmdb;
import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Scanner;

public class MainSearch {
    public static void main(String[] args) throws IOException, InterruptedException {
        Scanner scanner = new Scanner(System.in);

        System.out.println("Enter a movie to search:");
        String inputUser = scanner.nextLine();
//        String searchMovie = inputUser.replace(" ", "%20");
        String searchMovie = URLEncoder.encode(inputUser);
        System.out.println(searchMovie);


//        System.out.println("Enter your OMDb's key: ");
        String omdbKey = "8e293ff7";  // 8e293ff7

        String searchAddress = "https://www.omdbapi.com/?t=" + searchMovie + "&apikey=" + omdbKey;

        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(searchAddress))
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            String json = response.body();
            System.out.println(json);

            Gson gson = new GsonBuilder()
                    .setFieldNamingPolicy(FieldNamingPolicy.UPPER_CAMEL_CASE)
                    .create();

            TitleOmdb userTitleOmdb = gson.fromJson(json, TitleOmdb.class);
            System.out.println(userTitleOmdb);

            Title userTitle = new Title(userTitleOmdb);
            System.out.println(userTitle);
        } catch (NumberFormatException e) {
            System.out.println("It happened a error: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("It happened some error in the search, check the address (url)");
        } catch (YearConversionException e) {
            System.out.println(e.getMessage());
        }

        System.out.println("The program was completed correctly");

        scanner.close();
    }
}
