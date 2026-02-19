package app.cookyourbooks.adapters;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import app.cookyourbooks.model.Cookbook;
import app.cookyourbooks.model.CookbookImpl;
import app.cookyourbooks.model.ExactQuantity;
import app.cookyourbooks.model.FractionalQuantity;
import app.cookyourbooks.model.MeasuredIngredient;
import app.cookyourbooks.model.PersonalCollection;
import app.cookyourbooks.model.PersonalCollectionImpl;
import app.cookyourbooks.model.Recipe;
import app.cookyourbooks.model.RecipeCollection;
import app.cookyourbooks.model.Unit;
import app.cookyourbooks.model.VagueIngredient;
import app.cookyourbooks.model.WebCollection;
import app.cookyourbooks.model.WebCollectionImpl;
import app.cookyourbooks.repository.RecipeCollectionRepository;

/**
 * Tests for the {@link JsonRecipeCollectionRepository} implementation.
 *
 * <p><strong>Type Preservation:</strong> Saving a {@link Cookbook} and loading it back must return
 * a {@code Cookbook}, not just a {@code RecipeCollection}.
 *
 * <p><strong>Order Independence:</strong> Methods like {@link RecipeCollectionRepository#findAll()}
 * have unspecified ordering. Do not write tests that depend on a specific order.
 */
@DisplayName("JsonRecipeCollectionRepository")
class JsonRecipeCollectionRepositoryTest {

  @TempDir Path tempDir;

  private RecipeCollectionRepository repository;

  @BeforeEach
  void setUp() {
    if (tempDir == null) {
      throw new IllegalStateException("tempDir is null, should have been injected by JUnit");
    }
    repository = new JsonRecipeCollectionRepository(tempDir);
  }

  @Nested
  @DisplayName("Cookbook round-trip")
  class CookbookRoundTrip {

    @Test
    @DisplayName("preserves cookbook type and metadata after round-trip")
    void preservesCookbookTypeAndMetadata() {
      Cookbook cookbook =
          CookbookImpl.builder()
              .id("cookbook-1")
              .title("The Joy of Cooking")
              .author("Irma Rombauer")
              .isbn("978-1501169717")
              .publicationYear(1931)
              .build();

      repository.save(cookbook);
      Optional<RecipeCollection> loaded = repository.findById("cookbook-1");

      assertTrue(loaded.isPresent());
      assertTrue(loaded.get() instanceof Cookbook, "Should preserve Cookbook type");
      Cookbook loadedCookbook = (Cookbook) loaded.get();
      assertEquals("Irma Rombauer", loadedCookbook.getAuthor().orElse(null));
      assertEquals("978-1501169717", loadedCookbook.getIsbn().orElse(null));
      assertEquals(1931, loadedCookbook.getPublicationYear().orElse(-1));
    }
  }

  @Nested
  @DisplayName("nested Recipe Quantity preservation")
  class NestedRecipeQuantityPreservation {
    @Test
    @DisplayName("preserves ExactQuantity in recipe servings")
    void preservesExactQuantityInServings() {
      Recipe recipe = new Recipe("r1", "Pancakes", 
          new ExactQuantity(4, Unit.WHOLE), 
          List.of(), List.of(), List.of());
      Cookbook cookbook = CookbookImpl.builder()
          .title("Test")
          .recipes(List.of(recipe))
          .build();

      repository.save(cookbook);
      Optional<RecipeCollection> loaded = repository.findById(cookbook.getId());

      assertTrue(loaded.isPresent());
      Recipe loadedRecipe = loaded.get().getRecipes().get(0);
      assertTrue(loadedRecipe.getServings() instanceof ExactQuantity);
    }
  }

  @Nested
  @DisplayName("findAll preserves types")
  class FindAllPreservesTypes {

    @Test
    @DisplayName("returns all collections with correct concrete types")
    void returnsAllCollectionsWithCorrectTypes() {
      Cookbook cookbook = CookbookImpl.builder().id("c1").title("Cookbook").build();
      PersonalCollection personal =
          PersonalCollectionImpl.builder().id("p1").title("Personal").build();
      WebCollection web =
          WebCollectionImpl.builder()
              .id("w1")
              .title("Web")
              .sourceUrl(URI.create("https://example.com"))
              .build();

      repository.save(cookbook);
      repository.save(personal);
      repository.save(web);

      List<RecipeCollection> all = repository.findAll();

      assertEquals(3, all.size());
      assertEquals(1, all.stream().filter(c -> c instanceof Cookbook).count());
      assertEquals(1, all.stream().filter(c -> c instanceof PersonalCollection).count());
      assertEquals(1, all.stream().filter(c -> c instanceof WebCollection).count());
    }
  }

  @Nested
  @DisplayName("nested Ingredient type preservation")
  class NestedIngredientTypePreservation {
    @Test
    @DisplayName("preserves MeasuredIngredient type")
    void preservesMeasuredIngredientType() {
      Recipe recipe = new Recipe("r1", "Cake", null,
          List.of(new MeasuredIngredient("flour", new ExactQuantity(2, Unit.CUP), null, null)),
          List.of(), List.of());
      Cookbook cookbook = CookbookImpl.builder()
          .title("Test")
          .recipes(List.of(recipe))
          .build();

      repository.save(cookbook);
      Optional<RecipeCollection> loaded = repository.findById(cookbook.getId());

      assertTrue(loaded.isPresent());
      Recipe loadedRecipe = loaded.get().getRecipes().get(0);
      assertTrue(loadedRecipe.getIngredients().get(0) instanceof MeasuredIngredient);
    }

    @Test
    @DisplayName("preserves VagueIngredient type")
    void preservesVagueIngredientType() {
      Recipe recipe = new Recipe("r1", "Salad", null,
          List.of(new VagueIngredient("lettuce", "1 head", null, null)),
          List.of(), List.of());
      Cookbook cookbook = CookbookImpl.builder()
          .title("Test")
          .recipes(List.of(recipe))
          .build();

      repository.save(cookbook);
      Optional<RecipeCollection> loaded = repository.findById(cookbook.getId());

      assertTrue(loaded.isPresent());
      Recipe loadedRecipe = loaded.get().getRecipes().get(0);
      assertTrue(loadedRecipe.getIngredients().get(0) instanceof VagueIngredient);
    }
  }
}
