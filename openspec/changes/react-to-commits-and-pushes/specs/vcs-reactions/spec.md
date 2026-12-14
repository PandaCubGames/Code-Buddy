## ADDED Requirements

### Requirement: Reaction to a successful IDE commit
The buddy SHALL play the Committed reaction in a project when a commit started from that project's IDE commit flow (commit tool window or commit dialog) completes successfully. Commits made outside the IDE, such as from a terminal, SHALL NOT trigger it.

#### Scenario: Commit from the IDE succeeds
- **WHEN** the commit handler created for a project reports a successful check-in
- **THEN** that project's buddy starts the Committed reaction

#### Scenario: Commit is cancelled or fails
- **WHEN** the commit handler is created but the check-in is cancelled or reports a failure
- **THEN** the Committed reaction does not start

### Requirement: Reaction to a successful IDE push
The buddy SHALL play the Pushed reaction in a project when a push started from that project's IDE Git push flow sends at least one ref to the remote. A push result of `SUCCESS`, `NEW_BRANCH` or `FORCED` counts as sent. A result of `UP_TO_DATE`, `NOT_PUSHED`, `ERROR` or any `REJECTED_*` type SHALL NOT trigger it. Pushes made outside the IDE SHALL NOT trigger it.

#### Scenario: Push sends commits
- **WHEN** the Git push listener reports a completed push with result type `SUCCESS`, `NEW_BRANCH` or `FORCED` for a repository of an open project
- **THEN** that project's buddy starts the Pushed reaction

#### Scenario: Nothing was pushed
- **WHEN** the Git push listener reports a result type of `UP_TO_DATE`, `NOT_PUSHED`, `ERROR`, `REJECTED_NO_FF`, `REJECTED_STALE_INFO` or `REJECTED_OTHER`
- **THEN** no reaction starts

#### Scenario: Several repositories in one push
- **WHEN** one push operation reports a sent result for more than one repository of the same project
- **THEN** the Pushed reaction plays once and is not restarted for each repository within the same reaction

### Requirement: Each reaction has its own animation
Each reaction SHALL have its own animation of at least two frames, different from every other reaction and mood. Every skin SHALL ship every reaction frame.

#### Scenario: Frames are distinct per reaction
- **WHEN** the frame names of the Committed and Pushed reactions are listed
- **THEN** the two lists share no frame name with each other, with any mood frame or with the tap frames

#### Scenario: Every skin ships the reaction frames
- **WHEN** the frame resources of each skin are checked
- **THEN** every skin has a resource for every reaction frame

### Requirement: Reactions are temporary and override the current frame
While a reaction plays, the buddy SHALL show the reaction's frames instead of the mood frame and the typing frames. When the reaction ends, the buddy SHALL show the frame it would show without the reaction. A new reaction SHALL replace one that is still playing.

#### Scenario: Reaction overrides the mood and typing
- **WHEN** a reaction is playing while the mood is Running and the user is typing
- **THEN** the shown frame is one of the reaction's frames

#### Scenario: Reaction ends
- **WHEN** the reaction's play time has passed
- **THEN** the shown frame is the mood frame, or the tap frame if the user is still typing

#### Scenario: Push replaces a playing commit reaction
- **WHEN** the Pushed reaction starts while the Committed reaction is still playing
- **THEN** the shown frames are the Pushed reaction's frames and the Committed reaction does not resume afterwards

### Requirement: Reactions stay out of the way
Reactions SHALL NOT take focus, SHALL touch Swing components only on the UI thread, and SHALL do nothing while the buddy is hidden.

#### Scenario: Buddy is hidden
- **WHEN** a commit or push completes while the buddy is hidden
- **THEN** no reaction is started or queued, and nothing plays when the buddy is shown again

### Requirement: VCS and Git support are optional
The plugin SHALL keep `com.intellij.modules.platform` as its only required dependency. Commit detection SHALL be registered only through an optional dependency on `com.intellij.modules.vcs`, and push detection only through an optional dependency on `Git4Idea`, each in its own config file. Only public, non-internal IntelliJ Platform APIs SHALL be used.

#### Scenario: Descriptor declares optional dependencies
- **WHEN** the plugin descriptor `plugin.xml` is read
- **THEN** the only non-optional `<depends>` entry is `com.intellij.modules.platform`, and `com.intellij.modules.vcs` and `Git4Idea` are declared with `optional="true"` and a config file

#### Scenario: Commit and push extensions live in the optional config files
- **WHEN** the plugin's descriptor files are read
- **THEN** the `checkinHandlerFactory` extension appears only in the VCS config file and the `GitPushListener` listener appears only in the Git config file
