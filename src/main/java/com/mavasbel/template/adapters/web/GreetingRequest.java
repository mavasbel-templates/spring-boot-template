package com.mavasbel.template.adapters.web;

import jakarta.validation.constraints.NotBlank;

public record GreetingRequest(@NotBlank String name, String locale) {}
