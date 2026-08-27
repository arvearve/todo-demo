import { RSocketBinding } from "@ifx/rpc-sdk-rsocket";
import {
  IListManagerAddress,
  IListManagerSdk,
  type Response,
  type Task,
} from "./generated/todo/manager/list/contract/IListManager";
import "./style.css";

const form = requiredElement<HTMLFormElement>("add-task-form");
const titleInput = requiredElement<HTMLInputElement>("task-title");
const taskList = requiredElement<HTMLUListElement>("task-list");
const message = requiredElement<HTMLParagraphElement>("message");

const baseUrl = import.meta.env.VITE_IFX_URL ?? "ws://localhost:31337";
const binding = await RSocketBinding.connect({
  url: RSocketBinding.serviceUrl(baseUrl, IListManagerAddress),
});
const manager = new IListManagerSdk(binding);

form.addEventListener("submit", async (event) => {
  event.preventDefault();
  await run(async () => {
    valueOf(await manager.addTask({ title: titleInput.value }));
    form.reset();
    await refresh();
  });
});

taskList.addEventListener("change", async (event) => {
  const checkbox = (event.target as HTMLElement).closest<HTMLInputElement>("input[data-task-id]");
  if (!checkbox) return;
  await run(async () => {
    valueOf(await manager.toggleTask(checkbox.dataset.taskId!));
    await refresh();
  });
});

taskList.addEventListener("click", async (event) => {
  const button = (event.target as HTMLElement).closest<HTMLButtonElement>("button[data-task-id]");
  if (!button) return;
  await run(async () => {
    valueOf(await manager.deleteTask(button.dataset.taskId!));
    await refresh();
  });
});

await run(refresh);

async function refresh(): Promise<void> {
  const tasks = valueOf(await manager.listTasks());
  taskList.replaceChildren(...tasks.map(taskItem));
  message.textContent = tasks.length === 0 ? "Nothing here yet." : `${tasks.length} task${tasks.length === 1 ? "" : "s"}`;
}

function taskItem(task: Task): HTMLLIElement {
  const item = document.createElement("li");
  if (task.completed) item.classList.add("completed");

  const label = document.createElement("label");
  const checkbox = document.createElement("input");
  checkbox.type = "checkbox";
  checkbox.checked = task.completed;
  checkbox.dataset.taskId = task.id;
  const title = document.createElement("span");
  title.textContent = task.title;
  label.append(checkbox, title);

  const remove = document.createElement("button");
  remove.type = "button";
  remove.className = "remove";
  remove.dataset.taskId = task.id;
  remove.textContent = "Remove";
  remove.setAttribute("aria-label", `Remove ${task.title}`);

  item.append(label, remove);
  return item;
}

function valueOf<T>(response: Response<T>): T {
  if (response.type === "ifx.service.Response.Success") return response.value;
  throw new Error(response.errors.map((error) => error.message).join(" "));
}

async function run(action: () => Promise<void>): Promise<void> {
  try {
    message.textContent = "Working…";
    await action();
  } catch (error) {
    message.textContent = error instanceof Error ? error.message : "The request failed.";
  }
}

function requiredElement<T extends HTMLElement>(id: string): T {
  const element = document.getElementById(id);
  if (!element) throw new Error(`Missing #${id}`);
  return element as T;
}
