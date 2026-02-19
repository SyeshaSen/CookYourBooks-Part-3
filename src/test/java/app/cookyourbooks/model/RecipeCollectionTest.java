package app.cookyourbooks.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import java.net.URI;
import java.util.Optional;

/**
 * Tests for recipe collection implementations.
 *
 * <p>Write tests against the interfaces ({@link Cookbook}, {@link PersonalCollection}, {@link
 * WebCollection}), not your implementation classes directly.
 */
@DisplayName("RecipeCollection")
class RecipeCollectionTest {

  @Nested
  @DisplayName("Cookbook")
  class CookbookTests {
    @Test
    @DisplayName("getSourceType returns PUBLISHED_BOOK")
    void getSourceTypeReturnsPublishedBook() {
      Cookbook cookbook = CookbookImpl.builder().title("Test Cookbook").build();
      assertEquals(SourceType.PUBLISHED_BOOK, cookbook.getSourceType());
    }

    @Test
    @DisplayName("getRecipes returns immutable list")
    void getRecipesReturnsImmutableList() {
      Recipe recipe = new Recipe("r1", "Pancakes", null, List.of(), List.of(), List.of());
      Cookbook cookbook = CookbookImpl.builder()
        .title("Test Cookbook")
        .recipes(List.of(recipe))
        .build();
  
      List<Recipe> recipes = cookbook.getRecipes();
  
      assertThrows(UnsupportedOperationException.class, () -> recipes.add(
        new Recipe("r2", "Waffles", null, List.of(), List.of(), List.of())));
    }

    @Nested
    @DisplayName("addRecipe")
    class AddRecipe {

      @Test
      @DisplayName("returns new cookbook with recipe added")
      void returnsNewCookbookWithRecipeAdded() {
        Cookbook original = CookbookImpl.builder().title("Test Cookbook").build();
        Recipe recipe = new Recipe("r1", "Pancakes", null, List.of(), List.of(), List.of());

        Cookbook updated = original.addRecipe(recipe);

        assertTrue(original.getRecipes().isEmpty(), "Original should be unchanged");
        assertEquals(1, updated.getRecipes().size());
        assertEquals("Pancakes", updated.getRecipes().get(0).getTitle());
      }

      @Test
      @DisplayName("throws when adding recipe with duplicate ID")
      void throwsWhenAddingDuplicateId() {
        Recipe recipe = new Recipe("r1", "Pancakes", null, List.of(), List.of(), List.of());
        Cookbook cookbook =
            CookbookImpl.builder().title("Test Cookbook").recipes(List.of(recipe)).build();

        Recipe duplicate =
            new Recipe("r1", "Different Recipe", null, List.of(), List.of(), List.of());

        assertThrows(IllegalArgumentException.class, () -> cookbook.addRecipe(duplicate));
      }
    }

    @Nested
    @DisplayName("removeRecipe")
    class RemoveRecipe {
      @Test
      @DisplayName("returns new cookbook with recipe removed")
      void returnsNewCookbookWithRecipeRemoved() {
        Recipe recipe = new Recipe("r1", "Pancakes", null, List.of(), List.of(), List.of());
        Cookbook original = CookbookImpl.builder()
          .title("Test Cookbook")
          .recipes(List.of(recipe))
          .build();

        Cookbook updated = original.removeRecipe("r1");

        assertEquals(1, original.getRecipes().size(), "Original should be unchanged");
        assertTrue(updated.getRecipes().isEmpty());
      }

      @Test
      @DisplayName("throws when removing non-existent recipe ID")
      void throwsWhenRemovingNonExistentId() {
        Cookbook cookbook = CookbookImpl.builder().title("Test Cookbook").build();

        assertThrows(IllegalArgumentException.class, () -> cookbook.removeRecipe("non-existent"));
      }
    }
    @Nested
    @DisplayName("findRecipeById")
    class FindRecipeById {
      @Test
      @DisplayName("returns correct recipe - first position")
      void returnsCorrectRecipeAtFirstPosition() {
        Recipe recipe1 = new Recipe("r1", "Pancakes", null, List.of(), List.of(), List.of());
        Recipe recipe2 = new Recipe("r2", "Waffles", null, List.of(), List.of(), List.of());
        Recipe recipe3 = new Recipe("r3", "Toast", null, List.of(), List.of(), List.of());
    
        Cookbook cookbook = CookbookImpl.builder()
          .title("Test Cookbook")
          .recipes(List.of(recipe1, recipe2, recipe3))
          .build();

        Optional<Recipe> found = cookbook.findRecipeById("r1");

        assertTrue(found.isPresent());
        assertEquals(recipe1, found.get());
        assertEquals("Pancakes", found.get().getTitle());
        assertEquals("r1", found.get().getId());
      }

