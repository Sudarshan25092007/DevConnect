package com.devconnect.DevConnect.model;

import jakarta.persistence.*;

@Entity
@Table(name="skills")
public class Skill {
    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private long id;

    
}
