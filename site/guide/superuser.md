# Superuser

There is no authorization prompt, and that is not an omission — it is the architecture.

## Why nothing pops up

On Magisk, a root request reaches a userspace daemon, and that daemon shows the dialog. KernelSU
moves the decision into the kernel: when an app calls `su`, the kernel itself checks the allowlist.
On the list, it proceeds; off the list, it is refused.

There is no middleman, so there is nowhere to draw a dialog. The manager does not take part in the
decision. It does two things:

- write an app into the allowlist when you decide it should have root;
- let you read and change that list at any time.

## Granting and revoking

On the superuser page, add an app from the top-right action and it has root immediately. Long-press
an entry, or open it, to remove it. The change goes straight into the kernel — no reboot, and no
second confirmation.

## App Profiles

Each app can carry a profile that changes what root means for it:

| Setting | Effect |
| :--- | :--- |
| Root | whether `su` succeeds at all |
| Mount modules | whether the app sees module files |
| Unmount modules | hide module mounts from this app |
| SU log | whether its `su` calls are logged |

This is why you do not have to choose between rooting everything and rooting nothing: give a
banking app a clean view of the filesystem while your own tools keep root. Most root-detecting apps
look for two things — the `su` binary, and a modified mount table. Both can be turned off per app.

## Templates

A profile template applies the same settings to a group of apps, so you do not repeat four toggles
for every entry.

## The list

The superuser page groups apps by whether root is granted, not granted, or configured. The search
field filters by name; the grid button in the top bar opens the hidden-apps list. Hidden apps stay
out of the main list while keeping their grant intact.

## Why this is the safer design

The decision happens in kernel space, so there is no long-lived userspace prompt service to attack.
An app also cannot talk its way to root by forging a dialog, stealing focus or simulating a tap — it
is either on the kernel's list or it is not.
