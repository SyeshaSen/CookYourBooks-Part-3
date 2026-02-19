package app.cookyourbooks.adapters;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import app.cookyourbooks.model.CookbookImpl;
import app.cookyourbooks.model.ExactQuantity;
import app.cookyourbooks.model.Instruction;
import app.cookyourbooks.model.MeasuredIngredient;
import app.cookyourbooks.model.Recipe;
import app.cookyourbooks.model.Unit;

/**
 * Tests for the MarkdownExporter class.
 *
 * <p>For {@code exportRecipe}, test exact string matches against the expected Markdown format. For
 * {@code exportCollection}, focus on verifying that required content is present rather than exact
 * format.
 */
@DisplayName("MarkdownExporter")
class MarkdownExporterTest {

  private MarkdownExporter exporter;

  @BeforeEach
  void setUp() {
    exporter = new MarkdownExporter();
  }

  @Nested
  @DisplayName("exportRecipe")
  class ExportRecipe {

    @Test
    @DisplayName("exports recipe with servings in correct format")
    void exportsRecipeWithServings() {
      Recipe recipe =
          new Recipe(
              "id",
              "Pancakes",
              new ExactQuantity(4, Unit.WHOLE),
              List.of(new MeasuredIngredient("flour", new ExactQuantity(2, Unit.CUP), null, null)),
              List.of(new Instruction(1, "Mix ingredients", List.of())),
              List.of());

      String markdown = exporter.exportRecipe(recipe);

      assertTrue(markdown.startsWith("# Pancakes\n"));
      assertTrue(markdown.contains("_Serves: 4 whole_"));
      assertTrue(markdown.contains("## Ingredients"));
      assertTrue(markdown.contains("- 2 cups flour"));
      assertTrue(markdown.contains("## Instructions"));
      assertTrue(markdown.contains("1. Mix ingredients"));
      assertTrue(markdown.contains("_Exported from CookYourBooks"));
    }

    @Test
    @DisplayName("omits servings line when recipe has no servings")
    void omitsServingsWhenNull() {
      Recipe recipe = new Recipe("id", "Simple Recipe", null, List.of(), List.of(), List.of());

      String markdown = exporter.exportRecipe(recipe);

      assertTrue(markdown.startsWith("# Simple Recipe\n\n## Ingredients"));
    }
  }

  @Nested
  @DisplayName("exportCollection")
  class ExportCollection {

    @Test
    @DisplayName("exported markdown contains collection title and all recipe titles")
    void containsCollectionAndRecipeTitles() {
      var cookbook =
          CookbookImpl.builder()
              .title("Test Cookbook")
              .author("Test Author")
              .recipes(
                  List.of(
                      new Recipe("r1", "Chocolate Cake", null, List.of(), List.of(), List.of()),
                      new Recipe("r2", "Vanilla Cookies", null, List.of(), List.of(), List.of())))
              .build();

      String markdown = exporter.exportCollection(cookbook);

      assertTrue(markdown.contains("Test Cookbook"));
      assertTrue(markdown.contains("Chocolate Cake"));
      assertTrue(markdown.contains("Vanilla Cookies"));
    }
  }
}
