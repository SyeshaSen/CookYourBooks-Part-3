package app.cookyourbooks.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Implementation of the {@link PersonalCollection} interface.
 *
 * <p>You must complete this implementation.
 */
public final class PersonalCollectionImpl implements PersonalCollection {
  private final @NonNull String id;

  private final @NonNull String title;

  private final @NonNull List<Recipe> recipes;

  private final @NonNull Optional<String> description;

  private final @NonNull Optional<String> notes;

  /**
   * Private constructor to enforce the use of the builder. You must implement this constructor to
   * initialize all fields. id the unique identifier for the personal collection title the title of
   * the personal collection (required) recipes the list of recipes in the personal collection
   * description an optional description of the personal collection notes optional notes about the
   * personal collection
   *
   * @param id the unique identifier for the personal collection
   * @param title the title of the personal collection (required)
   * @param recipes the list of recipes in the personal collection
   * @param description an optional description of the personal collection
   * @param notes optional notes about the personal collection
   * @throws IllegalArgumentException if title is null or blank
   */
  @JsonCreator
  private PersonalCollectionImpl(
      @JsonProperty("id") @NonNull String id,
      @JsonProperty("title") @NonNull String title,
      @JsonProperty("recipes") @NonNull List<Recipe> recipes,
      @JsonProperty("description") @Nullable String description,
      @JsonProperty("notes") @Nullable String notes) {
    this.id = id;
    this.title = title;
    this.recipes = List.copyOf(recipes);
    this.description = normalizeOptionalString(description);
    this.notes = normalizeOptionalString(notes);
  }

  private static Optional<String> normalizeOptionalString(@Nullable String value) {
    if (value == null || value.isBlank()) {
      return Optional.empty();
    }
    return Optional.of(value);
  }

  /** Returns a new builder for creating PersonalCollectionImpl instances. */
  public static Builder builder() {
    return new Builder();
  }

  @Override
  public @NonNull String getId() {
    return id;
  }

  @Override
  public @NonNull String getTitle() {
    return title;
  }

  @Override
  public @NonNull SourceType getSourceType() {
    return SourceType.PERSONAL;
  }

  @Override
  public @NonNull List<Recipe> getRecipes() {
    return recipes;
  }

  @Override
  public Optional<Recipe> findRecipeById(@NonNull String recipeId) {
    return recipes.stream().filter(recipe -> recipe.getId().equals(recipeId)).findFirst();
  }

  @Override
  public boolean containsRecipe(String recipeId) {
    return recipes.stream().anyMatch(recipe -> recipe.getId().equals(recipeId));
  }

  @Override
  public @NonNull PersonalCollection addRecipe(@NonNull Recipe recipe) {
    if (containsRecipe(recipe.getId())) {
      throw new IllegalArgumentException(
          "Recipe with ID " + recipe.getId() + " already exists in this collection");
    }
    List<Recipe> newRecipes = new ArrayList<>(recipes);
    newRecipes.add(recipe);
    return new PersonalCollectionImpl(
        id, title, newRecipes, description.orElse(null), notes.orElse(null));
  }

  @Override
  public @NonNull PersonalCollection removeRecipe(@NonNull String recipeId) {
    if (!containsRecipe(recipeId)) {
      throw new IllegalArgumentException(
          "Recipe with ID " + recipeId + " does not exist in this collection");
    }
    List<Recipe> newRecipes =
        recipes.stream().filter(recipe -> !recipe.getId().equals(recipeId)).toList();
    return new PersonalCollectionImpl(
        id, title, newRecipes, description.orElse(null), notes.orElse(null));
  }

  @Override
  public Optional<String> getDescription() {
    return description;
  }

  @Override
  public Optional<String> getNotes() {
    return notes;
  }

  @SuppressWarnings("null")
  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    if (!(obj instanceof PersonalCollectionImpl other)) {
      return false;
    }
    return id.equals(other.id)
        && title.equals(other.title)
        && recipes.equals(other.recipes)
        && description.equals(other.description)
        && notes.equals(other.notes);
  }

  @Override
  public int hashCode() {
    int result = id.hashCode();
    result = 31 * result + title.hashCode();
    result = 31 * result + recipes.hashCode();
    result = 31 * result + description.hashCode();
    result = 31 * result + notes.hashCode();
    return result;
  }

  /** Builder for creating {@link PersonalCollectionImpl} instances. */
  public static final class Builder {
    private @Nullable String id;
    private @Nullable String title;
    private @Nullable List<Recipe> recipes;

    private @Nullable String description;

    private @Nullable String notes;

    /** Sets the unique identifier. */
    public @NonNull Builder id(@NonNull String id) {
      this.id = id;
      return this;
    }

    /** Sets the title (required). */
    public @NonNull Builder title(@NonNull String title) {
      if (title.isBlank()) {
        throw new IllegalArgumentException("Title must not be blank");
      }
      this.title = title;
      return this;
    }

    /** Sets the list of recipes. */
    public @NonNull Builder recipes(@NonNull List<Recipe> recipes) {
      this.recipes = recipes;
      return this;
    }

    /** Sets the description. */
    public @NonNull Builder description(@Nullable String description) {
      this.description = description;
      return this;
    }

    /** Sets the notes. */
    public @NonNull Builder notes(@Nullable String notes) {
      this.notes = notes;
      return this;
    }

    /** Builds the PersonalCollectionImpl instance. */
    public @NonNull PersonalCollectionImpl build() {
      if (title == null) {
        throw new IllegalStateException("Title is required");
      }
      String finalId = (id != null) ? id : UUID.randomUUID().toString();
      List<Recipe> finalRecipes = (recipes != null) ? recipes : List.of();
      return new PersonalCollectionImpl(finalId, title, finalRecipes, description, notes);
    }
  }
}
