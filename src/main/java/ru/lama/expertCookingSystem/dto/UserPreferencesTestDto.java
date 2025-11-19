package ru.lama.expertCookingSystem.dto;

import java.util.List;

public record UserPreferencesTestDto(
    String dietType, // VEGETARIAN, VEGAN, etc.
    List<String> allergies,
    List<String> excludedIngredients
) {}