## 1. Component Contract and State

- [x] 1.1 Define the marker value contract and component props/events: normalized `{ x, y }` points, editable/readonly modes, and confirm/cancel behavior.
- [x] 1.2 Add marker draft state, input normalization, boundary clamping, precision handling, and reset behavior when the image or `fileId` changes.

## 2. Marker Rendering and Interaction

- [x] 2.1 Create the reusable `ImageMarkerEditor.vue` overlay with an image layer, marker layer, sequential labels, empty/loading states, and responsive sizing.
- [x] 2.2 Implement click-to-add, pointer drag, single-point deletion, clear-all confirmation, and ordered coordinate emission.
- [x] 2.3 Implement readonly rendering and cancel/confirm controls without mutating the parent value before confirmation.
- [x] 2.4 Handle image content bounds correctly when the preview uses contain-style scaling, and release object URLs on image changes and unmount.

## 3. ImageUpload Integration

- [x] 3.1 Add optional marker props/events to `ImageUpload.vue` and mount the editor only when marker functionality is enabled.
- [x] 3.2 Preserve existing upload, remove, authenticated Blob preview, and readonly behavior for consumers that do not pass marker props.
- [x] 3.3 Expose the component contract to at least one frontend consumer or fixture so the parent receives the ordered coordinate array.

## 4. Verification

- [x] 4.1 Verify adding, dragging, deleting, clearing, confirming, and cancelling points at multiple preview sizes.
- [x] 4.2 Verify readonly mode, invalid/empty coordinates, image load failure, and image switching behavior.
- [x] 4.3 Verify existing requirement and event screenshot workflows remain unchanged when marker mode is disabled.
- [x] 4.4 Run the track-admin lint/build checks available in the repository and record the result.
