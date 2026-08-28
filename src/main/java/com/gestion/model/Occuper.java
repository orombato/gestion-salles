package com.gestion.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "occuper")
public class Occuper implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_occuper")
    private Long id;

    // LAZY : Prof n'est charge que si getProf() est appele explicitement.
    // Les DAO de listing utiliseront JOIN FETCH pour eviter LazyInitializationException en JSP.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_prof", nullable = false)
    private Prof prof;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_salle", nullable = false)
    private Salle salle;

    @Column(name = "date_occupation", nullable = false)
    private LocalDate dateOccupation;

    @Column(name = "heure_debut", nullable = false)
    private LocalTime heureDebut;

    @Column(name = "heure_fin", nullable = false)
    private LocalTime heureFin;

    @Column(name = "matiere", length = 100)
    private String matiere;

    public Occuper() {
    }

    public Occuper(Prof prof, Salle salle, LocalDate dateOccupation,
                    LocalTime heureDebut, LocalTime heureFin, String matiere) {
        this.prof = prof;
        this.salle = salle;
        this.dateOccupation = dateOccupation;
        this.heureDebut = heureDebut;
        this.heureFin = heureFin;
        this.matiere = matiere;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Prof getProf() {
        return prof;
    }

    public void setProf(Prof prof) {
        this.prof = prof;
    }

    public Salle getSalle() {
        return salle;
    }

    public void setSalle(Salle salle) {
        this.salle = salle;
    }

    public LocalDate getDateOccupation() {
        return dateOccupation;
    }

    public void setDateOccupation(LocalDate dateOccupation) {
        this.dateOccupation = dateOccupation;
    }

    public LocalTime getHeureDebut() {
        return heureDebut;
    }

    public void setHeureDebut(LocalTime heureDebut) {
        this.heureDebut = heureDebut;
    }

    public LocalTime getHeureFin() {
        return heureFin;
    }

    public void setHeureFin(LocalTime heureFin) {
        this.heureFin = heureFin;
    }

    public String getMatiere() {
        return matiere;
    }

    public void setMatiere(String matiere) {
        this.matiere = matiere;
    }

    @Override
    public String toString() {
        // On n'accede pas a prof.getNom()/salle.getNom() ici : reste sur
        // meme si l'entite est detachee (proxy LAZY non initialise).
        return "Occuper{id=" + id + ", date=" + dateOccupation + ", heureDebut=" + heureDebut + "}";
    }
}
