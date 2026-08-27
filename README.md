# iFX Todo

A deliberately small iFX application with one resource access, one manager, and one browser client.

```text
web
  -> generated IListManagerSdk
    -> IListManager / ListManager
      -> generated ITaskAccess proxy
        -> ITaskAccess / TaskAccess
```

`TaskAccess` owns the in-memory task data. `ListManager` owns the browser-facing use cases. The browser never imports handwritten API types: `ifx.rpc.typescript.ksp` generates `IListManagerSdk` and the accompanying TypeScript models from the Kotlin contract.

## Run it

```bash
# terminal 1
./kotlin run

# terminal 2
cd web
npm install
npm run dev
```

Open the Vite URL printed in terminal 2. The iFX Service Explorer is available at <http://localhost:31337>.

## Generate the SDK

```bash
cd web
npm run generate
```

That command builds `todo.subsystem.local`, runs the iFX TypeScript KSP processor, and copies only `IListManager.ts` into `web/src/generated`. Generated files are not edited by hand.

## Project shape

- `todo.access.task.contract`: the resource contract and storage model.
- `todo.access.task.service`: an in-memory `TaskAccess` implementation.
- `todo.manager.list.contract`: browser-facing operations, DTOs, and typed errors.
- `todo.manager.list.service`: `ListManager`, which reaches `TaskAccess` through an iFX proxy.
- `todo.subsystem.local`: host composition and generated-descriptor ownership.
- `web`: framework-free TypeScript UI using the generated RSocket SDK.

The in-memory adapter is intentional. Persistence, authentication, deployment, and extra framework layers would obscure the service boundaries this repository exists to illustrate.
