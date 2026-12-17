package com.aa2.cv_management.model.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.ColumnDefault;

@Entity
@Table(name = "persons",
        indexes = {
                @Index(name = "idx_person_last_name", columnList = "lastName"),
                @Index(name = "idx_person_first_name", columnList = "firstName")
        },
        uniqueConstraints = @UniqueConstraint(name = Person.EMAIL_UNIQUE_CONSTRAINT, columnNames = "email"))
@Getter
@Setter
@NoArgsConstructor
@ToString(exclude = {"password", "activities"})
public class Person {

    public static final String EMAIL_UNIQUE_CONSTRAINT = "uk_person_email";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String lastName;

    @Column(nullable = false, length = 100)
    private String firstName;

    @Column(nullable = false, length = 150)
    private String email;

    @Column(length = 255)
    private String website;

    @Column(nullable = false)
    private LocalDate birthDate;

    @Column(nullable = false)
    private String password;

    @ColumnDefault("false")
    @Column(nullable = false)
    private boolean mustChangePassword;

    @OneToMany(mappedBy = "person", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Activity> activities = new ArrayList<>();
}
