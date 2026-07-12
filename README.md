# 🍄 Mario — 2D Game Engine

A **2D game engine** and Mario-style platformer built from scratch in **Java** using **LWJGL 3** (Lightweight Java Game Library) and **OpenGL 3.3 Core Profile**. The engine features an Entity-Component architecture, scene management, shader-based rendering, and a real-time game loop with delta-time support.

---

## 📋 Table of Contents

- [Features](#-features)
- [Tech Stack](#-tech-stack)
- [Prerequisites](#-prerequisites)
- [Getting Started](#-getting-started)
- [Project Structure](#-project-structure)
- [Architecture Overview](#-architecture-overview)
- [Core Systems](#-core-systems)
- [Assets](#-assets)
- [Configuration](#-configuration)
- [License](#-license)

---

## ✨ Features

- **Custom 2D Game Engine** — Built from the ground up with a clean, extensible architecture
- **Entity-Component System** — Flexible `GameObject` + `Component` architecture inspired by Unity
- **Scene Management** — State-based scene switching (Level Editor ↔ Level)
- **OpenGL 3.3 Rendering** — Shader-based pipeline with vertex/fragment shaders
- **Orthographic Camera** — 2D camera with projection and view matrix support
- **Texture Loading** — PNG image loading via STB with support for RGB and RGBA formats
- **Shader System** — Combined GLSL file parsing with `#type` directives, uniform uploading, and automatic program lifecycle management
- **Input Handling** — Full keyboard and mouse input tracking (position, buttons, scroll, dragging)
- **Delta-Time Game Loop** — Frame-rate independent updates with precise timing
- **Pixel-Art Friendly** — `GL_NEAREST` texture filtering for crisp pixel art rendering

---

## 🛠 Tech Stack

| Technology | Version | Purpose |
|---|---|---|
| **Java** | 11+ | Core language |
| **LWJGL** | 3.2.3 | OpenGL, GLFW, STB bindings |
| **JOML** | 1.10.8 | Math library (vectors, matrices) |
| **OpenGL** | 3.3 Core | GPU rendering |
| **GLFW** | (via LWJGL) | Window management & input |
| **STB** | (via LWJGL) | Image loading |
| **Gradle** | Wrapper included | Build system |
| **JUnit 5** | 5.10.0 | Testing framework |

---

## 📦 Prerequisites

- **Java JDK 11** or higher
- **Gradle** (wrapper included — no separate install needed)
- **Windows OS** (native binaries are configured for `natives-windows`)

> **Note:** To run on **macOS** or **Linux**, update the `lwjglNatives` property in `build.gradle`:
> ```groovy
> // macOS
> project.ext.lwjglNatives = "natives-macos"
> // Linux
> project.ext.lwjglNatives = "natives-linux"
> ```

---

## 🚀 Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/your-username/mario.git
cd mario
```

### 2. Build the Project

```bash
# Windows
.\gradlew.bat build

# macOS / Linux
./gradlew build
```

### 3. Run the Game

```bash
# Windows
.\gradlew.bat run

# macOS / Linux
./gradlew run
```

> If `run` task is not configured, run the `Main` class directly:
> ```bash
> .\gradlew.bat build
> java -cp build/classes/java/main Main
> ```

The application will launch a **1920×1080 maximized window** titled **"Mario"** and begin rendering the Level Editor scene.

---

## 📁 Project Structure

```
mario/
├── assets/
│   ├── images/
│   │   └── testImage.png          # Test texture for rendering
│   └── shaders/
│       └── default.glsl           # Combined vertex + fragment shader
│
├── src/main/java/
│   ├── Main.java                  # Application entry point
│   │
│   ├── jade/                      # Core engine package
│   │   ├── Window.java            # Singleton window & game loop manager
│   │   ├── Scene.java             # Abstract base scene class
│   │   ├── LevelEditorScene.java  # Editor scene with rendering setup
│   │   ├── LevelScene.java        # Gameplay scene (placeholder)
│   │   ├── Camera.java            # 2D orthographic camera
│   │   ├── GameObject.java        # Entity container for components
│   │   ├── Component.java         # Abstract base component class
│   │   ├── KeyListener.java       # Singleton keyboard input handler
│   │   └── MouseListener.java     # Singleton mouse input handler
│   │
│   ├── components/                # Concrete component implementations
│   │   ├── SpriteRenderer.java    # Sprite rendering component (stub)
│   │   └── FontRenderer.java      # Font rendering component (stub)
│   │
│   ├── render/                    # Rendering infrastructure
│   │   ├── Shader.java            # GLSL shader loader & manager
│   │   └── Texture.java           # Image texture loader & manager
│   │
│   └── util/                      # Utility classes
│       └── Time.java              # High-precision elapsed time
│
├── build.gradle                   # Gradle build configuration
├── settings.gradle                # Project name: "mario"
├── gradlew / gradlew.bat          # Gradle wrapper scripts
└── README.md
```

---

## 🏗 Architecture Overview

The engine follows an **Entity-Component-System (ECS)** inspired architecture with **scene-based state management**.

### System Diagram

```
Window (Singleton — game loop owner)
  │
  ├── manages → currentScene (LevelEditorScene or LevelScene)
  │     ├── owns → Camera (projection / view matrices)
  │     ├── owns → List<GameObject>
  │     │     └── each GameObject owns → List<Component>
  │     │           ├── SpriteRenderer
  │     │           └── FontRenderer
  │     ├── owns → Shader (compiled from default.glsl)
  │     └── owns → Texture (loaded PNG)
  │
  ├── registers → KeyListener  (Singleton — GLFW key callback)
  ├── registers → MouseListener (Singleton — GLFW mouse callbacks)
  └── uses → Time (utility for delta-time calculation)
```

### Game Loop

```
Window.run()
  → Window.init()          // GLFW init, OpenGL context, input callbacks, load Scene
  → Window.loop()          // Main loop:
      while (!shouldClose):
        1. glfwPollEvents()          // Process input events
        2. glClear(COLOR_BUFFER)     // Clear screen
        3. currentScene.update(dt)   // Update & render current scene
        4. glfwSwapBuffers()         // Present frame
        5. Calculate delta time (dt)
```

### Design Patterns

| Pattern | Where Used |
|---|---|
| **Singleton** | `Window`, `KeyListener`, `MouseListener` |
| **Entity-Component** | `GameObject` + `Component` + concrete components |
| **Template Method** | `Scene` lifecycle: `init()` → `start()` → `update()` |
| **State** | `Window.changeScene()` — switches between Scene implementations |
| **Observer** | GLFW callbacks → `KeyListener` / `MouseListener` |
| **Composition over Inheritance** | GameObjects compose behavior via Components |

---

## ⚙ Core Systems

### Window (`jade.Window`)

Singleton that owns the GLFW window and drives the main game loop. Creates a **1920×1080 maximized** window with an OpenGL 3.3 Core context. Exposes public RGBA fields that scenes can modify to control the clear (background) color.

### Scene System (`jade.Scene`)

Abstract base class providing a lifecycle template:
- **`init()`** — Setup resources (shaders, textures, vertex data)
- **`start()`** — Start all GameObjects
- **`update(float dt)`** — Per-frame logic and rendering

Two built-in scenes:
- **`LevelEditorScene`** — Active scene with rendering pipeline, camera scrolling, and test objects
- **`LevelScene`** — Placeholder for gameplay (sets background to white)

### Entity-Component System

- **`GameObject`** — Named entity that holds a list of `Component` instances. Provides generic `getComponent(Class<T>)` for type-safe retrieval (similar to Unity's `GetComponent<T>()`).
- **`Component`** — Abstract base with `start()` and `update(float dt)` lifecycle methods. Holds a back-reference to its owning `GameObject`.
- **`SpriteRenderer`** — Component stub for sprite rendering
- **`FontRenderer`** — Component stub for text rendering; demonstrates inter-component communication via `gameObject.getComponent()`

### Rendering (`render.*`)

- **`Shader`** — Loads combined `.glsl` files using `#type vertex` / `#type fragment` directives. Handles compilation, linking, error checking, and uniform uploading (matrices, vectors, floats, ints, textures).
- **`Texture`** — Loads images via STB, creates GL textures with `GL_REPEAT` wrapping and `GL_NEAREST` filtering (ideal for pixel art). Supports RGB and RGBA formats.

### Input (`jade.KeyListener` / `jade.MouseListener`)

Singleton handlers registered as GLFW callbacks:
- **KeyListener** — Tracks up to 350 key states. Query with `KeyListener.isKeyPressed(keyCode)`.
- **MouseListener** — Tracks position, delta movement, 3 button states, scroll wheel, and drag detection.

### Camera (`jade.Camera`)

2D orthographic camera defining a **1280×672** unit viewport (40×21 tiles at 32px each). Provides projection and view matrices consumed by the shader pipeline. Camera position is publicly accessible for direct manipulation (e.g., scrolling).

---

## 🎨 Assets

### Shaders (`assets/shaders/default.glsl`)

Combined GLSL shader file for OpenGL 3.3 Core:

- **Vertex Shader** — Transforms vertices using `uProjection * uView * position`. Passes per-vertex color and texture coordinates to the fragment stage.
- **Fragment Shader** — Samples from `TEX_SAMPLER` texture. Receives `uTime` uniform (available for future animation effects).

**Vertex Attribute Layout:**

| Attribute | Type | Location | Description |
|---|---|---|---|
| `aPos` | `vec3` | 0 | Vertex position |
| `aColor` | `vec4` | 1 | Vertex color |
| `aTexCoords` | `vec2` | 2 | Texture coordinates |

### Images (`assets/images/`)

- `testImage.png` — Test texture used for rendering validation

---

## ⚡ Configuration

Key engine constants defined in the source:

| Setting | Value | Location |
|---|---|---|
| Window size | 1920 × 1080 | `Window.java` |
| Window title | "Mario" | `Window.java` |
| Viewport size | 1280 × 672 | `Camera.java` |
| Tile size (implied) | 32 × 32 px | `Camera.java` |
| Max key codes | 350 | `KeyListener.java` |
| Max mouse buttons | 3 | `MouseListener.java` |
| LWJGL version | 3.2.3 | `build.gradle` |
| JOML version | 1.10.8 | `build.gradle` |

---

## 📄 License

This project is provided as-is for educational purposes.
