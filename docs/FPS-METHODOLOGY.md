# FPS measurement policy

NEXUS must distinguish measured FPS from estimates.

## Before a benchmark exists

Show device model, Android version, available/total memory, selected Minecraft version, loader, renderer, resolution, and graphics settings when available. Display FPS as **Not measured**. Do not invent a numeric result from a phone model or RAM size alone.

## Benchmark record

A future benchmark record should include:
- Device model and chipset/GPU
- Android version and thermal state
- Minecraft version and Java runtime
- Loader and exact mod list
- Renderer, resolution, render distance, simulation distance, and graphics settings
- Test scene/world, duration, warm-up, and sampling method
- Average FPS plus 1% low and frame-time distribution

## Estimate labels

If a model is introduced later, label it as an estimate and show its confidence interval and source benchmark count. Never present an estimate as a guaranteed FPS result.
