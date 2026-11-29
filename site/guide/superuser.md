# Superuser

Nothing gets root until you allow it.

## Granting

The first time an app calls `su`, a prompt appears. Allow or deny; **remember** makes the choice
permanent. Every decision is recorded per UID, not per package name, so a cloned app is a separate
entry.

## App Profiles

Each app can carry a profile that changes what root means for it:

| Setting | Effect |
| :--- | :--- |
| Root | whether `su` succeeds at all |
| Mount modules | whether the app sees module files |
| `umount` modules | hide module mounts from this app |
| SU log | whether its `su` calls are logged |

Profiles are how you give a banking app a clean view of the filesystem while keeping root for your
own tools.

## Templates

A profile template applies the same settings to a group of apps, so you do not have to repeat four
toggles for every entry.

## The list

The superuser page groups apps by whether root is allowed, denied, or not yet asked. The search
field filters by name; the grid button in the top bar opens the hidden-apps list.
