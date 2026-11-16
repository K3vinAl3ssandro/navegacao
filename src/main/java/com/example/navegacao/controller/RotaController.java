package com.example.navegacao.controller;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Locale;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.navegacao.RotaHistorico;
import com.example.navegacao.repository.RotaHistoricoRepository;

@RestController
public class RotaController {

    private final HttpClient client = HttpClient.newHttpClient();
    private final RotaHistoricoRepository repo;

    public RotaController(RotaHistoricoRepository repo) {
        this.repo = repo;
    }

    @GetMapping(value = "/rota", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> rota(
            @RequestParam double origemLat,
            @RequestParam double origemLon,
            @RequestParam double destinoLat,
            @RequestParam double destinoLon,
            @RequestParam(defaultValue = "car") String modo) {

        String perfil = modo.equalsIgnoreCase("foot") ? "routed-foot" : "routed-car";

        try {
            repo.save(new RotaHistorico(origemLat, origemLon, destinoLat, destinoLon));
        } catch (Exception e) {
            System.out.println("Não salvou no histórico: " + e.getMessage());
        }

        try {
            String url = String.format(Locale.US,
                "https://routing.openstreetmap.de/%s/route/v1/driving/%f,%f;%f,%f?overview=full&geometries=geojson",
                perfil, origemLon, origemLat, destinoLon, destinoLat);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("User-Agent", "NavegacaoApp/1.0")
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            return ResponseEntity.status(response.statusCode())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(response.body());

        } catch (Exception e) {
            return ResponseEntity.status(502)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body("{\"erro\":\"" + e.getMessage().replace("\"", "'") + "\"}");
        }
    }

    @GetMapping("/historico")
    public List<RotaHistorico> historico() {
        return repo.findAll();
    }
}