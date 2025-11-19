package ru.lama.expertCookingSystem.dto.request;

import java.util.List;

// User Preferences
public record UpdatePreferencesRequest(
    Long dietTypeId,
    List<String> allergies,
    List<String> excludedIngredients
) {

}
