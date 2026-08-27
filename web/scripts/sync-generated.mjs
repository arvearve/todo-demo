import { cp, mkdir, rm } from "node:fs/promises";
import { dirname, resolve } from "node:path";
import { fileURLToPath } from "node:url";

const webRoot = resolve(dirname(fileURLToPath(import.meta.url)), "..");
const source = resolve(
  webRoot,
  "../build/generated/todo.subsystem.local/main/resources/ksp/todo/manager/list/contract",
);
const destination = resolve(webRoot, "src/generated/todo/manager/list/contract");

await rm(destination, { recursive: true, force: true });
await mkdir(dirname(destination), { recursive: true });
await cp(source, destination, { recursive: true });

