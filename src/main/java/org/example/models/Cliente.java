package org.example.models;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Entity
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String tipo;
    private String contacto;
    private LocalDate historial;


    @OneToMany(mappedBy = "cliente")
    private List<Cita> citas;



}


























