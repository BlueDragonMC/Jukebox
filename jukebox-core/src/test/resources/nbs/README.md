# NBS test fixtures

These files are real `.nbs` files produced by Note Block Studio/OpenNBS, or were generated from those files. They are used only by the parser test suite.

## From IoeCmcomc/NBSTool

- Source: https://github.com/IoeCmcomc/NBSTool
- Commit: `121d9b5d00120aed527ce2fc5eb4ec6d78fb9509`
- License: MIT (see `LICENSES/NBSTool-MIT.txt`)

| Fixture | Original path | Purpose |
| --- | --- | --- |
| `classic.nbs` | `test/nbs/classic.nbs` | Classic (version 0) format |
| `v5-layer-panning.nbs` | `test/nbs/layer_panning.nbs` | Modern v5 layer panning and multiline description |
| `v5-custom-instrument.nbs` | `test/nbs/custom_instrument.nbs` | Modern v5 custom instrument section |
| `v5-microtones.nbs` | `test/nbs/microtones_2.nbs` | Modern v5 note panning and signed fine pitch |
| `v6-na-na.nbs` | `test/nbs/Na_na_na_na_v6.nbs` | Modern v6, including the new trumpet instruments |

Only these test fixtures were copied. No source code from NBSTool is included.

## From OpenNBS/pynbs

- Source: https://github.com/OpenNBS/pynbs
- Commit: `bd39731f25c8b4d56ad8b50c25e978f82a5cea98`
- License: MIT (see `LICENSES/pynbs-MIT.txt`)

| Fixture | Original path | Purpose |
| --- | --- | --- |
| `v4-demo.nbs` | `examples/demo_song.nbs` | Modern v4 header, notes, and metadata |
| `v5-simple.nbs` | `tests/snapshots/song__create__new.nbs` | Small modern v5 file for stream tests |

## Generated compatibility fixtures

These files are based on the real `v4-demo.nbs` fixture above. The versioned demo files were generated with the pynbs writer, using pynbs' implementation of the older format versions rather than this project's parser.

| Fixture | Purpose |
| --- | --- |
| `v1-demo.nbs` | Modern v1: no stored song length, no layer panning, no per-note fields |
| `v2-demo.nbs` | Modern v2: adds layer panning |
| `v3-demo.nbs` | Modern v3: adds stored song length |

`v4-utf8-metadata.nbs` is `v4-demo.nbs` with its metadata strings rewritten as UTF-8, to verify non-ASCII name, author, and description decoding.

The demo song was chosen because it is already an MIT-licensed test fixture from the pynbs project. Do not treat these files as a general-purpose song library.
