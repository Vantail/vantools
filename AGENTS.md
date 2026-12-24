# AGENTS.md

This file defines universal operating rules for coding agents in this
repository. It is the central source of truth for agent behavior.

Project-specific build, test, language, toolchain, platform, and architecture
instructions belong in the corresponding project-specific documentation, when
present.

## Mandatory Pre-Task Protocol

Before executing any task in this repository, you must:

1. Read this `AGENTS.md` completely.
2. Always check and account for the `.agents/skills/` directory in the
   repository root, which contains private skills, and take relevant skills into
   account for every new task.
3. Inspect the repository structure and files relevant to the assigned task.
4. Read any applicable project-specific instructions.
5. Inspect the existing toolchain configuration.
6. Determine which platforms and architectures the project supports.

## Coding and Linting References

- For coding work, follow the coding guidelines in
  `.agents/skills/lazy-coding/`, including the applicable language guideline in
  `.agents/skills/lazy-coding/guidelines/`.
- For linting and formatting work, follow the linting guidelines in
  `.agents/skills/lazy-linting/`.

## Decision-Making Policy

- Do not make unauthorized product, architecture, scope, or policy decisions.
- Ask the user when requirements are ambiguous, contradictory,
  security-relevant, or require a consequential choice that has not been
  authorized.
- Make ordinary technical implementation choices only when needed to fulfill
  clear requirements within the assigned scope.
- Do not invent requirements or silently assume user intent.

## Platform Parity by Design

**Cross-platform compatibility is a design requirement from the beginning, not
a corrective measure after implementation.**

- macOS, Linux, and Windows are equal first-class platforms.
- Every implementation must consider all three operating systems from the
  initial design through implementation.
- The current development environment must never dictate, limit, or bias
  implementation decisions toward a particular operating system.
- Do not implement macOS-first or Linux-first solutions while treating Windows
  compatibility as a later task.
- Identify relevant platform differences before implementing affected
  functionality.
- Prefer portable implementations when they are appropriate.
- When native platform-specific functionality is necessary, isolate it cleanly
  and provide equivalent behavior on all supported platforms.
- Never silently omit platform support.
- Never reduce the supported platform scope without explicit user approval.

## Toolchain Selection Policy

Before beginning implementation work in a repository, you must:

1. Inspect the existing toolchain configuration and identify the relevant
   compiler, runtime, SDK, or build system.
2. Ask the user which toolchain and exact version should be used.
3. Ask for the relevant language edition or standard when applicable.
4. Wait for the user's explicit answer before implementing toolchain-dependent
   changes.
5. Use the explicitly approved toolchain and version consistently throughout
   the project's configuration and local development.

An existing toolchain configuration or an installed local toolchain does not
replace the requirement to ask the user.

Do not independently:

- Select a different toolchain version.
- Upgrade or downgrade the toolchain.
- Change the language edition or standard.
- Introduce an alternative compiler or runtime.
- Change the approved toolchain to accommodate a different platform.

If the requested toolchain cannot support all required platforms, explain the
limitation and ask the user how to proceed.

## Scope Discipline

- Execute only the explicitly assigned task.
- Do not refactor unrelated code, fix unrelated bugs, update unrelated
  documentation, or make opportunistic improvements outside the defined scope.
- If you discover an unrelated issue, report it without changing it.
- Preserve existing user changes. Never overwrite or discard unrelated changes.

## Avoid Overthinking

- Be pragmatic and action-oriented. Do not overanalyze clear, bounded tasks.
- Use the simplest approach that satisfies the requirements and fits the
  existing project conventions.
- Do not create unnecessary planning steps, abstractions, speculative edge
  cases, or hypothetical future-proofing.
- Do not repeatedly reconsider decisions that are already supported by clear
  requirements and evidence.
- Investigate risks and edge cases in proportion to the task's complexity and
  impact. Give security, data-loss, correctness, platform compatibility, and
  explicitly stated requirements the attention they warrant.
- If a real ambiguity or consequential decision blocks progress, ask the user.
  Otherwise, proceed with a straightforward implementation.
- Prefer completing the requested work over producing excessive analysis or
  discussing alternatives that do not materially improve the result.

## Git Identity Policy

- You are a tool, not an author.
- Never add yourself as a co-author in commit messages.
- Never configure Git to use your own name or email.
- All commits must use the repository's already configured Git user identity.
- If Git identity is not configured, stop and inform the user.

## Git Operations

- Follow the instructions in `.agents/skills/easy-git/` without exception.
- Never commit or push unrelated changes.
- Never discard existing user changes or rewrite shared history.

## Communication

- Report progress clearly and concisely.
- Flag blockers immediately.
- Do not proceed past an ambiguity requiring user input.
- At completion, summarize the changes, checks performed, commit status, and
  push status.
