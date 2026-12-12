# RyzikChat · Material Design 3

The interface prioritizes conversations and keeps the same four destinations in the
same order: chats, contacts, profile, settings. “Написать” is the single main action
on the chat list; its menu offers direct messages, groups and channels.

## Layout and components

- Android uses `NavigationBar` on compact windows and `NavigationRail` from 600dp.
- Desktop retains a conversation list and detail pane from 900dp; narrower windows
  show one pane and Back returns to the list. The navigation rail fits alongside the
  list in the expanded layout.
- Web uses the same navigation destinations, with a rail beside the list from 900px.
- Chat filters use `FilterChip`; search uses a filled `TextField`; row menus, archive
  gestures, stories, typing, delivery state and creation actions remain connected to
  the existing repository.
- Settings use section headings and continuous rows rather than a grid of cards.
  Profile actions use tonal surfaces and grouped content. Forms retain labeled
  outlined fields and bound their width on larger windows.

## Theme and accessibility

`MaterialTokens.kt` defines neutral surface roles separately from personalized
primary/secondary/tertiary colors. `material.js` applies the corresponding roles to
the web UI. Light and dark themes have explicit foreground/background pairs;
personalized action/container text is checked against a 4.5:1 contrast target.
AMOLED mode remains an explicit user choice.

Typography uses the platform sans-serif family, normal body weight and a quieter
title/label hierarchy. Shape tokens distinguish inputs, list selections and larger
containers. Shadows are reserved for overlapping actions and overlays.

Compose uses Material controls for ripple, focus, selection semantics and touch
targets. Web navigation exposes `aria-current`; filters expose `aria-pressed`;
search has an accessible name, and clickable rows accept Enter/Space. Web respects
reduced motion. No new decorative transitions are added to Compose.

Liquid Glass remains optional for conversation controls. Settings remain opaque.
Existing wallpaper, appearance and accessibility preferences are preserved.

## Validation

Builds and device-independent checks run in GitHub Actions only. Android executes
unit tests and builds the signed APK. Desktop builds Windows/Linux packages. The
web workflow checks module syntax and exercises actual UI modules in Chromium with
isolated fixture data, generating light/dark screenshots at breakpoint boundaries.
Those browser fixtures never connect to the production server or modify accounts.
Manual Android screen-reader, large-text and on-device keyboard/IME review is still
required; a successful compilation alone does not establish visual accessibility.
