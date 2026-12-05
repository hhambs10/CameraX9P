# Changelog

## 0.23 beta

- Tapping the zoom ruler keeps the current magnification. Drag to zoom while retaining the selected focus area where supported. Switching physical lenses can still briefly restart autofocus.
- JPEG and video have independent, optional noise reduction controls. Both start at 0%. JPEG noise reduction leaves the DNG untouched, and video filtering runs during export.
- The Tracking video profile follows a selected subject and can reframe the saved video to keep it centered.
- The viewfinder gear opens **Color**, **LUT**, and **Preset** tabs. Save named presets and choose one to restore at startup, including its imported LUT.

The signed APK was installed over 0.22 and opened on the OPPO Find X9 Pro (CPH2791). See [validation results](docs/VALIDATION.md).

## 0.22 beta

- Cleaned up capture working files after export and added retries for failed gallery publication.
- Added size limits, cancellation, and a separate worker for LUT imports.
- Stopped video capture when the viewfinder leaves the foreground.
