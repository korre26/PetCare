package gr.hua.petcare;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity @Table(name = "appointment")
public class Appointment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "pet_id") public Pet pet;
    @Column(name = "day_date", nullable = false) public LocalDate day;
    @Column(name = "start_time", nullable = false) public LocalTime startTime;
    public String reason;
    @Column(nullable = false) public String status = "PENDING";   // PENDING / CONFIRMED / CANCELLED
}
