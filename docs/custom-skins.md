<!-- SPDX-License-Identifier: GPL-3.0-or-later -->
<!-- Copyright (C) 2026 PandaCubGames -->

# Custom skins

Code Buddy can load extra characters from a folder on your computer, next to the built-in
Panda Cub and Pandracula. Nothing is downloaded: the frames are your own local files.

## Make your own skin

Each character is one subfolder holding six SVG files, one per frame:

```
my-character/
  idle.svg
  running.svg
  debugging.svg
  paused.svg
  tap1.svg
  tap2.svg
```

1. Put one or more such subfolders into a folder of your choice.
2. In the IDE, open **Settings | Appearance & Behavior | Code Buddy**, pick that folder
   under **Custom skins folder**, and press **Apply**. The folder is scanned again every time
   you press Apply or OK, and once when the IDE starts.
3. A summary under the folder field says what was found, e.g.
   `Found 2 skin(s). Skipped: ghost (Missing: paused.svg)`. A skin is skipped when a frame
   file is missing, larger than 1 MiB, or contains a reference to a web address or another
   file (`href` or `url(` pointing at `http:`, `https:`, `ftp:` or `file:`).
4. Found skins appear in the **Skin** list, named after their subfolder, after the built-in
   skins.

If a frame file of the selected skin disappears or can't be drawn, Code Buddy shows the
Panda Cub frame of the same name instead, so the buddy never vanishes. If the whole skin
disappears, the selection falls back to Panda Cub.

## Make a character with AI

Most people don't want to draw six SVG frames by hand. Copy the prompt below into any AI
chat, replace the bracketed line with your own character, and save the six files it returns
into one subfolder of your custom skins folder.

```text
Create a character for Code Buddy, a JetBrains IDE plugin where a small character sits on top of the IDE window and reacts to what I do.

My character: [describe it here, for example "a small orange fox wearing round glasses"]

Make six SVG files, one per frame. Each frame shows the same character in the same spot and at the same scale, so switching frames doesn't make it jump:

- idle.svg: nothing is happening; the character relaxes.
- running.svg: my app is running; the character looks busy or excited.
- debugging.svg: a debug session is active; the character inspects something, for example with a magnifying glass.
- paused.svg: the debugger stopped on a breakpoint; the character waits or looks puzzled.
- tap1.svg and tap2.svg: I'm typing. Two frames that alternate, like two paws hitting a keyboard in turn. Keep everything else identical between them.

Rules for every file:

- Plain SVG 1.1 with xmlns="http://www.w3.org/2000/svg", width="128", height="128" and viewBox="0 0 128 128". The character fills most of that square, with the background left transparent.
- Use only shapes and paths (path, circle, ellipse, rect, polygon, line, g) with solid fills and strokes. Linear and radial gradients are fine.
- No text elements, no embedded or linked images, no fonts, no scripts, no foreignObject, no animation, and no href or url() pointing to a web address or a file.
- Keep each file small (well under 1 MB) and readable when shown as small as 32 by 32 pixels: bold shapes, thick outlines, few tiny details.
- Make it an original character. Don't copy characters, logos or artwork from games, films, brands or other plugins.

Give me the six files as six separate code blocks, each one starting with its file name. I'll save them into one folder named after my character, like this:

my-character/
  idle.svg
  running.svg
  debugging.svg
  paused.svg
  tap1.svg
  tap2.svg
```
