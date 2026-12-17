package com.aa2.cv_management.model.entity;

import com.aa2.cv_management.model.enums.Nature;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "activities", uniqueConstraints = @UniqueConstraint(
        name = Activity.UNIQUE_CONSTRAINT,
        columnNames = {"person_id", "activity_year", "nature", "title"}))
@Getter
@Setter
@NoArgsConstructor
@ToString(exclude = "person")
public class Activity {

    public static final String UNIQUE_CONSTRAINT = "uk_activity_person_year_nature_title";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "activity_year", nullable = false)
    private Integer year;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Nature nature;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(length = 2000)
    private String description;

    @Column(length = 255)
    private String website;

    @ManyToOne(optional = false)
    @JoinColumn(name = "person_id", nullable = false)
    private Person person;

}
