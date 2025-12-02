# Feature Modules
This document outlines the process for creating new feature modules within the **buildkt** project.
Our architecture is designed to be modular, with each feature encapsulated in its own set of modules.

## Creating a New Module from Template
To streamline development, we use a Gradle task that automates the creation of new modules from a template. 
This can be used for features, apps, or any other part of the project that follows the template structure.

### Step 1: Run the `createNewFeature` Task
Open a terminal in the root of the **buildkt** project and run the following command.
-   Replace `your_module_name` with a descriptive, lowercase name for your new module (e.g., `login`, `profile`, `showcase-delivery`).
-   Optionally, provide a `featurePath` to specify the parent directory. It defaults to `feature` if omitted.

```text
./gradlew createNewFeature -PfeatureName=<your_module_name> -PfeaturePath=<path>
```

**Example: Creating a showcase app module**
This will create the module in `apps/showcase-catalog/presentation`.
```text
./gradlew createNewFeature --featureName=showcase-catalog --featurePath=apps/
```

This task will automatically:
1.  Create a new directory (e.g., `feature/login/presentation` or `apps/showcase-catalog/presentation`).
2.  Copy the contents from `feature/template/presentation`.
3.  Update the `android.namespace` in `build.gradle.kts` to match the new path (e.g., `com.buildkt.feature.login`).
4.  Update the `roborazzi.packages` list in `build.gradle.kts`.
5.  Rename the source code package from `.../featureName` to match the new module name and path.
6.  Add the new module (e.g., `:feature:login:presentation`) to `settings.gradle.kts`.

After the task completes, **sync your Gradle project** in Android Studio.

> **Note:** If the task fails, it might be because a module with that name already exists at that path. 
> Choose a different name or delete the existing directory if it's a mistake.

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
(e.g., inside src/main/kotlin/com/buildkt/feature/login/).