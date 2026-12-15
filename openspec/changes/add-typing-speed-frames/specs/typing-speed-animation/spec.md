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

### Requirement: Skins may ship optional speed steps
A skin MAY ship speed steps in its folder under `resources/buddy/<skin>/`. A speed step at `N` words per minute, where `N` is a positive whole number, SHALL be made of the frames `<N>_wpm_1.svg` and `<N>_wpm_2.svg`. The plugin SHALL find a skin's speed steps from these file names without any other registration. A step SHALL exist when at least one of its two files exists. Files whose names do not match that pattern, including `<N>_wpm.svg`, SHALL be ignored. Speed steps SHALL NOT be required: a skin without them is valid.

#### Scenario: Full pairs are found by name
- **WHEN** a skin folder contains `10_wpm_1.svg`, `10_wpm_2.svg`, `15_wpm_1.svg` and `15_wpm_2.svg`
- **THEN** that skin has speed steps 10 and 15, in ascending order, each with two frames

#### Scenario: A step with one file
- **WHEN** a skin folder contains `20_wpm_2.svg` but not `20_wpm_1.svg`
- **THEN** that skin has a speed step 20 with the single frame `20_wpm_2`

#### Scenario: Names outside the pattern are ignored
- **WHEN** a skin folder contains `10_wpm.svg`, `0_wpm_1.svg` and `fast_wpm_1.svg` only
- **THEN** that skin has no speed steps

#### Scenario: Skin without speed steps
- **WHEN** a skin folder contains no speed step files
- **THEN** that skin has no speed steps and still passes the required-frames check

### Requirement: The buddy plays the speed step the user has reached
While the buddy is tapping, it SHALL use the speed step with the highest `N` that is less than or equal to the current speed. When that step has two frames, it SHALL alternate them on each keystroke, as it alternates `tap1` and `tap2`. When that step has one frame, it SHALL show that frame on each keystroke. When the current speed is below the lowest step, or the skin has no speed steps, it SHALL alternate `tap1` and `tap2` as before. When tapping stops, the mood frame SHALL return as before.

#### Scenario: Between two steps
- **WHEN** the skin has full speed steps 10 and 15 and the current speed is 12 words per minute
- **THEN** the buddy alternates `10_wpm_1` and `10_wpm_2` while typing

#### Scenario: At or above the top step
- **WHEN** the skin has full speed steps 10 and 15 and the current speed is 15 or more words per minute
- **THEN** the buddy alternates `15_wpm_1` and `15_wpm_2` while typing

#### Scenario: Step with a single frame
- **WHEN** the reached step has only the frame `20_wpm_2`
- **THEN** the buddy shows `20_wpm_2` on every keystroke

#### Scenario: Below every step
- **WHEN** the skin has speed steps 10 and 15 and the current speed is 9 words per minute
- **THEN** no speed step is chosen and the buddy alternates `tap1` and `tap2`

#### Scenario: Skin with no speed steps
- **WHEN** the skin has no speed steps and the user types at any speed
- **THEN** the buddy alternates `tap1` and `tap2`

#### Scenario: Typing stops
- **WHEN** the buddy is showing a speed frame and no keystroke arrives for the tap hold time
- **THEN** the buddy shows its mood frame again
