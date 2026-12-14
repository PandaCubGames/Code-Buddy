## ADDED Requirements

### Requirement: Typing speed is measured in words per minute
The plugin SHALL measure typing speed per project window as gross words per minute: the number of counted keystrokes in the last 10 seconds, divided by 5, scaled to one minute. Typed characters, backspace, delete, enter and tab SHALL count as keystrokes. Paste SHALL NOT count toward speed.

#### Scenario: Steady typing
- **WHEN** 50 keystrokes are recorded within the last 10 seconds
- **THEN** the measured speed is 60 words per minute

#### Scenario: Old keystrokes drop out
- **WHEN** keystrokes were recorded more than 10 seconds ago and none since
- **THEN** the measured speed is 0 words per minute

#### Scenario: Paste does not raise the speed
- **WHEN** the user pastes text
- **THEN** the buddy taps but the measured speed does not change

### Requirement: Skins may ship optional speed frames
A skin MAY ship frames named `<N>_wpm.svg`, where `N` is a positive whole number of words per minute, in its folder under `resources/buddy/<skin>/`. The plugin SHALL find a skin's speed frames from these file names without any other registration. Files whose names do not match that pattern SHALL be ignored. Speed frames SHALL NOT be required: a skin without them is valid.

#### Scenario: Speed frames are found by name
- **WHEN** a skin folder contains `10_wpm.svg` and `15_wpm.svg`
- **THEN** that skin's speed thresholds are 10 and 15, in ascending order

#### Scenario: Skin without speed frames
- **WHEN** a skin folder contains no `<N>_wpm.svg` file
- **THEN** that skin's speed thresholds are empty and the skin still passes the required-frames check

### Requirement: The buddy plays the speed frame the user has reached
While the buddy is tapping, it SHALL show the speed frame with the highest threshold that is less than or equal to the current speed. When the current speed is below the lowest threshold, or the skin has no speed frames, it SHALL alternate `tap1` and `tap2` as before. When tapping stops, the mood frame SHALL return as before.

#### Scenario: Between two thresholds
- **WHEN** the skin has speed frames 10 and 15 and the current speed is 12 words per minute
- **THEN** the frame shown is `10_wpm`

#### Scenario: At or above the top threshold
- **WHEN** the skin has speed frames 10 and 15 and the current speed is 15 or more words per minute
- **THEN** the frame shown is `15_wpm`

#### Scenario: Below every threshold
- **WHEN** the skin has speed frames 10 and 15 and the current speed is 9 words per minute
- **THEN** no speed frame is chosen and the buddy alternates `tap1` and `tap2`

#### Scenario: Skin with no speed frames
- **WHEN** the skin has no speed frames and the user types at any speed
- **THEN** no speed frame is chosen and the buddy alternates `tap1` and `tap2`