      @Test
      @DisplayName("returns correct recipe - middle position")
        void returnsCorrectRecipeAtMiddlePosition() {
          Recipe recipe1 = new Recipe("r1", "Pancakes", null, List.of(), List.of(), List.of());
          Recipe recipe2 = new Recipe("r2", "Waffles", null, List.of(), List.of(), List.of());
          Recipe recipe3 = new Recipe("r3", "Toast", null, List.of(), List.of(), List.of());
    
          Cookbook cookbook = CookbookImpl.builder()
            .title("Test Cookbook")
            .recipes(List.of(recipe1, recipe2, recipe3))
            .build();

          Optional<Recipe> found = cookbook.findRecipeById("r2");

          assertTrue(found.isPresent());
          assertEquals(recipe2, found.get());
          assertEquals("Waffles", found.get().getTitle());
          assertEquals("r2", found.get().getId());
        }

        @Test
        @DisplayName("returns correct recipe - last position")
        void returnsCorrectRecipeAtLastPosition() {
          Recipe recipe1 = new Recipe("r1", "Pancakes", null, List.of(), List.of(), List.of());
          Recipe recipe2 = new Recipe("r2", "Waffles", null, List.of(), List.of(), List.of());
          Recipe recipe3 = new Recipe("r3", "Toast", null, List.of(), List.of(), List.of());
    
        Cookbook cookbook = CookbookImpl.builder()
            .title("Test Cookbook")
            .recipes(List.of(recipe1, recipe2, recipe3))
            .build();

        Optional<Recipe> found = cookbook.findRecipeById("r3");

        assertTrue(found.isPresent());
        assertEquals(recipe3, found.get());
        assertEquals("Toast", found.get().getTitle());
        assertEquals("r3", found.get().getId());
      }

      @Test
      @DisplayName("returns empty when ID does not exist")
      void returnsEmptyWhenIdDoesNotExist() {
        Cookbook cookbook = CookbookImpl.builder().title("Test Cookbook").build();

        Optional<Recipe> found = cookbook.findRecipeById("non-existent");

        assertFalse(found.isPresent());
      }
    }
    @Nested
    @DisplayName("containsRecipe")
    class ContainsRecipe {
      @Test
      @DisplayName("returns true when recipe ID exists")
      void returnsTrueWhenIdExists() {
        Recipe recipe = new Recipe("r1", "Pancakes", null, List.of(), List.of(), List.of());
        Cookbook cookbook = CookbookImpl.builder()
            .title("Test Cookbook")
            .recipes(List.of(recipe))
            .build();

        assertTrue(cookbook.containsRecipe("r1"));
      }

      @Test
      @DisplayName("returns false when recipe ID does not exist")
      void returnsFalseWhenIdDoesNotExist() {
        Cookbook cookbook = CookbookImpl.builder().title("Test Cookbook").build();

        assertFalse(cookbook.containsRecipe("non-existent"));
      }
    }
  }
  @Nested
  @DisplayName("PersonalCollection")
  class PersonalCollectionTests {

    @Test
    @DisplayName("getSourceType returns PERSONAL")
    void getSourceTypeReturnsPersonal() {
      PersonalCollection collection = PersonalCollectionImpl.builder()
          .title("My Recipes")
          .build();
    
      assertEquals(SourceType.PERSONAL, collection.getSourceType());
    }

