# FAQ

## Is this just KernelSU with a skin?

Functionally yes, and that is deliberate. The kernel interface, `ksud` contract, module format and
App Profile semantics are upstream KernelSU's. The manager application is rebuilt on COUI. If you
want the upstream UI, use upstream KernelSU; if you want this UI with the same root behaviour, use
XenonSU.

## Why is there no "grant root?" popup?

Because the kernel decides, not a userspace daemon. On Magisk a request reaches a process that can
draw a dialog; on KernelSU the `su` call is checked against an allowlist inside the kernel itself,
so there is no point in the path where a dialog could appear. You add an app to the list in the
manager and it has root from then on. See [Superuser](/guide/superuser).

## Does it work with modules written for KernelSU?

Yes. A module is a ZIP with `module.prop` and scripts; nothing about that changes.

## Will an OTA break it?

A system update replaces `init_boot`, so root is lost until you re-patch. XenonSU can install to
the inactive slot after an OTA — that is what **Install to unused slot (after OTA)** does.

## Why does the home card say "Not installed"?

The kernel does not report a manager that matches it. Either the patched image is not the one you
booted, or the kernel and manager UAPI versions differ. Check:

```bash
adb shell getprop ro.boot.slot_suffix
```

## Does it work with SukiSU kernels?

Only if the kernel reports a compatible manager. SukiSU keeps a dynamic-manager allowlist in
`/data/adb/ksu/.dynamic_managers`; a kernel without it never sets the manager flag, so the manager
correctly shows the not-installed state.

## Is there telemetry?

No. The only network calls are the update check (to this project's GitHub releases) and anything a
module does on its own.
