package com.pos_system.core.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tables")
@Getter @Setter
public class TableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private Integer status;
}