    @Test
    @DisplayName("getRecipes returns immutable list")
    void getRecipesReturnsImmutableList() {
      Recipe recipe = new Recipe("r1", "Pancakes", null, List.of(), List.of(), List.of());
      PersonalCollection collection = PersonalCollectionImpl.builder()
          .title("My Recipes")
          .recipes(List.of(recipe))
          .build();
    
      List<Recipe> recipes = collection.getRecipes();
    
      assertThrows(UnsupportedOperationException.class, () -> recipes.add(
          new Recipe("r2", "Waffles", null, List.of(), List.of(), List.of())));
    }

    @Nested
    @DisplayName("findRecipeById")
    class FindRecipeById {
      @Test
      @DisplayName("returns correct recipe - first position")
      void returnsCorrectRecipeAtFirstPosition() {
        Recipe recipe1 = new Recipe("r1", "Pancakes", null, List.of(), List.of(), List.of());
        Recipe recipe2 = new Recipe("r2", "Waffles", null, List.of(), List.of(), List.of());
        Recipe recipe3 = new Recipe("r3", "Toast", null, List.of(), List.of(), List.of());
      
        PersonalCollection collection = PersonalCollectionImpl.builder()
            .title("My Recipes")
            .recipes(List.of(recipe1, recipe2, recipe3))
            .build();

        Optional<Recipe> found = collection.findRecipeById("r1");

        assertTrue(found.isPresent());
        assertEquals(recipe1, found.get());
        assertEquals("Pancakes", found.get().getTitle());
        assertEquals("r1", found.get().getId());
      }
      @Test
      @DisplayName("returns correct recipe - middle position")
      void returnsCorrectRecipeAtMiddlePosition() {
        Recipe recipe1 = new Recipe("r1", "Pancakes", null, List.of(), List.of(), List.of());
        Recipe recipe2 = new Recipe("r2", "Waffles", null, List.of(), List.of(), List.of());
        Recipe recipe3 = new Recipe("r3", "Toast", null, List.of(), List.of(), List.of());
      
        PersonalCollection collection = PersonalCollectionImpl.builder()
            .title("My Recipes")
            .recipes(List.of(recipe1, recipe2, recipe3))
            .build();

        Optional<Recipe> found = collection.findRecipeById("r2");

        assertTrue(found.isPresent());
        assertEquals(recipe2, found.get());
        assertEquals("Waffles", found.get().getTitle());
        assertEquals("r2", found.get().getId());
      }

      @Test
      @DisplayName("returns correct recipe - last position")
      void returnsCorrectRecipeAtLastPosition() {
        Recipe recipe1 = new Recipe("r1", "Pancakes", null, List.of(), List.of(), List.of());
        Recipe recipe2 = new Recipe("r2", "Waffles", null, List.of(), List.of(), List.of());
        Recipe recipe3 = new Recipe("r3", "Toast", null, List.of(), List.of(), List.of());
      
        PersonalCollection collection = PersonalCollectionImpl.builder()
            .title("My Recipes")
            .recipes(List.of(recipe1, recipe2, recipe3))
            .build();

        Optional<Recipe> found = collection.findRecipeById("r3");

        assertTrue(found.isPresent());
        assertEquals(recipe3, found.get());
        assertEquals("Toast", found.get().getTitle());
        assertEquals("r3", found.get().getId());
      }

      @Test
      @DisplayName("returns empty when ID does not exist")
      void returnsEmptyWhenIdDoesNotExist() {
        PersonalCollection collection = PersonalCollectionImpl.builder()
            .title("My Recipes")
            .build();

        Optional<Recipe> found = collection.findRecipeById("non-existent");

        assertFalse(found.isPresent());
      }
    }

    @Nested
    @DisplayName("containsRecipe")
    class ContainsRecipe {
      @Test
      @DisplayName("returns true when recipe ID exists")
      void returnsTrueWhenIdExists() {
        Recipe recipe = new Recipe("r1", "Pancakes", null, List.of(), List.of(), List.of());
        PersonalCollection collection = PersonalCollectionImpl.builder()
            .title("My Recipes")
            .recipes(List.of(recipe))
            .build();

        assertTrue(collection.containsRecipe("r1"));
      }

      @Test
      @DisplayName("returns false when recipe ID does not exist")
      void returnsFalseWhenIdDoesNotExist() {
        PersonalCollection collection = PersonalCollectionImpl.builder()
            .title("My Recipes")
            .build();

        assertFalse(collection.containsRecipe("non-existent"));
      }
    }

