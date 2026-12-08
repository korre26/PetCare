package gr.hua.petcare;

import jakarta.persistence.*;

@Entity @Table(name = "pet")
public class Pet {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @Column(nullable = false) public String name;
    @Column(nullable = false) public String type;
    public int age;
}
