# Feature Modules
This document outlines the process for creating new feature modules within the **fabrik** project.
Our architecture is designed to be modular, with each feature encapsulated in its own set of modules.

## Creating a New Feature Presentation Module
To streamline development, we use a Gradle task that automates the creation of new feature presentation modules.

### Step 1: Run the `createNewFeature` Task
Open a terminal in the root of the **fabrik** project and run the following command. Replace 
`your_feature_name` with a descriptive, lowercase name for your new feature (e.g., `login`, `profile`).

```text
/gradlew createNewFeature -PfeatureName=your_feature_name
```

**Example:** To create a new "login" feature:
```text
./gradlew createNewFeature -PfeatureName=login
```

This task will automatically:
1.  Create a new directory `feature/login/presentation`.
2.  Copy the contents from `feature/template/presentation`.
3.  Update the `android.namespace` in `build.gradle.kts` to `com.fabrik.feature.login`.
4.  Update the `roborazzi.packages` list in `build.gradle.kts` to `com.fabrik.feature.login`.
5.  Rename the source code directory from `.../featureName` to `.../login`.
6.  Add the new module `:feature:login:presentation` to `settings.gradle.kts`.

After the task completes, **sync your Gradle project** in Android Studio.

> **Note:** If the task fails, it might be because a feature with that name already exists. Choose a different name or delete the existing directory if it's a mistake.

### Step 2: Generate Screen Files using the AI Prompt
The final step is to generate the MVI boilerplate code for your new screen using the provided AI prompt.
1.  **Open the Prompt Template:** Locate and open the `feature/PROMPT_PRESENTATION.md` file in the project root.
2.  **Define Your Goal:** Update the very first line of the prompt to describe the screen you want to generate. Be specific.

    **Example:**
```text
    [Your Goal - e.g., "Generate the MVI files for the 'Login' screen shown in the attached screenshot."]
    
```

3. **Run the Prompt:** Copy the entire content of the updated PROMPT_PRESENTATION.md file and paste 
it into a Gemini-based AI tool. Crucially, you must also attach a screenshot of the new screen you 
want to build.
4. **Implement the Generated Code:** The AI will provide you with six Kotlin files (Configuration.kt, 
UiState.kt, Intent.kt, SideEffect.kt, Reducer.kt, and Pane.kt). Copy the contents of each generated 
file and paste them into the corresponding empty files within your new feature module's source directory 
(e.g., inside src/main/kotlin/com/fabrik/feature/login/).