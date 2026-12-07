# BooksFiles home screen plan

Keep the two action cards centered and the two bottom buttons anchored to their corners. Use the subtitles already inside the cards to show which FB2 will be updated and how many verses the pasted tape contains. Give the bottom-right button a permanent **Added Tapes** label and show the outcome of **Start** in a small banner immediately above the bottom row. That leaves the planet and most of the mountain artwork visible between actions.

## Before starting a conversion

![Current home screen alongside two proposals using the same background. Option A displays the FB2 filename and detected verse count in the existing cards. Option B adds a word and character count strip below the cards.](home-screen-mockups/before-conversion.png)

These are static mockups composited on the repository's actual `background.png` with a centered crop. The current panel is reconstructed from Compose at a representative phone size. The file name and counts are examples. The mockups retain the 24 dp side margins, 12 dp card gap, 14 dp corner radius, translucent blue cards, and bottom alignment. The proposed **Added Tapes** button grows inward to fit its label. A darker teal for **Start** and a muted blue for **Added Tapes** keep the labels legible over the bright horizon.

- **A · Metrics in the buttons.** Replace each instruction in place when the user provides its input. **Choose file** shows `Collected Sermons.fb2`. **Input text** shows `24 verses detected`. A file outline and text-lines icon make the two actions easier to identify. This is the recommended first version.
- **B · Extra text stats.** Keep A and add a read-only `1,180 words · 7,324 characters` strip under **Input text**. Anchor it to the lower edge of the existing card group so it can appear without shifting either card. It helps when users want to catch unexpectedly short or long pastes, and occupies some of the sky. Try it in the input editor first, where people are already reviewing their paste.

## What each number tells the user

| Information | Where it fits | How to count it |
| --- | --- | --- |
| Selected FB2 filename | **Choose file** subtitle | Read Android's provider display name off the main thread. Use `FB2 file selected` when the name is unavailable. |
| Detected verses | **Input text** subtitle | Count the numbered body items the converter recognizes. A heading, line wrap, or blank line does not represent a verse. Use `Verse count unavailable` for unrecognized input and offer guidance in the editor. |
| Paragraphs | Optional output details | If users ask for a paragraph count, use `24 body paragraphs` for paragraphs actually emitted for that tape. Exclude title and section markup. This may equal the verse count for standard tapes, so show one count on Home. |
| Words and characters | Editor or option B | Count the pasted body text, excluding the title and structural verse markers. Count words with locale-aware boundaries. If adding characters, count visible characters as grapheme clusters, include spaces, and exclude line breaks. Document that scope in the details view. |
| Chapter number | Result banner | Show the chapter number returned by duplicate detection, for example `Already in chapter 12`. The number refers to the selected FB2. |

Use icons to support the words. A document and text-lines icon are suitable for the two actions, and a check with `24 verses added` makes success easy to recognize. If **¶** appears in the editor, pair it with `Paragraphs`. Use `characters` for text length so the label describes what is counted.

## What happens after Start

![Three proposed home states on the original background. The empty state keeps both input hints. Successful and duplicate conversions show a compact result banner above the bottom buttons.](home-screen-mockups/conversion-results.png)

| State | Home screen |
| --- | --- |
| Empty or partially filled | Show the original hint for each missing input. Keep **Start** disabled until there is a selected file and nonblank tape text. **Added Tapes** stays available. |
| Converting | Show `Updating…` on the left and disable the action until conversion finishes. |
| Saved | Show `24 verses added` after the FB2 write succeeds. |
| Already present | Show `Already in chapter 12` and leave the existing chapter intact. |
| Read or write failed | Show a plain-language message such as `Couldn't update the FB2 file` with enough detail to guide recovery. Keep the selection and pasted text available for retry. |

Keep the last result visible until the file or text changes, or another conversion starts. Announce new results once through TalkBack. Keep result icons decorative when the adjacent text communicates the same status.

## Patterns from existing apps

- **Google Docs on Android** puts word and character counts behind one Word count command. BooksFiles could use a similar editor details view for secondary metrics so they stay available without taking space from the artwork. [Google Docs Android Word count](https://support.google.com/docs/answer/39003?co=GENIE.Platform%3DAndroid&hl=en)
- **Microsoft Word** shows a scoped word count in the status bar and includes paragraphs and characters in the expanded count. The parallel here is a verse count for the current tape, with a fuller breakdown where the tape is edited. [Word count with screenshots](https://support.microsoft.com/en-us/word/training/show-word-count)
- **Adobe Acrobat Compare Files** starts its results with a summary before offering individual changes. BooksFiles can likewise give the outcome in one line and keep the tape list a predictable destination. [Acrobat comparison results with screenshot](https://helpx.adobe.com/acrobat/using/compare-documents.html)
- **Kobo** exposes reading progress through a dedicated stats control. That works for an ongoing reading session. BooksFiles updates a file in one operation, so the directly relevant signals are input readiness and the conversion outcome. [Kobo reading menu with screenshot](https://help.kobo.com/hc/en-us/articles/360020494854-About-the-Kobo-eReader-Reading-Menu)

## Implementation order

1. **Keep the layout and add the selected filename.** In [`HomeScreen`](../app/src/main/java/org/examples/books_files/features/home/Screen.kt), preserve the background crop and center/bottom alignment. Reuse [`RowButtonItem`](../app/src/main/java/org/examples/books_files/features/home/components/RowItemButton.kt) for the changing subtitles. Resolve the display name in the ViewModel and make sure a slow lookup for an older selection cannot replace a newer filename. Truncate long names to one visual line and make the full name available to accessibility services. Keep **Added Tapes** routed to the same destination.
2. **Share verse detection between preview and conversion.** Derive the preview when [`InputTextDialog`](../app/src/main/java/org/examples/books_files/features/home/components/InputTextDialog.kt) saves text. Extract and verify the existing tape parsing rules in [`TextUtils`](../app/src/main/java/org/examples/books_files/commons/core/TextUtils.kt) so preview and output agree. Check the title separator, sequential numbering, missing markers, whitespace variations, and long tapes. The current loop can leave its count at zero if it reaches the upper bound without a break. Confirm counting against the actual emitted verses before labeling the preview as exact.
3. **Make the conversion outcome explicit.** Replace the overloaded `resultText` in [`HomeState`](../app/src/main/java/org/examples/books_files/features/home/HomeState.kt) with typed outcomes for success, duplicate chapter, and failure. Capture the selected file and text together when starting. The current writer catches write errors and can still be followed by a history insert. Surface failures and only update history after a successful write. If the file saves but the history insert fails, report that distinction so a retry does not add a second chapter.
4. **Verify placement and states on Android.** Compare the blank and populated screen against the current app on a normal portrait device. Check narrow and short layouts, large text, long filenames, dark and bright parts of the artwork, and TalkBack focus. Verify that cards and the bottom row keep their current anchors at normal font sizes and never cover each other at larger sizes. Verify the empty, ready, busy, saved, duplicate, and failed flows. If a fallback layout affects system insets, follow the [fullscreen guidance](ai/fullscreen-mode-skill.md).

Ship option A with the result banner first. Add word or character counts when they help users check a paste, starting in the editor where there is room to explain what each number means.
