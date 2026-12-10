# Changelog

## 0.24 beta

- Tap SDR or HDR beside the flash to switch dynamic range. Photo and Video have independent settings, both defaulting to SDR. Save the choices in a preset to restore them at startup.
- Capture Ultra HDR JPEGs with a gain map at supported native 4:3 and 16:9 sizes.
- Record HDR video in Standard mode using HEVC Main 10, HLG and BT.2020 at supported resolutions and 30 or 60 fps.
- The viewfinder button shows the effective setting. Capture checks the JPEG gain map or video metadata and warns if HDR cannot be verified.

### Compatibility

The preview remains SDR. HDR availability depends on the camera, encoder and selected format. RAW, bracketing and custom photo crops do not support Ultra HDR. Monochrome, LUT export and additional denoising require SDR. Returning to compatible settings restores the HDR selection.

### Verification

Tested on OPPO Find X9 Pro with a 4096 × 3072 Ultra HDR JPEG, a standard SDR JPEG and HLG video including 4K at 30 and 60 fps. Android release build and lint passed, along with 46 core checks.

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
