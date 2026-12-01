# Veylora Mobile — independent all-in-one hub plan

## Product direction

Veylora Mobile is an independent, touch-first Android utility and media hub. It is not a phone-sized copy of Veylora TV and remains useful when no television is paired or switched on. It is a normal Android app and must not replace the Android Home screen or intercept the system Home button.

The mobile project has its own repository, Kotlin/Compose application, application ID, Gradle configuration, CI workflow, roadmap and release lifecycle. The TV project does not contain or build this app.

## Product principles

- Clean, legible screens with restrained colour, consistent spacing and minimal clutter.
- Useful local-first features that work without a TV connection.
- Clear loading, empty, offline, permission-denied and error states.
- Explicit permissions; no silent clipboard reads, arbitrary file access or inspection of other apps.
- Pairing and transfer must use authenticated, encrypted transport with revocable device identity.
- TV screen viewing requires explicit capture consent; DRM-protected or secure surfaces may be unavailable.
- Effects are non-destructive and stackable, with independently adjustable controls.
- Third-party code, shaders and artwork require verified licences, attribution, version records and compatibility checks.

## Main sections

1. **Home** — configurable shortcuts, recent transfers, last-used tools and connection status.
2. **TV Remote** — authenticated pairing, touch controls, D-pad, OK, Back, Home, volume, mute, playback and text input.
3. **TV View** — optional TV screen viewing after TV-side capture consent, with visible quality/latency and stop controls.
4. **Files & Transfer** — explicit file/folder selection, phone↔TV transfers, progress, queue, cancel/retry and integrity checks.
5. **Effects Studio** — image/video preview with an ordered stack, independent controls, presets and export.
6. **Media & Library** — local media tools, metadata, subtitle organisation and saved items; no claim to provide streaming content.
7. **Utilities** — QR tools, notes, share hub, clipboard/text tools, device/network diagnostics and storage information.
8. **Power tools** — batch rename/copy/move, archive handling, image resize/compression, PDF merge/split, scanning/OCR, hashing and duplicate review.

## Effects Studio

Effect groups:
- CRT: scanlines, phosphor mask, curvature, bloom, vignette, barrel distortion, RGB convergence and flicker.
- VHS/analogue: tape noise, tracking errors, chroma bleed, colour drift, head-switching noise and time-base wobble.
- Film: grain, gate weave, dust, scratches, halation, fade and projector flicker.
- Glitch/digital: RGB split, pixel sorting, block corruption, datamosh-style transitions and pixelation.
- Colour/lens: monochrome, sepia, bleach bypass, saturation, contrast, hue, posterise, chromatic aberration and fisheye.
- Display: aspect ratio, crop, stretch, sharpness and simulated display profiles.

The stack model should support ordering, drag reorder, per-effect bypass, duplicate/remove/reset, independent sliders/toggles/numeric/colour controls, intensity/opacity, before/after, solo preview, undo/redo, autosave and named presets. Blend modes and masks can be added where the rendering pipeline supports them. Keyframes are a later enhancement.

Use AndroidX Media3 where appropriate and original GPU shaders for bespoke effects. Keep preview and export behaviour aligned. Mark unsupported inputs honestly: DRM-protected playback, external players and arbitrary third-party apps cannot be assumed to expose frames to Veylora.

## TV connection architecture

The TV needs its own receiver before remote commands, file transfer or screen viewing can work. Design one shared authenticated transport for in-app remote, widget, transfer and TV-view features, but keep its implementation and lifecycle independent in each repository.

Pair using QR or a short-lived PIN with explicit confirmation on both devices. Authenticate each session, encrypt traffic, restrict commands and file operations to paired devices, expire/revoke pairings and avoid open unauthenticated LAN endpoints. TV capture requires explicit consent and may be limited by Android TV firmware, background execution and DRM restrictions.

## Delivery phases

### Phase 1 — Independent mobile foundation
- [x] Native Compose dashboard and touch-first navigation.
- [x] Catalogue and saved-media list as one part of the app rather than the entire product.
- [x] Offline autosaving scratchpad.
- [ ] Settings, accessibility foundations and consistent empty/offline/error states.
- [x] Useful standalone phone utilities that work without a TV (text cleanup, QR generation and photo effects).

### Phase 2 — Everyday utilities
- [x] Local text cleanup: trim edges, normalise whitespace, change case, remove blank lines, copy and share results.
- [x] Share text through Android Sharesheet and generate QR codes offline with ZXing.
- [ ] Device/network diagnostics, file metadata and safe storage overview.
- Any clipboard integration must respect Android version and user action; never silently read clipboard content.

### Phase 3 — Effects Studio
- [x] Image import through Android Photo Picker and live preview.
- [x] Non-destructive still-image colour looks: monochrome, sepia, warm, cool and invert, with adjustable strength and reset.
- [x] Export an edited copy to Pictures/Veylora on Android 10+; original is never overwritten.
- [ ] Effect catalogue schema, metadata and third-party licence register.
- [ ] Ordered effect stack with per-effect controls, bypass, reorder, duplicate/remove and reset.
- [ ] CRT, VHS, film, glitch and colour effects using original shaders or correctly licensed dependencies.
- [ ] Before/after, undo/redo, autosave and saved presets.
- Video workflows after image pipeline validation; camera input only where supported.

### Phase 4 — Pairing and remote
- TV receiver discovery and QR/PIN pairing with explicit confirmation.
- Authenticated encrypted command transport and revocation.
- Touch remote with clear connected/disconnected states.
- Resizable Android home-screen widget using the same transport.

### Phase 5 — File transfer
- Explicit phone file picker and paired-TV destination picker.
- Phone-to-TV and TV-to-phone transfer queue, progress, cancel and retry.
- Integrity checks, conflict handling, transfer history and interruption recovery.
- Never silently overwrite or delete.

### Phase 6 — TV View and advanced tools
- TV-side screen capture consent and receiver.
- Optional adaptive-quality stream with latency, quality and stop controls.
- Respect DRM-protected surfaces and capture cancellation.
- Add prioritised power tools: archive support, batch file actions, image resize, PDF operations, document scan/OCR, media metadata and subtitle tools.

### Phase 7 — Device testing and refinement
- Test on the target Android phone, including Galaxy A15.
- Test fresh install, upgrade, process recreation, offline use, intermittent Wi-Fi, low storage and revoked permissions.
- Test accessibility, touch targets, large text, display scaling, portrait/landscape and reduced motion.
- Benchmark effect stacks for heat, battery, memory, preview frame rate and export consistency.
- Verify transfer integrity, pairing expiry/revocation and TV capture stop behaviour.
- Keep CI-tested, phone-tested, TV-tested and not-yet-tested status distinct.
- Resolve crashes, data loss, insecure transport and inaccessible controls before marking milestones complete.

Phase 7 is the authorised development endpoint. Final signing, publication and installation of release builds are separate work and are not included.

## Current implementation status

Implemented: independent Compose dashboard, catalogue search/filtering, saved-media list, offline autosaving scratchpad, local text cleanup, offline QR generation/text sharing and a first still-image Effects Studio with five colour looks, adjustable strength and non-destructive gallery export (Android 10+). Phase 3 is in progress. The remote, pairing, receiver, file transfer, TV screen viewing, layered effect stack, video effects, widget, QR image export and remaining power tools are not yet implemented. A screen mock-up is not considered a working feature.
