package com.mavasbel.template.persistence.jpa;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "greetings")
public final class GreetingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String locale;

    private String name;

    private String greeting;

    public GreetingEntity() {}

    public GreetingEntity(String locale, String name, String greeting) {
        this.locale = locale;
        this.name = name;
        this.greeting = greeting;
    }

    public Long getId() {
        return id;
    }

    public String getLocale() {
        return locale;
    }

    public String getName() {
        return name;
    }

    public String getGreeting() {
        return greeting;
    }
}
