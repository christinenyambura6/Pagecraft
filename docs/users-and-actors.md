# Users and Actors — Pagecraft

## 1. Framework chosen: Use cases (including misuse cases)

I chose Use cases (including misuse cases) because it helps identify the different actors
interacting with Pagecraft, understand what each actor wants to accomplish,
and examine both normal interactions and potential misuse.

It also helps connect actors to their needs and the features that serve
those needs. This makes it easier to identify missing functionality and
features that may not have a clear purpose.

Pagecraft is intended to support collaborative workspaces. However, the
current implementation primarily supports individual workspace ownership.
This distinction is important when documenting existing capabilities and
future requirements.

## 2. Actor map

### Primary actors

| Actor | Need | Pagecraft response |
|---|---|---|
| Workspace owner | Organise personal and project content, control their workspace, and manage its pages. | Workspace creation, deletion, page management, search, and autosave are implemented. |
| Intended future collaborator | Contribute to shared work without needing to own the workspace. | Not supported yet; workspace sharing, invitations, and membership permissions remain future work. |
| Intended future viewer | Read shared information without accidentally changing it. | Not supported yet; read-only membership and viewer permissions remain future work. |

### Secondary actors

| Actor | Need | Pagecraft response |
|---|---|---|
| Application maintainer | Keep the application operational, investigate failures, and maintain access to the system. | Application configuration, error handling, database management, and automated tests provide some support. |
| Application operator / account administrator | Manage account access and respond to account-related problems. | Registration and authentication exist. A dedicated administration interface and account-management permissions have not been established. |

### Tertiary actors

| Actor | Need | Pagecraft response |
|---|---|---|
| People whose personal information appears in workspace pages | Have their information handled responsibly and not exposed to unintended audiences. | Page storage exists, but dedicated privacy, retention, and content-visibility controls need further review. |
| Former collaborators or project participants | Avoid having their contributions or personal information exposed after their involvement ends. | Collaboration and membership removal are not yet implemented. |

### Non-human actors

| Actor | Need / responsibility | Pagecraft response |
|---|---|---|
| PostgreSQL database | Persist application data reliably. | Stores user accounts, workspaces, and pages. |
| Flyway migration runner | Apply database schema changes consistently. | Database migrations are implemented. |
| Browser and session mechanism | Maintain the authenticated user's identity across requests. | Spring Security provides session-based authentication. Session security settings still need auditing. |
| CI workflow | Check that changes do not introduce regressions. | Automated verification through the CI workflow is configured. |

### Anti-users

| Actor | Goal or behaviour | Pagecraft response |
|---|---|---|
| Unauthenticated attacker | Access protected pages without signing in. | Protected routes require authentication. |
| Malicious registered user | Change workspace or page identifiers to access another user's content. | Ownership checks restrict access to resources belonging to the authenticated user. Integration tests cover cross-user access. |
| Malicious collaborator (future risk) | Exceed their assigned permissions or access content outside their membership. | Membership-based authorisation does not yet exist and will need to be designed before collaboration is introduced. |

## 3. Actor needs and feature mapping

| Actor | Need | Existing or proposed feature | Status |
|---|---|---|---|
| Workspace owner | Keep project information organised. | Workspace management | Implemented |
| Workspace owner | Create and maintain written content. | Page creation, editing, and deletion | Implemented |
| Workspace owner | Avoid losing recent changes. | Autosave | Implemented |
| Workspace owner | Find previously created information. | Page search | Implemented |
| Workspace owner | Keep private workspaces inaccessible to other users. | Authentication and ownership checks | Implemented |
| Workspace collaborator | Contribute to a shared project. | Invitations and workspace membership | Gap |
| Workspace viewer | Read shared information without modifying it. | Viewer role and read-only permissions | Gap |
| Application maintainer | Diagnose application failures. | Error handling and application logs | Partially supported; operational review needed |
| Application operator | Manage user access. | Account administration | Gap |
| Affected third party | Avoid unintended exposure of personal information. | Privacy and content-visibility controls | Needs review |
| Former collaborator | Have access handled appropriately after leaving a project. | Membership removal and access revocation | Gap |
| PostgreSQL | Store application information. | Database persistence | Implemented |
| Flyway | Keep the schema consistent. | Database migrations | Implemented |
| Browser and session mechanism | Preserve authenticated identity between requests. | Spring Security sessions | Implemented; security configuration needs review |
| CI workflow | Detect regressions. | Automated tests and CI | Configured |
| Unauthenticated attacker | Be prevented from accessing protected resources. | Authentication requirements | Implemented |
| Malicious registered user | Be prevented from accessing another user's resources. | Resource ownership checks | Implemented and integration-tested |

## 4. Gaps identified

The actor mapping identifies the following needs that are not fully
addressed by the current implementation:

1. Workspace invitations and membership management.
2. Shared workspace access.
3. Separate owner, collaborator, and viewer permissions.
4. Read-only access for viewers.
5. Permission checks for collaborative workspace resources.
6. Membership removal and access revocation.
7. Dedicated privacy and content-visibility controls.
8. Account administration capabilities.

These are product gaps, not necessarily defects in the existing implementation.
They represent capabilities that would be needed to support the intended
collaborative product.

## 5. Orphan analysis

An orphan is a feature that cannot be connected to an actor's need or to
another legitimate source of requirements.

The initial review connects the following existing features to their purposes:

| Feature | Actor or requirement source | Justification |
|---|---|---|
| Registration | Workspace owner | Allows people to establish accounts. |
| Login and BCrypt password hashing | Workspace owner; security requirements | Protects account access and credentials. |
| Workspace management | Workspace owner | Organises project information. |
| Page management | Workspace owner | Allows users to create and maintain content. |
| Autosave | Workspace owner | Reduces the risk of losing work. |
| Search | Workspace owner | Helps users retrieve information. |
| Ownership checks | Workspace owner; security requirements | Prevents access to another user's resources. |
| Global error handling | Technical and security requirements | Handles application errors consistently without exposing internal details. |
| Flyway migrations | Technical constraints | Keeps database schema changes controlled and repeatable. |
| Automated tests and CI | Quality and technical requirements | Detects regressions and verifies expected behaviour. |

No confirmed orphan features have been identified in this initial review.
A complete orphan assessment requires checking the full feature inventory
and tracing every feature to its original requirement or purpose.

## 6. Reflection questions

### Which framework did you choose and why?

I chose Use cases (including misuse cases) because it helps me reason about Pagecraft from
the perspective of the different actors interacting with the application.
It makes it easier to understand their goals, identify normal interactions,
consider misuse cases, and connect needs to application features.

### Which actors did it surface?

The mapping identified workspace owners, future collaborators and viewers,
application maintainers and operators, people affected by stored content,
supporting systems such as PostgreSQL and Flyway, the browser and session
mechanism, and malicious actors attempting unauthorised access.

It also showed that one person can occupy different actor positions.
For example, someone may own one workspace while collaborating in another.

### What is one thing it changed about how I am building the next project?

I will identify the actors and understand their needs before deciding which
features to implement. I will also consider access boundaries and misuse
cases early, rather than treating every authenticated person as having
the same permissions.

## 7. Scope and implementation distinction

This document distinguishes existing Pagecraft functionality from proposed
collaboration capabilities.

The current implementation supports individual accounts, authentication,
workspace ownership, page management, and cross-user access restrictions.

Workspace invitations, membership management, collaborative editing,
viewer permissions, and role-based workspace access remain future work.

The next engineering review should establish the access rules and audit
the existing authentication and session security before collaboration
is implemented.
