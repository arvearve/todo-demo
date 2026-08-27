import { defineConfig } from "vite";

export default defineConfig({
  // Local iFX packages are symlinked during development. Resolve them through
  // node_modules so Vite applies its CommonJS compatibility transform.
  resolve: {
    preserveSymlinks: true,
  },
});
