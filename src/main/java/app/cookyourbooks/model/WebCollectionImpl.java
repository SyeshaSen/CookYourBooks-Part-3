package app.cookyourbooks.model;

import java.net.URI;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Implementation of the {@link WebCollection} interface.
 *
 * <p>You must complete this implementation.
 */
public final class WebCollectionImpl implements WebCollection {
  private final @NonNull String id;
  private final @NonNull String title;
  private final @NonNull List<Recipe> recipes;
  private final @NonNull URI sourceUrl;
  private final @NonNull Optional<LocalDate> dateAccessed;
  private final @NonNull Optional<String> siteName;

  @JsonCreator
  private WebCollectionImpl(
      @JsonProperty("id") @NonNull String id,
      @JsonProperty("title") @NonNull String title,
      @JsonProperty("recipes") @NonNull List<Recipe> recipes,
      @JsonProperty("sourceUrl") @NonNull URI sourceUrl,
      @JsonProperty("dateAccessed") @Nullable LocalDate dateAccessed,
      @JsonProperty("siteName") @Nullable String siteName) {
    this.id = id;
    this.title = title;
    this.recipes = List.copyOf(recipes);
    this.sourceUrl = sourceUrl;
    this.dateAccessed = Optional.ofNullable(dateAccessed);
    this.siteName = normalizeOptionalString(siteName);
  }

  private static Optional<String> normalizeOptionalString(@Nullable String value) {
    if (value == null || value.isBlank()) {
      return Optional.empty();
    }
    return Optional.of(value);
  }

  /** Returns a new builder for creating WebCollectionImpl instances. */
  public static Builder builder() {
    return new Builder();
  }

  @Override
  public String getId() {
    return id;
  }

  @Override
  public String getTitle() {
    return title;
  }

  @Override
  public SourceType getSourceType() {
    return SourceType.WEBSITE;
  }

  @Override
  public List<Recipe> getRecipes() {
    return recipes;
  }

  @SuppressWarnings("null")
  @Override
  public Optional<Recipe> findRecipeById(String recipeId) {
    return recipes.stream().filter(recipe -> recipe.getId().equals(recipeId)).findFirst();
  }

  @Override
  public boolean containsRecipe(String recipeId) {
    return recipes.stream().anyMatch(recipe -> recipe.getId().equals(recipeId));
  }

  @Override
  public WebCollection addRecipe(Recipe recipe) {
    if (containsRecipe(recipe.getId())) {
      throw new IllegalArgumentException(
          "Recipe with ID " + recipe.getId() + " already exists in this collection");
    }
    List<Recipe> newRecipes = new ArrayList<>(recipes);
    newRecipes.add(recipe);
    return new WebCollectionImpl(
        id, title, newRecipes, sourceUrl, dateAccessed.orElse(null), siteName.orElse(null));
  }

  @SuppressWarnings("null")
  @Override
  public WebCollection removeRecipe(String recipeId) {
    if (!containsRecipe(recipeId)) {
      throw new IllegalArgumentException(
          "Recipe with ID " + recipeId + " does not exist in this collection");
    }
    List<Recipe> newRecipes =
        recipes.stream().filter(recipe -> !recipe.getId().equals(recipeId)).toList();
    return new WebCollectionImpl(
        id, title, newRecipes, sourceUrl, dateAccessed.orElse(null), siteName.orElse(null));
  }

  @Override
  public URI getSourceUrl() {
    return sourceUrl;
  }

  @Override
  public Optional<LocalDate> getDateAccessed() {
    return dateAccessed;
  }

  @Override
  public Optional<String> getSiteName() {
    return siteName;
  }

  @SuppressWarnings("null")
  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    if (!(obj instanceof WebCollectionImpl other)) {
      return false;
    }
    return id.equals(other.id)
        && title.equals(other.title)
        && recipes.equals(other.recipes)
        && sourceUrl.equals(other.sourceUrl)
        && dateAccessed.equals(other.dateAccessed)
        && siteName.equals(other.siteName);
  }

  @Override
  public int hashCode() {
    int result = id.hashCode();
    result = 31 * result + title.hashCode();
    result = 31 * result + recipes.hashCode();
    result = 31 * result + sourceUrl.hashCode();
    result = 31 * result + dateAccessed.hashCode();
    result = 31 * result + siteName.hashCode();
    return result;
  }

  /** Builder for creating {@link WebCollectionImpl} instances. */
  public static final class Builder {
    private @Nullable String id;

    private @Nullable String title;

    private @Nullable List<Recipe> recipes;

    private @Nullable URI sourceUrl;

    private @Nullable LocalDate dateAccessed;

    private @Nullable String siteName;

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

    /** Sets the source URL (required). */
    public @NonNull Builder sourceUrl(@NonNull URI sourceUrl) {
      this.sourceUrl = sourceUrl;
      return this;
    }

    /** Sets the date accessed. */
    public @NonNull Builder dateAccessed(@Nullable LocalDate dateAccessed) {
      this.dateAccessed = dateAccessed;
      return this;
    }

    /** Sets the site name. */
    public @NonNull Builder siteName(@Nullable String siteName) {
      this.siteName = siteName;
      return this;
    }

    /** Builds the WebCollectionImpl instance. */
    public @NonNull WebCollectionImpl build() {
      if (title == null) {
        throw new IllegalStateException("Title is required");
      }
      if (sourceUrl == null) {
        throw new IllegalStateException("Source URL is required");
      }
      String finalId = (id != null) ? id : UUID.randomUUID().toString();
      List<Recipe> finalRecipes = (recipes != null) ? recipes : List.of();
      return new WebCollectionImpl(finalId, title, finalRecipes, sourceUrl, dateAccessed, siteName);
    }
  }
}
