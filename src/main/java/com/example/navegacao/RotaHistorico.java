package com.example.navegacao;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
public class RotaHistorico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private double origemLat;
    private double origemLon;
    private double destinoLat;
    private double destinoLon;
    private Instant criadoEm = Instant.now();

    protected RotaHistorico() {}

    public RotaHistorico(double origemLat, double origemLon, double destinoLat, double destinoLon) {
        this.origemLat = origemLat;
        this.origemLon = origemLon;
        this.destinoLat = destinoLat;
        this.destinoLon = destinoLon;
    }

    public Long getId() { return id; }
    public double getOrigemLat() { return origemLat; }
    public double getOrigemLon() { return origemLon; }
    public double getDestinoLat() { return destinoLat; }
    public double getDestinoLon() { return destinoLon; }
    public Instant getCriadoEm() { return criadoEm; }
}