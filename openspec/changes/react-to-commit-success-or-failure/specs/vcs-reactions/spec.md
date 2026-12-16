## ADDED Requirements

### Requirement: Reaction to a failed or cancelled IDE commit
The buddy SHALL play the Commit failed reaction in a project when a commit started from that project's IDE commit flow (commit tool window or commit dialog) does not complete: it ends with at least one error, for example when a Git hook or Git itself rejects it, or it is cancelled. A successful commit SHALL NOT trigger it and SHALL keep playing the Committed reaction. Commits made outside the IDE, such as from a terminal, SHALL NOT trigger it.

#### Scenario: Commit from the IDE fails
- **WHEN** the commit handler created for a project reports a failed check-in with one or more errors
- **THEN** that project's buddy starts the Commit failed reaction and does not start the Committed reaction

#### Scenario: Commit is cancelled
- **WHEN** the commit handler reports a failed check-in with an empty error list
- **THEN** that project's buddy starts the same Commit failed reaction and does not start the Committed reaction

#### Scenario: Commit from the IDE succeeds
- **WHEN** the commit handler reports a successful check-in
- **THEN** that project's buddy starts the Committed reaction and does not start the Commit failed reaction

#### Scenario: A handler that never checks in
- **WHEN** a commit handler is created but reports neither a successful nor a failed check-in
- **THEN** no reaction starts

### Requirement: Commit success and failure look different
The Commit failed reaction SHALL have its own animation of at least two frames. Its frames SHALL be different from the Committed reaction's frames, from every other reaction, from every mood and from the tap frames. Every skin SHALL ship every Commit failed frame.

#### Scenario: Failure frames are distinct
- **WHEN** the frame names of the Commit failed reaction are listed
- **THEN** there are at least two, and none of them is a frame of another reaction, a mood frame or a tap frame

#### Scenario: Every skin ships the failure frames
- **WHEN** the frame resources of each skin are checked
- **THEN** every skin has a resource for every Commit failed frame

### Requirement: Commit failed behaves like the other reactions
The Commit failed reaction SHALL follow the same rules as the other reactions: it overrides the mood and typing frames while it plays, ends after its play time, replaces a reaction that is still playing, does nothing while the buddy is hidden, never takes focus and touches Swing only on the UI thread.

#### Scenario: Failure replaces a playing reaction
- **WHEN** the Commit failed reaction starts while another reaction is still playing
- **THEN** the shown frames are the Commit failed reaction's frames and the other reaction does not resume afterwards

#### Scenario: Buddy is hidden
- **WHEN** a commit from the IDE fails while the buddy is hidden
- **THEN** no reaction is started or queued, and nothing plays when the buddy is shown again
