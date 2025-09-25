package org.example.football.entity;

import jakarta.persistence.*;
import java.util.Objects;

/** Entité représentant un joueur. */
@Entity
@Table(name = "players")
public class Player {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 120)
    private String name;
    @Column(nullable = false, length = 50)
    private String position;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "team_id")
    private Team team;
    protected Player() {}
    public Player(String name, String position){this.name=name;this.position=position;}
    public Long getId(){return id;} public String getName(){return name;} public String getPosition(){return position;} public Team getTeam(){return team;}
    public void setName(String name){this.name=name;} public void setPosition(String position){this.position=position;} public void setTeam(Team team){this.team=team;}
    @Override public boolean equals(Object o){return this==o || (o instanceof Player p && Objects.equals(id,p.id));}
    @Override public int hashCode(){return Objects.hashCode(id);} }

