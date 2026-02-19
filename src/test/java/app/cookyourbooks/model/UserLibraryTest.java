package app.cookyourbooks.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Tests for the {@link UserLibrary} implementation.
 *
 * <p>Write tests against the {@link UserLibrary} interface, not your implementation class.
 *
 * <p><strong>Order Independence:</strong> Methods like {@link UserLibrary#getCollections()} and
 * {@link UserLibrary#findRecipesByTitle(String)} have unspecified ordering. Do not write tests that
 * depend on a specific order.
 */
@DisplayName("UserLibrary")
class UserLibraryTest {

  @Nested
  @DisplayName("addCollection")
  class AddCollection {

    @Test
    @DisplayName("returns new library with collection added")
    void returnsNewLibraryWithCollectionAdded() {
      UserLibrary library = new UserLibraryImpl(List.of());
      Cookbook cookbook = CookbookImpl.builder().id("c1").title("My Cookbook").build();

      UserLibrary updated = library.addCollection(cookbook);

      assertTrue(library.getCollections().isEmpty(), "Original should be unchanged");
      assertEquals(1, updated.getCollections().size());
    }

    @Test
    @DisplayName("throws when adding collection with duplicate ID")
    void throwsWhenAddingDuplicateId() {
      Cookbook c1 = CookbookImpl.builder().id("same-id").title("First").build();
      Cookbook c2 = CookbookImpl.builder().id("same-id").title("Second").build();
      UserLibrary library = new UserLibraryImpl(List.of(c1));

      assertThrows(IllegalArgumentException.class, () -> library.addCollection(c2));
    }
  }

  @Nested
  @DisplayName("removeCollection")
  class RemoveCollection {
    @Test
    @DisplayName("throws when removing non-existent collection ID")
    void throwsWhenRemovingNonExistentId() {
      UserLibrary library = new UserLibraryImpl(List.of());

      assertThrows(IllegalArgumentException.class, () -> library.removeCollection("non-existent"));
    }
  }

  @Nested
  @DisplayName("findRecipesByTitle")
  class FindRecipesByTitle {

    @Test
    @DisplayName("finds recipes across multiple collections with case-insensitive match")
    void findsRecipesAcrossCollections() {
      Recipe r1 = new Recipe("r1", "Chocolate Cake", null, List.of(), List.of(), List.of());
      Recipe r2 = new Recipe("r2", "chocolate cake", null, List.of(), List.of(), List.of());
      Cookbook c1 = CookbookImpl.builder().title("C1").recipes(List.of(r1)).build();
      PersonalCollection c2 =
          PersonalCollectionImpl.builder().title("C2").recipes(List.of(r2)).build();
      UserLibrary library = new UserLibraryImpl(List.of(c1, c2));

      List<Recipe> results = library.findRecipesByTitle("CHOCOLATE CAKE");

      assertEquals(2, results.size());
    }
  }

  @Nested
  @DisplayName("findCollectionByTitle")
  class FindCollectionByTitle {
    @Test
    @DisplayName("finds collection with case-insensitive match")
    void findsCollectionCaseInsensitive() {
      Cookbook cookbook = CookbookImpl.builder().title("My Cookbook").build();
      UserLibrary library = new UserLibraryImpl(List.of(cookbook));

      var found = library.findCollectionByTitle("my cookbook");

      assertTrue(found.isPresent());
      assertEquals("My Cookbook", found.get().getTitle());
    }

    @Test
    @DisplayName("finds collection with different case variations")
    void findsWithDifferentCases() {
      Cookbook cookbook = CookbookImpl.builder().title("Test Book").build();
      UserLibrary library = new UserLibraryImpl(List.of(cookbook));

      assertTrue(library.findCollectionByTitle("TEST BOOK").isPresent());
      assertTrue(library.findCollectionByTitle("test book").isPresent());
      assertTrue(library.findCollectionByTitle("TeSt BoOk").isPresent());
    }
  }

  @Nested
  @DisplayName("findRecipeById")
  class FindRecipeById {
    @Test
    @DisplayName("finds recipe in first collection")
    void findsRecipeInFirstCollection() {
      Recipe r1 = new Recipe("r1", "Pancakes", null, List.of(), List.of(), List.of());
      Recipe r2 = new Recipe("r2", "Waffles", null, List.of(), List.of(), List.of());
    
      Cookbook c1 = CookbookImpl.builder().title("C1").recipes(List.of(r1)).build();
      Cookbook c2 = CookbookImpl.builder().title("C2").recipes(List.of(r2)).build();
    
      UserLibrary library = new UserLibraryImpl(List.of(c1, c2));

      var found = library.findRecipeById("r1");

      assertTrue(found.isPresent());
      assertEquals(r1, found.get());
      assertEquals("Pancakes", found.get().getTitle());
    }

    @Test
    @DisplayName("finds recipe in last collection")
    void findsRecipeInLastCollection() {
      Recipe r1 = new Recipe("r1", "Pancakes", null, List.of(), List.of(), List.of());
      Recipe r2 = new Recipe("r2", "Waffles", null, List.of(), List.of(), List.of());
    
      Cookbook c1 = CookbookImpl.builder().title("C1").recipes(List.of(r1)).build();
      Cookbook c2 = CookbookImpl.builder().title("C2").recipes(List.of(r2)).build();
    
      UserLibrary library = new UserLibraryImpl(List.of(c1, c2));

      var found = library.findRecipeById("r2");

      assertTrue(found.isPresent());
      assertEquals(r2, found.get());
      assertEquals("Waffles", found.get().getTitle());
    }

    @Test
    @DisplayName("finds recipe in middle collection when multiple collections exist")
    void findsRecipeInMiddleCollection() {
      Recipe r1 = new Recipe("r1", "Pancakes", null, List.of(), List.of(), List.of());
      Recipe r2 = new Recipe("r2", "Waffles", null, List.of(), List.of(), List.of());
      Recipe r3 = new Recipe("r3", "Toast", null, List.of(), List.of(), List.of());
    
      Cookbook c1 = CookbookImpl.builder().title("C1").recipes(List.of(r1)).build();
      Cookbook c2 = CookbookImpl.builder().title("C2").recipes(List.of(r2)).build();
      Cookbook c3 = CookbookImpl.builder().title("C3").recipes(List.of(r3)).build();
    
      UserLibrary library = new UserLibraryImpl(List.of(c1, c2, c3));

      var found = library.findRecipeById("r2");

      assertTrue(found.isPresent());
      assertEquals(r2, found.get());
      assertEquals("Waffles", found.get().getTitle());
    }

    @Test
    @DisplayName("returns empty when recipe not in any collection")
    void returnsEmptyWhenNotFound() {
      Cookbook c1 = CookbookImpl.builder().title("C1").build();
      UserLibrary library = new UserLibraryImpl(List.of(c1));

      var found = library.findRecipeById("non-existent");

      assertTrue(found.isEmpty());
    }
  }
}
