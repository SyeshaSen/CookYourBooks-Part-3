package app.cookyourbooks.adapters;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import app.cookyourbooks.model.Recipe;
import app.cookyourbooks.repository.RecipeRepository;
import app.cookyourbooks.repository.RepositoryException;

/**
 * JSON file-based implementation of {@link RecipeRepository}.
 *
 * <p>This repository stores each recipe as a separate JSON file in the specified storage directory.
 * The filename is based on the recipe's unique identifier.
 *
 * <p><strong>Implementation Notes:</strong>
 *
 * <ul>
 *   <li>Each recipe is stored as {@code {id}.json} in the storage directory
 *   <li>The {@link ObjectMapper} is pre-configured with modules for {@code Optional} and Java 8
 *       date/time support
 *   <li>All polymorphic types ({@code Quantity}, {@code Ingredient}) are handled automatically via
 *       Jackson annotations on the domain classes
 * </ul>
 *
 * @see RecipeRepository
 */
public class JsonRecipeRepository implements RecipeRepository {
  private final Path storageDirectory;

  /**
   * Pre-configured ObjectMapper for JSON serialization.
   *
   * <p>Includes:
   *
   * <ul>
   *   <li>{@link Jdk8Module} for {@code Optional} support
   *   <li>{@link JavaTimeModule} for Java 8 date/time support
   * </ul>
   */
  protected final ObjectMapper objectMapper;

  /**
   * Constructs a new JSON recipe repository.
   *
   * <p>Creates the storage directory if it doesn't exist.
   *
   * @param storageDirectory the directory where recipe JSON files will be stored
   * @throws app.cookyourbooks.repository.RepositoryException if the directory cannot be created, if
   *     the path exists but is not a directory, or if the directory is not accessible
   */
  public JsonRecipeRepository(Path storageDirectory) {
    this.objectMapper = createObjectMapper();

    // TODO: Create directory if it doesn't exist
    // TODO: Validate that path is a directory (not a file)
    // TODO: Throw RepositoryException on failure
    this.storageDirectory = storageDirectory;
    if (!Files.exists(storageDirectory)) {
      try {
        Files.createDirectories(storageDirectory);
      } catch (IOException e) {
        throw new RepositoryException("Failed to create storage directory: " + storageDirectory, e);
      }
    } else if (!Files.isDirectory(storageDirectory)) {
      throw new RepositoryException(
          "Storage path exists but is not a directory: " + storageDirectory);
    }
    if (!Files.isWritable(storageDirectory)) {
      throw new RepositoryException("Storage directory is not writable: " + storageDirectory);
    }
  }

  /**
   * Creates and configures the ObjectMapper for JSON serialization.
   *
   * @return a configured ObjectMapper instance
   */
  private static ObjectMapper createObjectMapper() {
    ObjectMapper mapper = new ObjectMapper();
    mapper.registerModule(new Jdk8Module());
    mapper.registerModule(new JavaTimeModule());
    return mapper;
  }

  @Override
  public void save(Recipe recipe) {
    // Serialize recipe to JSON and write to file (one file per recipe)
    // TO DO: Implement - serialize recipe to JSON and write to file (one file per recipe)
    Path filePath = storageDirectory.resolve(recipe.getId() + ".json");
    try {
      objectMapper.writeValue(filePath.toFile(), recipe);
    } catch (IOException e) {
      throw new RepositoryException("Failed to save recipe with ID " + recipe.getId(), e);
    }
  }

  @SuppressWarnings("null")
  @Override
  public Optional<Recipe> findById(String id) {
    // TODO: Implement - read JSON file and deserialize to Recipe
    Path filePath = storageDirectory.resolve(id + ".json");
    if (!Files.exists(filePath)) {
      return Optional.empty();
    }
    try {
      return Optional.of(objectMapper.readValue(filePath.toFile(), Recipe.class));
    } catch (IOException e) {
      throw new RepositoryException("Failed to read recipe with ID " + id, e);
    }
  }

  @SuppressWarnings("null")
  @Override
  public Optional<Recipe> findByTitle(String title) {
    // TODO: Implement - search all recipes for matching title (case-insensitive)
    return findAll().stream()
        .filter(recipe -> recipe.getTitle().equalsIgnoreCase(title))
        .findFirst();
  }

  @SuppressWarnings("null")
  @Override
  public List<Recipe> findAllByTitle(String title) {
    // TODO: Implement - return all recipes with matching title (case-insensitive)
    return findAll().stream().filter(recipe -> recipe.getTitle().equalsIgnoreCase(title)).toList();
  }

  @SuppressWarnings("null")
  @Override
  public List<Recipe> findAll() {
    // TODO: Implement - read and deserialize all JSON files in directory
    List<Recipe> recipes = new ArrayList<>();

    try (DirectoryStream<Path> stream = Files.newDirectoryStream(storageDirectory, "*.json")) {
      for (Path filePath : stream) {
        try {
          Recipe recipe = objectMapper.readValue(filePath.toFile(), Recipe.class);
          recipes.add(recipe);
        } catch (IOException e) {
          throw new RepositoryException("Failed to read recipe from file: " + filePath, e);
        }
      }
    } catch (IOException e) {
      throw new RepositoryException("Failed to list recipes in directory: " + storageDirectory, e);
    }
    return recipes;
  }

  @Override
  public void delete(String id) {
    // TODO: Implement - delete the JSON file (no-op if doesn't exist)
    Path filePath = storageDirectory.resolve(id + ".json");
    try {
      Files.deleteIfExists(filePath);
    } catch (IOException e) {
      throw new RepositoryException("Failed to delete recipe with ID " + id, e);
    }
  }
}