    @Nested
    @DisplayName("removeRecipe")
    class RemoveRecipe {
      @Test
      @DisplayName("throws when removing non-existent recipe ID")
      void throwsWhenRemovingNonExistentId() {
        PersonalCollection collection = PersonalCollectionImpl.builder()
            .title("My Recipes")
          .build();

        assertThrows(IllegalArgumentException.class, () -> collection.removeRecipe("non-existent"));
      }
    }
    @Test
    @DisplayName("blank description returns empty Optional")
    void blankDescriptionReturnsEmpty() {
      PersonalCollection withEmptyString = PersonalCollectionImpl.builder()
          .title("My Recipes")
          .description("")
          .build();
  
      PersonalCollection withWhitespace = PersonalCollectionImpl.builder()
          .title("My Recipes")
          .description("   ")
          .build();

      assertFalse(withEmptyString.getDescription().isPresent());
      assertFalse(withWhitespace.getDescription().isPresent());
    }

    @Test
    @DisplayName("blank notes returns empty Optional")
    void blankNotesReturnsEmpty() {
      PersonalCollection withEmptyString = PersonalCollectionImpl.builder()
          .title("My Recipes")
          .notes("")
          .build();
  
      PersonalCollection withWhitespace = PersonalCollectionImpl.builder()
          .title("My Recipes")
          .notes("   ")
          .build();

      assertFalse(withEmptyString.getNotes().isPresent());
      assertFalse(withWhitespace.getNotes().isPresent());
    }
  }
  @Nested
  @DisplayName("WebCollection")
  class WebCollectionTests {

    @Test
    @DisplayName("getSourceType returns WEBSITE")
    void getSourceTypeReturnsWebsite() {
      WebCollection collection = WebCollectionImpl.builder()
          .title("Web Recipes")
          .sourceUrl(URI.create("https://example.com"))
          .build();
    
      assertEquals(SourceType.WEBSITE, collection.getSourceType());
    }

    @Test
    @DisplayName("builder throws when sourceUrl not set")
    void builderThrowsWhenSourceUrlNotSet() {
      assertThrows(IllegalStateException.class, () -> {
        WebCollectionImpl.builder().title("Web Recipes").build();
      });
    }

    @Test
    @DisplayName("getRecipes returns immutable list")
    void getRecipesReturnsImmutableList() {
      Recipe recipe = new Recipe("r1", "Pancakes", null, List.of(), List.of(), List.of());
      WebCollection collection = WebCollectionImpl.builder()
          .title("Web Recipes")
          .sourceUrl(URI.create("https://example.com"))
          .recipes(List.of(recipe))
          .build();
    
      List<Recipe> recipes = collection.getRecipes();
    
      assertThrows(UnsupportedOperationException.class, () -> recipes.add(
          new Recipe("r2", "Waffles", null, List.of(), List.of(), List.of())));
    }

    @Nested
    @DisplayName("findRecipeById")
    class FindRecipeById {
      @Test
      @DisplayName("returns correct recipe - first position")
      void returnsCorrectRecipeAtFirstPosition() {
        Recipe recipe1 = new Recipe("r1", "Pancakes", null, List.of(), List.of(), List.of());
        Recipe recipe2 = new Recipe("r2", "Waffles", null, List.of(), List.of(), List.of());
        Recipe recipe3 = new Recipe("r3", "Toast", null, List.of(), List.of(), List.of());
      
        WebCollection collection = WebCollectionImpl.builder()
            .title("Web Recipes")
            .sourceUrl(URI.create("https://example.com"))
            .recipes(List.of(recipe1, recipe2, recipe3))
            .build();

        Optional<Recipe> found = collection.findRecipeById("r1");

        assertTrue(found.isPresent());
        assertEquals(recipe1, found.get());
        assertEquals("Pancakes", found.get().getTitle());
        assertEquals("r1", found.get().getId());
      }

