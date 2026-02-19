package app.cookyourbooks.adapters;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import app.cookyourbooks.model.RecipeCollection;
import app.cookyourbooks.repository.RecipeCollectionRepository;
import app.cookyourbooks.repository.RepositoryException;

/**
 * JSON file-based implementation of {@link RecipeCollectionRepository}.
 *
 * <p>This repository stores each recipe collection as a separate JSON file in the specified storage
 * directory. The filename is based on the collection's unique identifier.
 *
 * <p><strong>Polymorphism:</strong> This repository preserves the concrete type of collections.
 * Saving a {@link app.cookyourbooks.model.Cookbook} and loading it back returns a {@code Cookbook},
 * not just a {@code RecipeCollection}. You must configure Jackson's polymorphic type handling for
 * your collection implementations.
 *
 * <p><strong>Implementation Notes:</strong>
 *
 * <ul>
 *   <li>Each collection is stored as {@code {id}.json} in the storage directory
 *   <li>The {@link ObjectMapper} is pre-configured with modules for {@code Optional} and Java 8
 *       date/time support
 *   <li>You must add {@code @JsonTypeInfo} and {@code @JsonSubTypes} annotations to your collection
 *       implementations (similar to how {@code Quantity} and {@code Ingredient} are configured)
 *   <li>Nested recipes within collections are serialized inline—design decision is yours whether to
 *       embed or reference
 * </ul>
 *
 * @see RecipeCollectionRepository
 */
public class JsonRecipeCollectionRepository implements RecipeCollectionRepository {

  private Path storageDirectory;

  /**
   * Pre-configured ObjectMapper for JSON serialization.
   *
   * <p>Includes:
   *
   * <ul>
   *   <li>{@link Jdk8Module} for {@code Optional} support
   *   <li>{@link JavaTimeModule} for Java 8 date/time support (e.g., {@code LocalDate})
   * </ul>
   *
   * <p><strong>Note:</strong> You may need to configure additional settings for your collection
   * class polymorphism. See the assignment writeup for guidance on {@code @JsonTypeInfo} and
   * {@code @JsonSubTypes}.
   */
  private ObjectMapper objectMapper;

  /**
   * Constructs a new JSON recipe collection repository.
   *
   * <p>Creates the storage directory if it doesn't exist.
   *
   * @param storageDirectory the directory where collection JSON files will be stored
   * @throws app.cookyourbooks.repository.RepositoryException if the directory cannot be created, if
   *     the path exists but is not a directory, or if the directory is not accessible
   */
  public JsonRecipeCollectionRepository(Path storageDirectory) {
    this.storageDirectory = storageDirectory;
    this.objectMapper = createObjectMapper();

    // TODO: Create directory if it doesn't exist
    // TODO: Validate that path is a directory (not a file)
    // TODO: Throw RepositoryException on failure
    this.storageDirectory = storageDirectory;
    this.objectMapper = createObjectMapper();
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
    mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    return mapper;
  }

  @Override
  public void save(RecipeCollection collection) {
    // TODO: Implement - serialize collection to JSON and write to file
    Path filePath = storageDirectory.resolve(collection.getId() + ".json");
    try {
      objectMapper.writeValue(filePath.toFile(), collection);
    } catch (IOException e) {
      throw new RepositoryException("Failed to save collection with ID " + collection.getId(), e);
    }
  }

  @SuppressWarnings("null")
  @Override
  public Optional<RecipeCollection> findById(String id) {
    // TODO: Implement - read JSON file and deserialize to RecipeCollection
    // The concrete type (Cookbook, PersonalCollection, etc.) must be preserved
    Path filePath = storageDirectory.resolve(id + ".json");
    if (!Files.exists(filePath)) {
      return Optional.empty();
    }
    try {
      return Optional.of(objectMapper.readValue(filePath.toFile(), RecipeCollection.class));
    } catch (IOException e) {
      throw new RepositoryException("Failed to read collection with ID " + id, e);
    }
  }

  @SuppressWarnings("null")
  @Override
  public Optional<RecipeCollection> findByTitle(String title) {
    // TODO: Implement - search all collections for matching title (case-insensitive)
    return findAll().stream()
        .filter(collection -> collection.getTitle().equalsIgnoreCase(title))
        .findFirst();
  }

  @SuppressWarnings("null")
  @Override
  public List<RecipeCollection> findAllByTitle(String title) {
    // TODO: Implement - return all collections with matching title (case-insensitive)
    return findAll().stream()
        .filter(collection -> collection.getTitle().equalsIgnoreCase(title))
        .toList();
  }

  @SuppressWarnings("null")
  @Override
  public List<RecipeCollection> findAll() {
    // TODO: Implement - read and deserialize all JSON files in directory
    try {
      return Files.list(storageDirectory)
          .filter(path -> path.toString().endsWith(".json"))
          .map(
              path -> {
                try {
                  return objectMapper.readValue(path.toFile(), RecipeCollection.class);
                } catch (IOException e) {
                  throw new RepositoryException("Failed to read collection file: " + path, e);
                }
              })
          .toList();
    } catch (IOException e) {
      throw new RepositoryException(
          "Failed to list collection files in directory: " + storageDirectory, e);
    }
  }

  @Override
  public void delete(String id) {
    // TODO: Implement - delete the JSON file (no-op if doesn't exist)
    Path filePath = storageDirectory.resolve(id + ".json");
    try {
      Files.deleteIfExists(filePath);
    } catch (IOException e) {
      throw new RepositoryException("Failed to delete collection with ID " + id, e);
    }
  }
}
