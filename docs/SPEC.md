# The `.van` Format

**Version:** 1 (Draft)

## 1. Purpose

`.van` is a lightweight archive format for sharing and distributing plugins, UI elements, and extensions for the **Vantail** runtime (a Rust and TypeScript desktop wrapper for web apps).

Developers can use `.van` to package reusable building blocks—such as React components, UI controls, or custom titlebars—and share them with others.

## 2. Package Name

A `.van` archive is named:

<name>-<version>.van

`<name>` and `<version>` come from `manifest.json`. The build tool generates the archive name automatically.

## 3. Archive Format

A `.van` file is a standard ZIP archive (using `store` or `deflate`, without encryption).

Layout:

<name>-<version>.van/
├── manifest.json
└── dist/

- `manifest.json` sits at the root and describes the package.
- `dist/` sits at the root and contains the built/packaged files of the extension or UI element.
- Symbolic links (files or directories) are skipped when creating the archive and are not included.
- `.van` is independent of npm and is not distributed via npm.

## 4. Manifest (`manifest.json`)

`manifest.json` is a UTF-8 JSON object with these required fields:

- `name` (string): Package name.
- `version` (string): Version string (e.g., `0.1.0`).
- `entrypoint` (string): Entry file path relative to `dist/` (for example, `index.js` or `titlebar.js`).

Example:

{
  "name": "custom-titlebar",
  "version": "0.1.0",
  "entrypoint": "titlebar.js"
}

Here, the entry file inside the archive is `dist/titlebar.js`.