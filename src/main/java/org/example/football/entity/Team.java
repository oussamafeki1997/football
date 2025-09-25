package org.example.football.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Entité représentant une équipe de football. */
@Entity
@Table(name = "teams", indexes = {
        @Index(name = "uk_team_acronym", columnList = "acronym", unique = true),
        @Index(name = "uk_team_name", columnList = "name", unique = true)
})
public class Team {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 10)
    private String acronym;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal budget;

    @OneToMany(mappedBy = "team", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Player> players = new ArrayList<>();

    protected Team() {}
    public Team(String name, String acronym, BigDecimal budget) {
        this.name = name; this.acronym = acronym; this.budget = budget;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getAcronym() { return acronym; }
    public BigDecimal getBudget() { return budget; }
    public List<Player> getPlayers() { return players; }
    public void setName(String name) { this.name = name; }
    public void setAcronym(String acronym) { this.acronym = acronym; }
    public void setBudget(BigDecimal budget) { this.budget = budget; }
    public void addPlayer(Player p){ players.add(p); p.setTeam(this);}
    public void removePlayer(Player p){ players.remove(p); p.setTeam(null);}

    @Override public boolean equals(Object o){ return this==o || (o instanceof Team t && Objects.equals(id,t.id)); }
    @Override public int hashCode(){ return Objects.hashCode(id); }
}

