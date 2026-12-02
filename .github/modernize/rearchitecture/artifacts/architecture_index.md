# Architecture Index

## Implementation Guide

This index is not the full contract. Do not implement from this file alone; follow the artifact paths below.

### Global artifacts

- `unit_graph.yaml`
  - Who reads: all workers.
  - Use for: Activity boundaries, navigation edges, source anchors, and shared resource references.
  - How to consume: locate the assigned unit and follow its entry point and dependency edges.
- `wire_contracts.yaml`
  - Who reads: workers changing outward interfaces.
  - Use for: external API and integration contracts. It is currently empty because none were found.
- `shared_modules.yaml`
  - Who reads: workers touching common UI resources.
  - Use for: shared style-resource inventory.
  - How to consume: filter `modules` by `used_by_units` containing the assigned unit.
- `cross_unit_state.yaml`
  - Who reads: workers changing Activity navigation/state.
  - Use for: Intent extras passed between screens, including the language-key mismatch.
  - How to consume: filter flows where `writer.unit` or `reader.unit` matches the assigned unit.
- `project-structure.md` and `tech-stack.md`
  - Who reads: all workers.
  - Use for: module/layer layout and existing build/runtime dependencies.
- No `migration_boundary.yaml` is produced: the request was repository analysis, not a migration or rewrite.
- No `seams.yaml` is produced: no partial migration cut was declared or needed for this analysis.

### Unit: `authentication`

- External trigger: launcher Activity (`AuthentificationActivity`).
- Read `units/authentication/behavior.yaml` for validation, navigation, and completion behavior.
- Read `units/authentication/bindings.yaml` for manifest and layout wiring.
- Read `units/authentication/unit_decomposition.yaml` for advisory split candidates only.
- Relevant global rows: `wire_contracts.yaml` for unit `authentication`; `shared_modules.yaml` rows whose `used_by_units` includes it; `cross_unit_state.yaml` flows touching it.
- Before DONE report: artifacts read, preserved user-visible branches, unresolved contracts, and verification evidence.

### Unit: `language-selection`

- External trigger: in-app screen (`ChoixLangueActivity`).
- Read `units/language-selection/behavior.yaml`, `bindings.yaml`, and `unit_decomposition.yaml`.
- Relevant global rows: `wire_contracts.yaml` for `language-selection`; shared modules where `used_by_units` includes it; cross-unit state where it writes or reads state.
- Before DONE report: artifacts read, language selection behavior preserved, extra-key issue addressed or explicitly deferred, and verification evidence.

### Unit: `level-selection`

- External trigger: intended in-app screen; source exists, but manifest declaration is missing.
- Read `units/level-selection/behavior.yaml`, `bindings.yaml`, and `unit_decomposition.yaml`.
- Relevant global rows: shared modules where `used_by_units` includes it; cross-unit state where it writes or reads state.
- Before DONE report: artifacts read, registration and incoming language contract status, preserved level branches, and verification evidence.

### Unit: `learning-hub`

- External trigger: intended in-app screen; source exists, but manifest declaration is missing.
- Read `units/learning-hub/behavior.yaml`, `bindings.yaml`, and `unit_decomposition.yaml`.
- Relevant global rows: shared modules where `used_by_units` includes it; cross-unit state where it writes or reads state.
- Before DONE report: artifacts read, missing destinations status, preserved hub actions, and verification evidence.

## Analysis boundaries

`MainActivity` is an unreferenced starter screen, not an active unit. The missing lesson/exercise/quiz/dictionary/progression Activities are mentioned only as unresolved references from the learning hub; they are not represented as units because no corresponding source files exist.
