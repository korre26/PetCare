package gr.hua.petcare;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity @Table(name = "visit")
public class Visit {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "pet_id") public Pet pet;
    @Column(name = "day_date", nullable = false) public LocalDate day;
    public String notes;
    public String treatment;
}
