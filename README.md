# Cooperari

A collaborative document editor in the spirit of Google Docs, built with Spring Boot and PostgreSQL.
The goal is real-time co-editing: several people typing in the same document, seeing each other's
changes as they happen, with concurrent edits merged instead of overwritten.

*Cooperari* is Latin for "to work together".

> **Status: early development.** Accounts, the dashboard, and creating and opening documents work.
> Saving document content, permissions and real-time editing are next. See [Roadmap](#roadmap).

## What works today

- **Accounts.** Sign up and log in. Passwords are hashed with BCrypt, and the logged-in user is kept
  in a server-side HTTP session.
- **Dashboard.** Greets you and lets you create a new document. Listing your documents is next.
- **Documents.** `POST /api/Documents` creates a document. `/Document/{id}` opens it in the editor
  page, which shows the formatting toolbar and breadcrumbs.
- **Data model.** Users, folders, documents and collaborators are mapped with JPA. Document content is
  a PostgreSQL `jsonb` column.

## Architecture

Parts marked *planned* aren't built yet.

```
┌──────────────────────────────────────┐
│ Browser, Thymeleaf pages             │
└──────────┬──────────────────┬────────┘
           │ HTTP             ┊ WebSocket (planned)
           ▼                  ▼
┌──────────────────────────────────────┐
│ Spring Boot 4, Java 21               │
│ controllers ─▶ services ─▶ repos     │
│ BCrypt auth, HTTP session            │
│ CRDT merge of edits (planned)        │
└──────────┬──────────────────┬────────┘
           │ JPA              ┊ (planned)
           ▼                  ▼
┌──────────────────┐ ┌─────────────────┐
│ PostgreSQL       │ │ Redis (planned) │
│ users, folders,  │ │ live state of   │
│ documents (jsonb)│ │ documents being │
│ collaborators    │ │ edited          │
└──────────────────┘ └─────────────────┘
```

### Data model

```
User ──< Folder ──< Document
  │                    │
  └──< Collaborator >──┘
        permission: VIEWER | EDITOR | OWNER
```

A `Collaborator` row joins a user to a document with a role. Ownership is per document rather than
per folder, so a document can be shared without sharing the folder it sits in.

### Code layout

```
src/main/java/.../cooperari/
  controller/   LoginController (forms), ViewController (pages), ApiController (JSON API)
  service/      UserService, DocumentService, FolderService
  repository/   Spring Data JPA repositories
  model/        User, Folder, Document, Collaborator, Permission
src/main/resources/
  templates/    login, dashboard, document (Thymeleaf)
  static/       CSS and images
```

## Design decisions

**Content as `jsonb`, not text.** A rich-text document is a tree of blocks with formatting, not a
string. Storing it as JSON keeps that structure. PostgreSQL's binary `jsonb` can be indexed and
queried, and CRDT metadata can later live in the same column.

**Redis for documents being edited.** While several people are typing, a document changes many times
a second. Writing every keystroke to PostgreSQL would be wasteful. The plan is to hold the live state
of open documents in Redis, which is fast and shared by every server instance, and write snapshots to
PostgreSQL periodically and when the last editor leaves.

**WebSockets for edits.** Edits have to reach the other editors in milliseconds, and the server has to
push them without being asked. A WebSocket per open document does both. Spring's WebSocket support is
already a dependency.

**CRDTs over operational transformation (leaning, not decided).** Both solve the same problem: two
people edit the same place at the same time, and everyone must end up with the same document.
- *Operational transformation* (what Google Docs uses) rewrites each incoming operation against the
  ones it raced with. It needs a central server to put operations in one order.
- *CRDTs* give every character a unique, ordered ID, so any two replicas that have seen the same edits
  converge, in any order, with no central ordering.

CRDTs fit better with several server instances sharing state through Redis, and with offline editing
later. The cost is extra metadata per character, which I want to measure before committing.

