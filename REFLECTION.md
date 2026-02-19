# Reflection

Complete all 6 questions below. Each question is worth **4 points** (24 points total).

Your reflection should include **3-5 sentences** for each question. Reference your code submission
with specific file names, class names, or method names where appropriate.

---

## Q1: Domain Model Design (4 points)

**Prompt:** Describe your approach to implementing `PersonalCollectionImpl` and `WebCollectionImpl`.
How did you leverage the `CookbookImpl` reference implementation? What modifications did you make
for each collection type's unique metadata?

**Your Answer:**

_[To understand Json properly, I looked at CookbookImpl to see how to use @JsonCreator and @JsonProperty annotations. The PersonalCollectionImpl included description and notes and I made those type Optional<String> with helper method named normalizedOptionalString() to handle blank Strings. In WebCollectionImpl, I made sourceUrl @NonNull URI and dateAccessed and siteName were optional. I made the modification in Builder in WebCollectionImpl, because I wanted the title and sourceUrl to be set before the build.]_

---

## Q2: Architecture and Testability (4 points)

**Prompt:** The assignment uses interfaces (`RecipeCollection`, `RecipeRepository`) with concrete
implementations. Give a specific example from your code showing how this separation enables testing.
What would be harder to test without the interface abstraction?

**Your Answer:**

_[I was able to understand how to write tests for RecipeCollectionRepository, and I did not need to rely on the implementation of JSON. In the JsonRecipeCollectionRepositoryTest, I tested using save() and findById() methods without needing to know the Jackson configuration. This would be difficult without the interface abstraction.]_

---

## Q3: JSON Serialization (4 points)

**Prompt:** Explain how polymorphic serialization works for `RecipeCollection` in your
`JsonRecipeCollectionRepository`. What Jackson annotations did you add and why? Show an example of
the JSON structure for one collection type.

**Your Answer:**

_[In JsonRecipeCollectionRepository, serialization for RecipeCollection works showing the difference in type of CookbookImpl PersonalCollectionImpl and WebCollectionImpl. I used @JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type") and @JsonSubTypes to allow serialization to do so. An example of the JSON structure :{"type":"personal","id":"abc","title":"My Recipes","recipes":[],"description":"Family favorites","notes":null}. The @JsonCreator and @JsonProperty} where the @JsonCreator and @JsonProperty show how to deserialize the fields to the type.]_

---

## Q4: AI Effectiveness (4 points)

**Prompt:** Identify two specific tasks where AI assistance was most valuable and one where it was
least helpful. For each, explain why you think the AI performed that way.

**Your Answer:**

_[AI was very helpful in understanding the concepts that I had not known before, like Json annotations. I think that since I asked to explain more about the Json annotations, AI was able to make me understand well how to use them. I also used AI to generate a model to show the relations with all of the classes so I could better understand what the connection between all of the classes are and the methods that were important in each. An instance where AI was not very helpful was when CoPilot kept suggesting things while I was typing the code, where I would feel inclined to hit tab and have it autofill for me. This was a helpful feature when implementing the getter or setter methods however, because that is more tedious task then a task of gaining knowledge.]_

---

## Q5: AI for Understanding Code (4 points)

**Prompt:** This assignment provided substantial starter code (interfaces, Jackson-annotated
classes, design patterns). Describe how you used AI to understand unfamiliar parts of the provided
code. What specific questions did you ask? What did you learn that you wouldn't have figured out as
quickly on your own?

**Your Answer:**

_[To help my learning and understanding better, I used AI by asking to explain how CookbookImpl.Builder worked and why it is different from a constructor. This helped me to gain knowledge about Builders and why we use them rather then constructors. Another task I used AI for was to help me understand more about @JsonTypeInfo and @JsonSubTypes in Quantity, which got me to learn about polymorphic deserialization. AI was very helpful to me to complete this assignment and understand new concepts.]_

---

## Q6: AI Iteration (4 points)

**Prompt:** Describe a specific instance where AI-generated code didn't work correctly on the first
try. What was the original code? What was wrong with it? How did you fix it (with or without AI
help)?

**Your Answer:**

_[Initially, AI generated Optional<String> fields for description and notes in PersonalCollectionImpl, but this caused issues with build because the constructor wanted @Nullable String. This gave the incompatible types error. To fix this I changed those fields to @Nullable String and also there was Optional.ofNullable() which I removed from the setter methods of these fields.]_

---
