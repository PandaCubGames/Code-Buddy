## ADDED Requirements

### Requirement: Reviewing mood and frame
The plugin SHALL have a `REVIEWING` mood whose frame is `reviewing`, and every skin SHALL ship a `reviewing.svg` frame.

#### Scenario: Every skin ships the reviewing frame
- **WHEN** the frames of every skin in `BuddySkin.entries` are listed
- **THEN** each skin has a resource at `/buddy/<skin>/reviewing.svg`

#### Scenario: Reviewing mood uses the reviewing frame
- **WHEN** `BuddyMood.REVIEWING.frame` is read
- **THEN** it is `"reviewing"`

### Requirement: Review tool window visible means reviewing
The plugin SHALL treat a project as under review while the GitHub `Pull Requests` tool window or the GitLab `Merge Requests` tool window of that project is visible.

#### Scenario: Pull Requests tool window shown
- **WHEN** the visible tool window ids of a project contain `Pull Requests`
- **THEN** the review detector reports that a review is open

#### Scenario: Merge Requests tool window shown
- **WHEN** the visible tool window ids of a project contain `Merge Requests`
- **THEN** the review detector reports that a review is open

#### Scenario: Other tool windows only
- **WHEN** the visible tool window ids of a project are `Project`, `Commit` and `Terminal`
- **THEN** the review detector reports that no review is open

### Requirement: Selected review file means reviewing
The plugin SHALL treat a project as under review while any selected editor tab of that project shows a file whose file system protocol is `ghpr` (GitHub pull request) or `gitlabmr` (GitLab merge request), even if the review tool window is hidden.

#### Scenario: Pull request diff selected
- **WHEN** no review tool window is visible and a selected file has protocol `ghpr`
- **THEN** the review detector reports that a review is open

#### Scenario: Merge request file selected
- **WHEN** no review tool window is visible and a selected file has protocol `gitlabmr`
- **THEN** the review detector reports that a review is open

#### Scenario: Ordinary source file selected
- **WHEN** no review tool window is visible and every selected file has protocol `file`
- **THEN** the review detector reports that no review is open

### Requirement: Leaving the review ends the reaction
The plugin SHALL leave the reviewing mood as soon as no review tool window is visible and no review file is selected.

#### Scenario: Review tool window hidden
- **WHEN** a review was open only because `Pull Requests` was visible, and the tool window becomes hidden
- **THEN** the mood service no longer reports `REVIEWING`

#### Scenario: Review file closed
- **WHEN** a review was open only because a `ghpr` file was selected, and that file is closed or another ordinary file is selected
- **THEN** the mood service no longer reports `REVIEWING`

### Requirement: Mood priority
The mood service SHALL rank moods from most to least urgent as `PAUSED`, `DEBUGGING`, `REVIEWING`, `RUNNING`, `IDLE`, and report the most urgent one that applies. Typing SHALL keep briefly overriding any mood with the tap frames, as it does today.

#### Scenario: Review with an app running
- **WHEN** a review is open and a run process is active
- **THEN** the mood is `REVIEWING`

#### Scenario: Review while debugging
- **WHEN** a review is open and a debug session is active but not paused
- **THEN** the mood is `DEBUGGING`

#### Scenario: Review while paused on a breakpoint
- **WHEN** a review is open and a debug session is paused
- **THEN** the mood is `PAUSED`

#### Scenario: Review alone
- **WHEN** a review is open and nothing else is happening
- **THEN** the mood is `REVIEWING`

### Requirement: Works without the GitHub and GitLab plugins
The plugin SHALL load and keep its other reactions working in an IDE where the GitHub plugin, the GitLab plugin or both are missing or disabled, and SHALL NOT reference any class from those plugins.

#### Scenario: No review plugins present
- **WHEN** neither review tool window id is ever visible and no `ghpr` or `gitlabmr` file is ever selected
- **THEN** the mood service never reports `REVIEWING` and the other moods behave as before

#### Scenario: Plugin descriptor has no hard dependency on review plugins
- **WHEN** `META-INF/plugin.xml` is read
- **THEN** it has no `<depends>` entry for `org.jetbrains.plugins.github` or `org.jetbrains.plugins.gitlab`
