package com.mavasbel.template.controllers.web;

import jakarta.validation.constraints.NotBlank;

public record GreetingRequest(@NotBlank String name, String locale) {}
