package app.cookyourbooks.adapters;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import app.cookyourbooks.model.Recipe;
import app.cookyourbooks.model.RecipeCollection;
import app.cookyourbooks.repository.RepositoryException;

/**
 * Exports recipes and recipe collections to Markdown format.
 *
 * <p>This exporter produces human-readable Markdown documents suitable for printing, sharing, or
 * importing into other applications.
 *
 * <p><strong>Recipe Format:</strong> The {@link #exportRecipe(Recipe)} method produces output in a
 * specific format documented in the assignment writeup.
 *
 * <p><strong>Collection Format:</strong> The {@link #exportCollection(RecipeCollection)} format is
 * a design decision. At minimum, include the collection title, relevant metadata, and all recipes.
 *
 * @see Recipe
 * @see RecipeCollection
 */
public class MarkdownExporter {
  private static final String FOOTER =
      "---\n\n_Exported from CookYourBooks, learn more at https://www.cookyourbooks.app_";

  /** Constructs a new MarkdownExporter. */
  public MarkdownExporter() {
    // Stateless exporter - no initialization needed
  }

  /**
   * Exports a recipe to Markdown format.
   *
   * <p>The output format is specified in the assignment writeup. Uses {@code Ingredient.toString()}
   * for ingredient formatting and {@code Instruction.toString()} for instructions.
   *
   * @param recipe the recipe to export
   * @return the recipe as a Markdown string
   */
  public String exportRecipe(Recipe recipe) {
    // TODO: Implement according to the format specification in the writeup
    // - Title as H1
    // - Optional servings line
    // - Ingredients section with Ingredient.toString()
    // - Instructions section with Instruction.toString()
    // - Footer
    StringBuilder markdown = new StringBuilder();
    markdown.append("# ").append(recipe.getTitle()).append("\n\n");
    if (recipe.getServings() != null) {
      markdown.append("_Serves: ").append(recipe.getServings()).append("_\n\n");
    }
    markdown.append("## Ingredients\n\n");
    for (var ingredient : recipe.getIngredients()) {
      markdown.append("- ").append(ingredient.toString()).append("\n");
    }
    markdown.append("\n## Instructions\n\n");
    for (var instruction : recipe.getInstructions()) {
      markdown.append(instruction.toString()).append("\n");
    }
    markdown.append("\n").append(FOOTER);
    return markdown.toString();
  }

  /**
   * Exports a recipe collection to Markdown format.
   *
   * <p>The exact format is a design decision. At minimum:
   *
   * <ul>
   *   <li>Collection title as H1
   *   <li>Relevant metadata (author for cookbooks, URL for web sources, etc.)
   *   <li>Each recipe using the recipe format
   *   <li>Recipes separated by {@code ---}
   * </ul>
   *
   * @param collection the collection to export
   * @return the collection as a Markdown string
   */
  public String exportCollection(RecipeCollection collection) {
    // TODO: Implement - format is your design decision
    // Include collection metadata and all recipes
    StringBuilder markdown = new StringBuilder();
    markdown.append("## ").append(collection.getTitle()).append("\n\n");
    //if (collection.getSourceType() != null) {
      //markdown.append("Source URL: ").append(collection.getSourceType()).append("\n\n");
    //}
    String metadataLine = getMetadataLine(collection);
    if (!metadataLine.isEmpty()) {
      markdown.append(metadataLine).append("\n\n");
    }
    //for (var recipe : collection.getRecipes()) {
      //markdown.append("---\n\n");
      //markdown.append(exportRecipe(recipe));
      //markdown.append("\n\n");
    //}
    if (!collection.getRecipes().isEmpty()) {
      markdown.append("---\n\n");
  
      for (int i = 0; i < collection.getRecipes().size(); i++) {
        Recipe recipe = collection.getRecipes().get(i);
    
        markdown.append("# ").append(recipe.getTitle()).append("\n\n");
    
        if (recipe.getServings() != null) {
          markdown.append("_Serves: ").append(recipe.getServings()).append("_\n\n");
        }
    
        markdown.append("## Ingredients\n\n");
        for (var ingredient : recipe.getIngredients()) {
          markdown.append("- ").append(ingredient.toString()).append("\n");
        }
    
        markdown.append("\n## Instructions\n\n");
        for (var instruction : recipe.getInstructions()) {
          markdown.append(instruction.toString()).append("\n");
        }
    
        markdown.append("\n");
    
        if (i < collection.getRecipes().size() - 1) {
          markdown.append("---\n\n");
        } else {
          markdown.append(FOOTER);
        }
      }
    }
    return markdown.toString();
  }

  /**
  * Gets the metadata line for a collection based on its type.
  *
  * @param collection the collection
  * @return the metadata line, or empty string if no metadata
  */
  private String getMetadataLine(RecipeCollection collection) {
    if (collection instanceof app.cookyourbooks.model.Cookbook cookbook) {
      return cookbook.getAuthor()
        .map(author -> "_By: " + author + "_")
        .orElse("");
    } else if (collection instanceof app.cookyourbooks.model.PersonalCollection personalCollection) {
      return personalCollection.getDescription()
        .map(description -> "_" + description + "_")
        .orElse("");
    } else if (collection instanceof app.cookyourbooks.model.WebCollection webCollection) {
      return "_Source: " + webCollection.getSourceUrl() + "_";
    }
    return "";
  }

  /**
   * Exports a recipe to a Markdown file.
   *
   * @param recipe the recipe to export
   * @param file the path to write the Markdown file
   * @throws app.cookyourbooks.repository.RepositoryException if the file cannot be written
   */
  public void exportToFile(Recipe recipe, Path file) {
    // TODO: Implement - write exportRecipe() output to file
    // Throw RepositoryException on I/O errors
    try {
      String markdown = exportRecipe(recipe);
      Files.writeString(file, markdown);
    } catch (IOException e) {
      throw new RepositoryException("Failed to export recipe to file: " + file, e);
    }
  }

  /**
   * Exports a recipe collection to a Markdown file.
   *
   * @param collection the collection to export
   * @param file the path to write the Markdown file
   * @throws app.cookyourbooks.repository.RepositoryException if the file cannot be written
   */
  public void exportToFile(RecipeCollection collection, Path file) {
    // TODO: Implement - write exportCollection() output to file
    // Throw RepositoryException on I/O errors
    try {
      String markdown = exportCollection(collection);
      Files.writeString(file, markdown);
    } catch (IOException e) {
      throw new RepositoryException("Failed to export collection to file: " + file, e);
    }
  }
}
