A small accessibility program for voicemeeter users to balance hearing on the A1 output bus without affecting signal sent to other programs. Written in java.

It uses the left and right channels on the Bus EQ section so for this to work the [EQ] button must be enabled in the master section, feel free to turn off any filters.

Currently everything is hardcoded, but functionality can be easily changed in the code.

### Keybinds
- ALT + CONTROL (or ALT GR) + LEFT ARROW: Step left 0.5db
- ALT + CONTROL (or ALT GR) + RIGHT ARROW: Step Right 0.5db
- ALT + CONTROL (or ALT GR) + UP ARROW: Reset both channels to 0db

It featues an on screen overlay toast that shows the balance when a hotkey is pressed. Hotkeys should not cause annoyances with other programs as they are intercepted by windows.

### Libraries
- [JintelliType](https://github.com/melloware/jintellitype) Used for windows hotkeys
- [Voicemeeter-JNA-Interface](https://github.com/mattco98/Voicemeeter-JNA-Interface) For Voicemeeter api
