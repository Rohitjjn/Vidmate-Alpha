# Environment Audit — Android RE / REA MCP Setup

Date: 2026-12-08
Auditor: OpenCode (automated system audit)
Workspace: `/workspaces/Vidmate-Alpha`

## 1. Platform summary

| Item | Value |
| --- | --- |
| OS | Ubuntu 24.04.5 LTS (Noble Numbat) |
| Kernel | `6.8.0-1070-azure` |
| Architecture | x86_64 |
| Shell | `/bin/bash` |
| Environment type | **Remote development container / GitHub Codespaces** (Docker `/.dockerenv` present, Microsoft Hypervisor, `/workspaces` bind mount) |
| Windows / WSL / Termux | No (native Linux container) |
| User | `codespace` (uid 1000) |
| Privilege escalation | Passwordless `sudo` available |

### Hardware / resources

| Resource | Value |
| --- | --- |
| CPU | 2 vCPU (AMD EPYC 7763), x86_64 |
| RAM | 7.8 GiB total, ~6.0 GiB available at audit time |
| Swap | 0 B (none) |
| Disk `/` | 32 G total, 18 G available (42% used) |
| Disk `/tmp` | 38 G available |
| Disk `/workspaces` | 18 G available |
| Home usage | ~1.5 G |

**Constraint notes:** 2 vCPU / ~6 GiB free RAM is workable for JADX and Gradle
but not generous. JADX/AGP/Gradle must run with bounded parallelism. No swap
means a memory spike can OOM-kill a process instead of slowing down. 18 G free
is sufficient for SDK + Gradle caches + a small app build, but large emulators
or Android Studio are not advisable.

## 2. Existing tool inventory

| Tool | Status | Version | Path |
| --- | --- | --- | --- |
| OpenCode | Present | 1.19.6 | `/home/codespace/nvm/current/bin/opencode` |
| Node.js | Present | v24.22.2 | `/home/codespace/nvm/current/bin/node` |
| npm | Present | 11.19.1 | `/home/codespace/nvm/current/bin/npm` |
| Java (default) | Present | OpenJDK 25.0.5 (Microsoft) | `/home/codespace/java/current/bin/java` (sdkman symlink) |
| javac (default) | Present | 25.0.5 | `/home/codespace/java/current/bin/javac` |
| JDK 21 | Present | OpenJDK 21.0.13 (Microsoft) | `/usr/local/sdkman/candidates/java/21.0.13.0+2-ms` |
| JDK 25 | Present | OpenJDK 25.0.5 (Microsoft) | `/usr/local/sdkman/candidates/java/25.0.5.0+2-ms` |
| Gradle (global) | Present | 9.8.2 | `/usr/local/sdkman/candidates/gradle/current/bin/gradle` |
| Git | Present | 2.56.0 | `/usr/local/bin/git` |
| Python 3 | Present | 3.14.2 | `/home/codespace/.python/current/bin/python3` |
| `ps` (procps-ng) | Present | 4.0.4 | system `ps` (REA Linux prerequisite satisfied) |
| `sha256sum` | Present | coreutils | `/usr/bin/sha256sum` |
| `curl` / `wget` / `unzip` / `jq` | Present | — | system |

Verified: both JDK 21 and JDK 25 include the compiler modules
(`java.compiler`, `jdk.compiler`), so either is a **full JDK**, not a JRE.

## 3. Missing dependencies

| Tool | Status | Notes |
| --- | --- | --- |
| REA MCP (`rea-agents`) | **Missing** | No MCP servers registered in OpenCode |
| JADX Headless MCP 0.8.0 | **Missing** | Required by REA Android provider |
| Apktool | **Missing** | Rea needs ≥ 2.7.0; target ≥ 3.0.2 |
| Android SDK (`sdkmanager`) | **Missing** | No Android SDK found anywhere |
| Android Platform Tools (`adb`) | **Missing** | — |
| Android Build Tools (`aapt2`, `apksigner`, `zipalign`) | **Missing** | — |
| Android Platform (`android-36`) | **Missing** | — |
| Gradle Wrapper caches | **Missing** | `~/.gradle/wrapper/dists` absent |
| Android project directories | **None** | Workspace contains only `README.md` and `.git` |
| Target APK | **None** | No `.apk` present yet (user will supply) |

## 4. Existing OpenCode configuration

| Path | Content |
| --- | --- |
| `~/.config/opencode/opencode.jsonc` | Only `{"$schema": "https://opencode.ai/config.json"}` |
| `~/.config/opencode/package.json` | Single dependency: `@opencode-ai/plugin` 1.19.6 |
| `~/.config/opencode/node_modules` | Installed plugin deps |
| Project config | None (`opencode.json*` absent in workspace) |
| MCP servers | **None** (`opencode mcp list` → "No MCP servers configured") |

**Conclusion:** Configuration is effectively default. There is no working
custom configuration to protect, but it will be backed up before any change
anyway, per the no-overwrite rule.

## 5. Node.js compatibility for REA

- Latest `rea-agents`: **7.0.0**
- Required engines: `^22.23.4 || ^24.22.1 || >=26.12.1`
- Installed: **v24.22.2** → **compatible** (and additionally `v22.23.4` is
  available locally via nvm if needed).
- **No Node.js change is required.**

## 6. Recommended installation strategy

1. **REA first-class, tools pinned to official docs.**
   - `rea-agents@7.0.0` via `npx` (official command), configured for OpenCode
     with `--client opencode`, after a `--dry-run` review and with backups.
   - JADX Headless MCP **0.8.0** JAR to
     `~/.local/share/rea/android/`, SHA-256 verified against REA's pin
     `4b9a01c23845c123c217840182d2b5f2c26a7ca20dec3d08810b310fc80a2372`.
   - Apktool **3.0.3** (satisfies the `>= 3.0.2` requirement and includes the
     CVE-2026-39973 fix).
2. **JDK selection without global disruption.**
   - Leave the machine-wide default (`JAVA_HOME` → JDK 25) untouched.
   - Use **JDK 21** for REA/JADX and for Gradle via scoped settings
     (`JAVA_HOME` in the MCP server env, and `org.gradle.java.home` in the
     Gradle project), because REA's JADX bridge is verified on Linux with
     JDK 21 and AGP tooling is best supported on JDK 17/21.
3. **Android SDK installed per-user**, not system-wide:
   - `$HOME/android-sdk` with command-line tools, `platform-tools`,
     `platforms;android-36`, `build-tools;36.0.0`.
   - Environment exported via a guarded block in `~/.bashrc` (backed up first).
4. **Gradle via wrapper only.** Do not install additional global Gradle.
   - Toolchain: AGP **8.13.2** + Gradle **8.13** (wrapper) + Kotlin **2.3.21**
     + Compose BOM, compileSdk/targetSdk 36, minSdk 24.
5. **Verification with our own artifact.** Build a small independently-authored
   Compose app, then run JADX, Apktool, `apksigner`, and `zipalign` against the
   APK we built. This proves the toolchain end-to-end without downloading or
   executing any third-party APK.

## 7. Constraints & risk controls

- Do **not** install Android Studio or an emulator (not needed; headless).
- Do **not** change the global default JDK; scope JDK 21 to REA and Gradle.
- Do **not** overwrite `~/.config/opencode/opencode.jsonc` without a `.bak`.
- Do **not** touch unrelated projects (workspace is clean).
- Keep JADX heap/parallelism modest for ~6 GiB free RAM.
- Never execute the target APK; static analysis only.
