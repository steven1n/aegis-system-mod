# GUI Department Rules

Read root `AGENTS.md`, `ARCHITECTURE.md`, `docs/specifications/gui.md`, and networking rules for every
screen action that sends a packet.

- GUI state is a client view/request surface, not server authority.
- Never bypass distance, permission, Tile mode, GUI capability, or value validation on the server.
- Do not expose unsupported weapon/device choices as if they work; escalate product behavior.
- Preserve GUI IDs and packet contracts unless an accepted ADR says otherwise.
- Restore the shared GUI framework through bounded production screens, not a speculative bulk port.
- Keep client-only classes behind client loading boundaries.
- A GUI package requires interaction/error-path tests and a runtime acceptance procedure.

Do not modify networking, persistence, weapon runtime, or shared track identity from a GUI package
unless those files are explicitly included and architect-approved.
