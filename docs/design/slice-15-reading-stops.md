# Slice 15: reading a page with the D-pad

## What was wrong

Focus mode only knew controls. Measured on a documentation page at 960x540: 14 stops on 2452 pixels, and 664 pixels from one button to the next stop. The text between them could not be read, because one press scrolled up to six times until it found the next control.

Two more faults sat behind it. The scroll was asked for in CSS pixels and applied in device pixels, so it moved half as far as intended. And a stop that cannot take DOM focus, such as a label around a radio button, left the DOM focus on the previous stop: the next press started from there and landed on the same label again.

## What changes

- **Reading stops.** The page also reports headings, paragraphs, list items, code blocks, table rows, captions and pictures. A block that holds another stop is not a stop itself, and neither is text inside a control.
- **One press, one step.** A press moves the page at most 60 percent of the screen in total. When no stop came into view by then, the press is done and the next one continues.
- **Tall blocks.** A block taller than the screen is entered at its near edge and scrolled through to its end before focus moves on.
- **One stop per choice.** For a checkbox or radio inside its label, the label is the stop. For any other control inside a label, the control is.
- **The DOM focus follows the ring.** Where the new stop cannot take it, the old one loses it.

## Interfaces

`collect()` marks an entry with `reading`. `PageFocusable.isReading` carries it. `SpatialResult.Scroll` is a press that only scrolls. `SpatialSearch.pressTravel` is the limit.

## Failure modes and consequences

- The choice between pointer and focus mode still counts controls only, so no page changes mode.
- A page opens on its first control as before. Text comes first only when no control is on screen.
- OK on text taps the middle of it. That is harmless, because a block with a link inside is never a stop.
- Text in plain `div` elements is no stop. The limit per press still keeps it readable.
- More entries per snapshot. The band of one screen around the viewer limits them, and the size check runs before any style is computed.
- A page that scrolls inside an inner element still does not scroll. That is not new and not solved here.
