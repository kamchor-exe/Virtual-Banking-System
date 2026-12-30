package com.vbs.demo.models;

import jakarta.annotation.Nullable;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Transactions {
    @Id // Marks it as a primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY)  // creates primary key(unique and notNull)
    int id;

    @Column(nullable = false) // Column tells it is a attribute in a table which cannot be NULL (nullable)
    double amount;
    @Column(nullable = false)
    double currBalance;
    @Column(nullable = false)
    String description;
    @Column(nullable = false)
    int userId;
    @CreationTimestamp // Automaically fills the value in table (date & time)
    @Column(nullable = false)
    LocalDateTime date;
}
