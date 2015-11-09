<p align="center">
  <img src="Assets/logo.png" alt="Seam Carving Logo" width="128" height="128" />
</p>

<h1 align="center">Seam Carving</h1>

<p align="center">
  A Java Swing desktop application for content-aware image retargeting using the <strong>Forward Energy</strong> dynamic programming seam carving algorithm.
</p>

<p align="center">
  Looking for the browser version? Check out <a href="https://github.com/BenSabah/SeamCarvingJS">SeamCarvingJS</a>.
</p>

## Features

- **Forward Energy seam carving** — Java implementation in `Retargeter` using dynamic programming cost matrices and incremental seam removal (`helperMatrix` + `seamOrderMatrix`).
- **Horizontal & vertical retargeting** — Shrink or stretch images to an exact target **Width** or **Height** (vertical retargeting reuses the horizontal engine via CW/CCW rotation).
- **Seam visualization** — Overlay the seams selected for removal or duplication in red before resizing with **Show seams**.
- **Image processing utilities** — Convert to **Gray scale**, compute **Gradient magnitude**, and rotate **CW** / **CCW**.
- **Interactive window resizing (bonus)** — Resizing an opened `ImageWindow` dynamically retargets the displayed image to match the new window dimensions.
- **Open, reset & export** — Browse for local image files, reset back to the original image, and save results as PNG from any image window.
- **Operation history** — Tracks every applied operation in the window title and status box.

## Requirements

- **Java JDK 7+** (the Eclipse project targets `JavaSE-1.7`; the IntelliJ project is configured for `JDK_19` / Corretto 19).
- Standard Java Swing / AWT / ImageIO only — no external dependencies.

## Build & Run

From the repository root:

```powershell
# Compile
javac -d bin src/edu/cg/*.java

# Run
java -cp bin edu.cg.MainWindow
```

### Packaging with the Application Icon

Both `MainWindow` and `ImageWindow` load [`Assets/logo.png`](Assets/logo.png) as their runtime window icon (via classpath resource `/Assets/logo.png` with a fallback to the `Assets/logo.png` file path).

To package a runnable JAR that embeds `Assets/`:

```powershell
jar --create --file SeamCarving.jar --main-class edu.cg.MainWindow -C bin . -C . Assets/logo.png
```

On JDK 14+, you can create a native Windows launcher or installer using [`Assets/icon.ico`](Assets/icon.ico) by reference:

```powershell
jpackage --input . --main-jar SeamCarving.jar --main-class edu.cg.MainWindow --name SeamCarving --icon Assets/icon.ico
```

## Usage

1. Launch `edu.cg.MainWindow`.
2. Click **Browse...** (or type a path and press Enter) to open an image.
3. Adjust target **Width** or **Height**, then click **Show seams** to preview seams in red or **Retarget Horizontal** / **Retarget Vertical** to resize.
4. Use **Gray scale**, **Gradient magnitude**, **Rotate CW**, or **Rotate CCW** as needed.
5. Click **Reset to original** to reload the original file, or **Save as...** in any image window to export as PNG.

## Project Structure

- [`src/edu/cg/MainWindow.java`](src/edu/cg/MainWindow.java) — Main Swing control panel, file browsing, action buttons, status log, and shared window icon loader.
- [`src/edu/cg/ImageWindow.java`](src/edu/cg/ImageWindow.java) — Image preview window with PNG export and resize-listener retargeting.
- [`src/edu/cg/ImageProc.java`](src/edu/cg/ImageProc.java) — Static image helpers (retargeting entry points, grayscale, gradient magnitude, rotation, scale down, RGB packing).
- [`src/edu/cg/Retargeter.java`](src/edu/cg/Retargeter.java) — Forward Energy dynamic programming seam carving engine.
- [`Assets/logo.png`](Assets/logo.png) — Application logo (`128×128` PNG) used in this README and Swing window icons.
- [`Assets/icon.ico`](Assets/icon.ico) — Multi-resolution Windows icon (`16×16`, `32×32`, `48×48`, `64×64`, `128×128`) for packaging/build references.
