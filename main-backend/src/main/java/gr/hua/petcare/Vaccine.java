package gr.hua.petcare;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity @Table(name = "vaccine")
public class Vaccine {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "pet_id") public Pet pet;
    @Column(nullable = false) public String name;
    @Column(name = "day_date", nullable = false) public LocalDate day;
}
