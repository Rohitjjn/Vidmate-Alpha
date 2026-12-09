# REA MCP Installation Report

Date: 2026-12-08
Status: **Installed, configured for OpenCode, and connected**

## 1. Package and runtime

| Item | Value |
| --- | --- |
| Package | `rea-agents` |
| Version | **7.0.0** (latest at install time) |
| Install method | `npm install -g rea-agents@7.0.0` |
| Binary | `/home/codespace/nvm/current/bin/rea` |
| Node.js | v24.22.2 (satisfies REA engines `^22.23.4 \|\| ^24.22.1 \|\| >=26.12.1`) |
| npm | 11.19.1 |
| CLI version check | `rea --version` → `7.0.0` |

Rationale for global install: `npx` would have registered an ephemeral
`~/.npm/_npx/<hash>` launcher path. A global install registers the stable
`/home/codespace/nvm/current/bin/rea` launcher instead, so the MCP server keeps
working even if the npx cache is pruned. This is a supported npm install route
per REA's install docs.

## 2. Setup procedure (official wizard)

1. Backed up the existing OpenCode config:
   - `/home/codespace/.config/opencode/opencode.jsonc.bak.20261208143023`
2. Ran the official dry-run and reviewed the exact plan:
   ```
   rea setup --client opencode --dry-run --json
   ```
   Plan showed two actions:
   - `configure_client:opencode` → update `~/.config/opencode/opencode.jsonc`
     with backup `opencode.jsonc.rea.backup`
   - `install_skill` → `~/.agents/skills/reverse-engineer-anything`
3. Applied the reviewed plan:
   ```
   rea setup --client opencode --yes --json
   ```
   Result: `status: ready`, applied actions `configured_opencode`,
   `installed_skill`.

REA created its own backup automatically:
`/home/codespace/.config/opencode/opencode.jsonc.rea.backup`.

## 3. Resulting OpenCode configuration

`~/.config/opencode/opencode.jsonc`:
```jsonc
{
  "$schema": "https://opencode.ai/config.json",
  "mcp": {
    "rea": {
      "type": "local",
      "command": [
        "/home/codespace/nvm/current/bin/node",
        "/home/codespace/nvm/current/bin/rea",
        "mcp"
      ],
      "enabled": true,
      "environment": {
        "JAVA_HOME": "/usr/local/sdkman/candidates/java/21.0.13.0+2-ms",
        "REA_APKTOOL_COMMAND": "/home/codespace/.local/share/apktool/apktool",
        "REA_JADX_MCP_JAR": "/home/codespace/.local/share/rea/android/jadx-headless-mcp-0.8.0-all.jar"
      }
    }
  }
}
```

The pre-existing config contained only `$schema`; nothing was lost. The backup
files allow a full rollback.

## 4. Connectivity verification

`opencode mcp list` (run from the workspace):
```
●  ✓ rea connected
   /home/codespace/nvm/current/bin/node /home/codespace/nvm/current/bin/rea mcp
```

`rea doctor --client opencode --json`:
- `healthy: true` for the OpenCode scope
- JADX provider: `configured: true`, `available: true`
- `environment_healthy: false` only because Ghidra/IDA/Kuna are not installed
  (not required for Android static analysis)

`rea doctor --skill --json`:
- skill `state: aligned`, `installed_version: 63`, `installed_tool_count: 274`

## 5. Workflow skill

Installed at `~/.agents/skills/reverse-engineer-anything` with `SKILL.md` and a
`references/` directory. OpenCode can discover this shared skill location.

## 6. Limitations / notes

- Ghidra, IDA, and Kuna are **not** configured. They are native-binary engines
  and are unnecessary for Android/JADX/Apktool work.
- The optional Frida native install script was not executed by npm
  (`npm warn install-scripts ... frida`). Frida is not needed for static APK
  analysis; it only affects optional dynamic/runtime providers.
- MCP connectivity was verified via the OpenCode CLI. An already-running
  OpenCode TUI session must be restarted (or reloaded) to pick up a newly
  registered MCP server.
- To update later: `npm i -g rea-agents@latest` then re-run
  `rea setup --client opencode --dry-run --json` and apply after review.
