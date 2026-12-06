# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Users
One person: the owner, on their own Samsung Galaxy S22 Ultra (One UI, Android 16). Sideloaded with adb, never published. They built it to stop themselves reaching for social media during work hours. They see the block screen in a weak moment, mid-reach, often many times a day.

## Product Purpose
Blocks Instagram, YouTube, X and LinkedIn (apps and their websites in the main browsers) every day 00:00–14:00, 15:00–21:30 and 23:30–24:00 (the late block runs on into the next morning). Success: the owner gets back to work instead of scrolling, and can't talk themselves out of the rule in the moment.

## Positioning
The rules live in the code, not in settings. There is no off switch, no snooze, no "5 more minutes". Changing anything means rebuilding on a PC. The app is a commitment device, not a usage tracker.

## Operating Context
- Block screen: appears over a blocked app or site, or over a Settings screen that would switch the blocker off ("Nice try."). One way out: back to the home screen.
- Status screen: opened rarely. Before setup it guides two steps (battery Unrestricted, then Accessibility on); afterwards it confirms protection is on and shows the schedule.
- Launcher icon on the home screen.

## Capabilities and Constraints
- Kotlin, Android Views built in code, no AndroidX or extra dependencies; minSdk 26, targetSdk 34.
- Single Accessibility Service; no other permissions.
- Rules (apps, domains, windows, headlines) are hard-coded in `Rules.kt`.
- Must stay fully reversible: Safe Mode and `adb uninstall` always work.

## Brand Commitments
- Name: "Social Blocker".
- Voice: direct, a bit stern. A coach who doesn't negotiate ("Close it. Get back to work."). Short sentences, no emoji, no guilt-tripping essays.
- Colour pinned by the owner: cream / beige / sepia ground with a red accent that suits it, on every screen and the icon.

## Product Principles
1. The rule is not up for discussion in the moment: no buttons that bend it.
2. One clear way out, always back to work (home screen), never back into the blocked app.
3. Say it in one line. The block screen is read in two seconds.
4. Never harm the phone: everything stays reversible.
