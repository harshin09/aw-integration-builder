# aw-integration-builder

Claude Code skills for building Atomicwork third-party integrations end-to-end — from API research to frontend wiring across all 4 repos.

## Skills

| Skill | Description | Target Repo |
|-------|-------------|-------------|
| `aw-build-integration` | Orchestrator — runs all phases sequentially with review gates | All |
| `aw-research-integration` | Phase 1: Research target API, auth methods, endpoints | None (output only) |
| `aw-new-integration` | Phase 2: Scaffold TPS integration (proxy, client, migrations) | TPS |
| `aw-add-integration-action` | Phase 3: Add actions (API operations) to the integration | TPS |
| `aw-esd-integration-wiring` | Phase 4: Wire integration into ESD backend | ESD |
| `aw-we-integration-wiring` | Phase 5: Wire integration into Workflow Engine | Workflow Engine |
| `aw-fe-integration-wiring` | Phase 6: Wire integration into ESD Frontend | ESD Frontend |

## Usage

### 1. Clone this repo

```bash
git clone https://github.com/harshin09/aw-integration-builder.git
cd aw-integration-builder
```

### 2. Run Claude Code

```bash
claude
```

### 3. Use the orchestrator skill

```
/aw-build-integration Linear getTeams,createIssue,getIssue
```

Or run individual phases:

```
/aw-research-integration Zoom createMeeting,getMeeting
/aw-new-integration Zoom
/aw-add-integration-action Zoom createMeeting
/aw-esd-integration-wiring Zoom
/aw-we-integration-wiring Zoom
/aw-fe-integration-wiring Zoom
```

## Note

These skills contain templates, patterns, and references specific to the Atomicwork TPS and ESD codebases. They are designed to be used alongside those repos for actual implementation — this repo is for **reviewing, testing, and distributing** the skills.
