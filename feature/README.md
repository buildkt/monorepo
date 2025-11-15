# Feature Modules
This document outlines the process for creating new feature modules within the **fabrik** project. 
Our architecture is designed to be modular, with each feature encapsulated in its own set of modules (presentation, domain, data).

## Creating a New Feature Presentation Module
To streamline development, we use a template for the `presentation` layer of a new feature. This 
template includes the necessary Gradle configuration, directory structure, and KSP setups. 

Follow these steps to create a new feature screen:

### Step 1: Duplicate the Template Module
1.  In your project structure, find the `feature/template/presentation` directory.
2.  Copy this entire directory.
3.  Paste it into the `feature` directory and rename it according to the new feature's name. Use a descriptive, lowercase name.

    **Example:** For a new "login" feature, you would rename the copied directory to `feature/login/presentation`.

### Step 2: Configure the `build.gradle.kts` File
Open the `build.gradle.kts` file inside your newly created feature directory 
(e.g., `feature/login/presentation/build.gradle.kts`). 

You need to update two properties to match your new feature's name:
1.  **`android.namespace`**: Change the namespace to reflect the new feature's package name. This is crucial for Android resource and class generation.
2.  **`roborazzi.packages`**: Update the package name that Roborazzi will scan for `@Preview` composables to generate screenshot tests.

    **Example (`feature/login/presentation/build.gradle.kts`):**
```kotlin
plugins {
    // ...
}

android {namespace = "com.fabrik.feature.login" // Changed from com.fabrik.feature.featureName
    // ...
}

// ...
roborazzi {
    // ...
    generateComposePreviewRobolectricTests {
        enable = true
        packages = listOf("com.fabrik.feature.login") // Changed from com.fabrik.feature.featureName
    }
    // ...
}
```

> **Note on Roborazzi Configuration:** It is a best practice to explicitly define the package for 
> Roborazzi to scan. This prevents it from scanning unnecessary modules or third-party libraries, 
> which would significantly slow down test generation and could lead to errors. While it requires 
> this manual update, it ensures your testing pipeline remains fast and targeted.

### Step 3: Update the Source Package Name
Navigate to the source code directory `src/main/kotlin/` inside your new module. You will see a 
package structure that still reflects the template's name (`com/fabrik/feature/featureName`).

1.  Rename this directory to match the namespace you defined in `build.gradle.kts`.
2.  The easiest way to do this is in your IDE by right-clicking the directory and using 
**Refactor > Rename**. This will safely update the package declarations inside all contained files.

    **Example:** Rename `src/main/kotlin/com/fabrik/feature/featureName` to `src/main/kotlin/com/fabrik/feature/login`.

### Step 4: Generate Screen Files using the AI Prompt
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