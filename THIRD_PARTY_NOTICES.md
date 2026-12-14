# Third-party notices

Oculus itself is licensed under the LGPL-3.0 (see `LICENSE`). It includes or bundles the following third-party
components.

## Vendored source code (in `src/main/java`)

| Component | Location | License |
|---|---|---|
| JOML (Java OpenGL Math Library), (c) 2018-2021 JOML | `net/coderbot/iris/vendored/joml` | MIT. The full license text is in the header of every source file in that directory. |
| Ithaka digraph library, (c) 2012 Odysseus Software GmbH | `de/odysseus/ithaka` | Apache License 2.0. The notice is in the header of every source file in that directory. |
| stareval expression parser by Kroppeb | `kroppeb/stareval` | The source files carry no license header. Check the upstream project's terms before redistributing separately. |

## Libraries bundled into the jar at build time (see `build.gradle`, shaded and relocated)

| Component | Version | License (per the upstream project) |
|---|---|---|
| ANTLR 4 runtime | 4.10.1 | BSD 3-Clause |
| glsl-transformer (`io.github.douira`) | 1.0.1 | See the upstream project |
| jcpp (`org.anarres:jcpp`) | 1.4.14 | Apache License 2.0 |
| SLF4J API / SLF4J NOP | 1.7.12 | MIT |

The license identifiers above are stated from the upstream projects' published licenses and were not re-verified
against the artifacts at build time. If you redistribute Oculus, confirm them against the exact versions you ship.
