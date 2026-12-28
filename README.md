# BuildBuddy AI

An AI-powered Minecraft building companion mod for **Minecraft 1.21.1 + NeoForge**, with a required dependency on **Create 6.0.10**.

## Current development milestone

- NeoForge mod project and Create 6.0.10 development dependency.
- Press **B** to open the BuildBuddy menu.
- GitHub Actions compiles the mod and uploads the JAR as a workflow artifact.

## Planned systems

- Conversational helper entity with follow, stay, and work commands.
- Build planning, previews, material lists, permission checks, and block placement.
- Create machinery planning and operation, including belts, shafts, deployers, mechanical crafters, and factory testing.
- Train planning and construction: track routes, stations, signals, locomotives, and train cars.
- GUI tabs for Chat, Builds, Trains, Create Factories, Materials, and Settings.

## Requirements

- Minecraft Java Edition 1.21.1
- NeoForge 21.1.x
- Create 6.0.10 for Minecraft 1.21.1
- Java 21 (for development)

## Build

Run `gradle build` with Gradle 9.2.1 and Java 21. The compiled JAR is written to `build/libs/`.

The first CI build may take several minutes while Gradle downloads Minecraft and mod dependencies.
