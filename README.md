# <img src="src/main/resources/META-INF/pluginIcon.svg" width="40" height="40" align="top" alt=""> Chronicle Services Diagram

An IntelliJ IDEA plugin that adds a **Diagram** tab to Chronicle Services `services.yaml` files, next to the usual **Text** tab at the bottom of the editor. The diagram shows the services and the queues they read and write, and you can edit the YAML from it.

![The Diagram tab: services.yaml on the left, the services and queues drawn top to bottom on the right, with a node's right-click menu open](docs/images/diagram.png)

## Features

- **YAML beside the diagram:** the Diagram tab is split, with the editable YAML on the left and the diagram on the right. Both show the same document, so a change on either side appears in the other right away. Selecting a node scrolls the YAML to its declaration. Drag the divider to resize; the position is remembered.
- **Diagram of services and queues:** services are boxes. Each queue is a labelled arrow from the service that writes it to the services that read it, and its tag shows the roll cycle and master. A queue with no writer or no reader is a small pill. The flow runs *Top to bottom* by default; a toolbar toggle switches it to *Left to right*, and the IDE remembers the choice. The layout keeps arrow crossings and long arrows to a minimum. Separate pipelines are drawn side by side instead of mixed together, and the picture doesn't depend on the order of services and queues in the YAML.
- **Input settings on the arrows:** an input written as `!InputCfg { input: md-in, startFromStrategy: END }` shows `startFromStrategy: END` beside the arrowhead where it enters the service. The input settings button (a sliders icon) in the toolbar shows or hides these settings (shown by default), and the IDE remembers the choice. Search finds them too.
- **Drag to arrange:** drag services, queue pills and queue tags, and their arrows follow. A dragged tag stays attached to the service that writes it, and the arrows run through it to the readers. Moved nodes keep their place through YAML edits and renames, and each layout and focus view keeps its own arrangement. *Reset layout* puts the current view back. Positions are kept until the file is closed.
- **Fills the space:** the diagram fits its area and re-fits when you maximize or resize the window or drag the divider. Panning or zooming yourself switches this off, and the view keeps its centre on resize. *Fit* switches it back on.
- **Rename from the diagram:** double-click a node. Renaming a queue updates its declaration and every service `inputs`, `output` and `snapshotQueue` that refers to it, as one undoable step. Make other changes in the YAML beside the diagram.
- **Search:** type in the search box (Ctrl+F) to highlight every node whose name, properties or builder settings match. Enter jumps to the next match and Shift+Enter to the previous one. Each jump zooms in on the match and shows its YAML. Esc clears the search.
- **Focus on part of a large diagram:** right-click a service or queue.
  - *Show Upstream & Downstream* keeps only what feeds it, all the way back, and what it feeds, all the way forward.
  - *Show Direct Connections* keeps only what is directly in and out. For a service, that's the queues it reads and the queue it writes. For a queue, it's the services that write and read it.
  - The toolbar shows what you're focused on. *Show All*, or Esc, brings everything back.
- **Choose what's shown:** *Show* in the toolbar opens a checklist of every service and queue, with *Show all* / *Hide all*. Type to find an item, as in IntelliJ's lists: matches are highlighted, Enter or Down moves to the next one, and Space ticks or unticks it. Untick an item, or right-click it in the diagram and choose *Hide*, to leave it out. The arrows of a hidden service go with it, and a queue it wrote is drawn as a pill. Hidden items are remembered per file, also after a restart, and they stay out of search and the focus views. The button shows how many items are hidden.
- **Problems are marked:** a queue that a service uses but the `queues` section doesn't declare is drawn dashed, and so is a `master` that isn't one of the replicate sets.
- **Go to the service's class:** Ctrl+click a service's `implClass` in the YAML (or press Ctrl+B on it), or right-click the service in the diagram and choose *Go to Class*, to open its Java or Kotlin class. The class can be in the project or in a library.
- **Export:** the export button in the toolbar copies the whole diagram to the clipboard as a PNG, or saves it as a PNG or an SVG, for design documents and wikis. The export leaves out the selection and search highlights.
- **Jump to the YAML:** click a node to scroll the YAML to its declaration, or Ctrl+click to also move the cursor there.

The tab appears for files named `service.yaml` or `services.yaml`, and for any `.yaml`/`.yml` file whose first 4 KB contain `!ChronicleServicesCfg`.

## Expected format

```yaml
!ChronicleServicesCfg {
  queues: {
    orders-in: {
      path: data/orders-in,
      builder: !SingleChronicleQueueBuilder { rollCycle: !RollCycles FAST_HOURLY, replicateSets: [ sg1, sg2 ], master: sg1 }
    },
    md-in: { path: data/md-in },
    trades-out: { path: data/trades-out }
  },
  services: {
    matchingEngine: { inputs: [ orders-in, !InputCfg { input: md-in, startFromStrategy: END } ], output: trades-out, implClass: com.acme.MatchingEngineImpl }
  }
}
```

An `inputs` entry is either a queue name or a mapping that names the queue in its `input` key, such as `!InputCfg { input: md-in }`. Both are drawn the same way, and renaming the queue updates both; the mapping's tag and other entries are left as they are. The other entries, such as `startFromStrategy: END`, are written beside the arrowhead where that input enters the service. The input settings button (a sliders icon) in the toolbar shows or hides them. An entry with no `input` key is reported above the diagram.

Block-style YAML works too. A full example is in [src/test/resources/samples/services.yaml](src/test/resources/samples/services.yaml).

## How it works

1. **Reading the file:** the plugin reads the YAML with IntelliJ's bundled YAML support and builds its own model of the queues, services and queue builders, keeping where each name and reference sits in the file.
2. **Drawing:** the model is sent to a single self-contained page (plain JavaScript and SVG, with no libraries and no network access) in the IDE's embedded browser. The page lays out the diagram so that arrows cross as little as possible.
3. **Editing:** an edit from the diagram, such as a rename, replaces exact ranges of the YAML text in the editor, as one undoable step. Comments, formatting and tags such as `!RollCycles` are kept. Typing in the YAML redraws the diagram.

### No Chronicle libraries

The plugin contains no Chronicle Software code and doesn't need any of its proprietary libraries, at build time or at run time. It works only with the text of the configuration file, so you don't need a Chronicle licence to use it. It doesn't run, start or connect to your services, and it works offline.

## Requirements

IntelliJ IDEA 2021.3 or newer, with the bundled YAML plugin and the embedded browser (JCEF). Since 2026.2 the browser is the "Web Browser (JCEF)" plugin.

## Building

Gradle must run on JDK 21 or newer. The plugin itself is compiled to Java 11 bytecode.

```bash
./gradlew buildPlugin    # plugin zip in build/distributions/
./gradlew test
./gradlew runIde         # sandbox IDE with the plugin installed
./gradlew verifyPlugin   # check compatibility with IDEA 2021.3 to 2026.2
```

## License

Free to use under the [MIT License](LICENSE). Copyright (c) 2026 Dushmantha Bandaranayake.

This is an independent project, not affiliated with or endorsed by Chronicle Software. Chronicle is a trademark of its owner.
