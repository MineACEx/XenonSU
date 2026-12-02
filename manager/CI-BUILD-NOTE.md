# CI build note

This file exists so a push that touches it also matches the `manager/**` path
filter in `.github/workflows/build-manager.yml`. The workflow does not run for a
push whose tree is identical to the previous one, which makes an empty commit
useless for re-triggering a build.

Build settings the runner needs and does not get from `gradle.properties`, which
is git-ignored because it carries the keystore on a workstation:

```
org.gradle.jvmargs=-Xmx6144m -XX:MaxMetaspaceSize=1536m
kotlin.daemon.jvmargs=-Xmx4096m
```

Without those, `:app:compileReleaseKotlin` dies with `OutOfMemoryError:
GC overhead limit exceeded` on the COUI + Compose graph.