      @Test
      @DisplayName("returns correct recipe - middle position")
      void returnsCorrectRecipeAtMiddlePosition() {
        Recipe recipe1 = new Recipe("r1", "Pancakes", null, List.of(), List.of(), List.of());
        Recipe recipe2 = new Recipe("r2", "Waffles", null, List.of(), List.of(), List.of());
        Recipe recipe3 = new Recipe("r3", "Toast", null, List.of(), List.of(), List.of());
      
        WebCollection collection = WebCollectionImpl.builder()
            .title("Web Recipes")
            .sourceUrl(URI.create("https://example.com"))
            .recipes(List.of(recipe1, recipe2, recipe3))
            .build();

        Optional<Recipe> found = collection.findRecipeById("r2");

        assertTrue(found.isPresent());
        assertEquals(recipe2, found.get());
        assertEquals("Waffles", found.get().getTitle());
        assertEquals("r2", found.get().getId());
      }

      @Test
      @DisplayName("returns correct recipe - last position")
      void returnsCorrectRecipeAtLastPosition() {
        Recipe recipe1 = new Recipe("r1", "Pancakes", null, List.of(), List.of(), List.of());
        Recipe recipe2 = new Recipe("r2", "Waffles", null, List.of(), List.of(), List.of());
        Recipe recipe3 = new Recipe("r3", "Toast", null, List.of(), List.of(), List.of());
      
        WebCollection collection = WebCollectionImpl.builder()
            .title("Web Recipes")
            .sourceUrl(URI.create("https://example.com"))
            .recipes(List.of(recipe1, recipe2, recipe3))
            .build();

        Optional<Recipe> found = collection.findRecipeById("r3");

        assertTrue(found.isPresent());
        assertEquals(recipe3, found.get());
        assertEquals("Toast", found.get().getTitle());
        assertEquals("r3", found.get().getId());
      }

      @Test
      @DisplayName("returns empty when ID does not exist")
      void returnsEmptyWhenIdDoesNotExist() {
        WebCollection collection = WebCollectionImpl.builder()
            .title("Web Recipes")
            .sourceUrl(URI.create("https://example.com"))
            .build();

        Optional<Recipe> found = collection.findRecipeById("non-existent");

        assertFalse(found.isPresent());
      }
    }

    @Nested
    @DisplayName("containsRecipe")
    class ContainsRecipe {
      @Test
      @DisplayName("returns true when recipe ID exists")
      void returnsTrueWhenIdExists() {
        Recipe recipe = new Recipe("r1", "Pancakes", null, List.of(), List.of(), List.of());
        WebCollection collection = WebCollectionImpl.builder()
            .title("Web Recipes")
            .sourceUrl(URI.create("https://example.com"))
            .recipes(List.of(recipe))
            .build();

        assertTrue(collection.containsRecipe("r1"));
      }

      @Test
      @DisplayName("returns false when recipe ID does not exist")
      void returnsFalseWhenIdDoesNotExist() {
        WebCollection collection = WebCollectionImpl.builder()
            .title("Web Recipes")
            .sourceUrl(URI.create("https://example.com"))
            .build();

        assertFalse(collection.containsRecipe("non-existent"));
      }
    }

    @Nested
    @DisplayName("removeRecipe")
    class RemoveRecipe {
      @Test
      @DisplayName("throws when removing non-existent recipe ID")
      void throwsWhenRemovingNonExistentId() {
        WebCollection collection = WebCollectionImpl.builder()
            .title("Web Recipes")
            .sourceUrl(URI.create("https://example.com"))
            .build();

        assertThrows(IllegalArgumentException.class, () -> collection.removeRecipe("non-existent"));
      }
    }
    @Test
    @DisplayName("blank siteName returns empty Optional")
    void blankSiteNameReturnsEmpty() {
      WebCollection withEmptyString = WebCollectionImpl.builder()
        .title("Web Recipes")
        .sourceUrl(URI.create("https://example.com"))
        .siteName("")
        .build();
  
    WebCollection withWhitespace = WebCollectionImpl.builder()
        .title("Web Recipes")
        .sourceUrl(URI.create("https://example.com"))
        .siteName("   ")
        .build();

    assertFalse(withEmptyString.getSiteName().isPresent());
    assertFalse(withWhitespace.getSiteName().isPresent());
    }
  }
}

