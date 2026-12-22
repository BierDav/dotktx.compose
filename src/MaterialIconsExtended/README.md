# Material icons extended: the subset Quay uses

`org.jetbrains.compose.material:material-icons-extended:1.7.3` is ~11,000 generated files (one per icon and style).
This project compiles only the icons Quay (`BierDav/quay`, `client/`) imports that are not in
material-icons-core, copied unchanged from `material-icons-extended-1.7.3-sources.jar` (commonMain).

Regenerate the list with:

```sh
grep -rhoE 'import androidx\.compose\.material\.icons\.[a-z.]+\.[A-Za-z0-9_]+' --include='*.kt' client | sort -u
```

then copy each file that is not in ../MaterialIconsCore from the sources JAR. Note: the JAR contains
names that differ only in case (`Addchart.kt`/`AddChart.kt`); extract it on a case-sensitive file system.

Icons (31):

- automirrored.rounded.VolumeUp
- outlined.ThumbDown
- rounded.Airplay
- rounded.Autorenew
- rounded.Bookmark
- rounded.BookmarkBorder
- rounded.BrightnessHigh
- rounded.Cast
- rounded.CastConnected
- rounded.ClosedCaption
- rounded.CloudUpload
- rounded.DeleteOutline
- rounded.Devices
- rounded.Download
- rounded.DownloadDone
- rounded.ErrorOutline
- rounded.FastForward
- rounded.FastRewind
- rounded.Fullscreen
- rounded.FullscreenExit
- rounded.HourglassTop
- rounded.Language
- rounded.LaptopMac
- rounded.Movie
- rounded.Pause
- rounded.PhoneAndroid
- rounded.PictureInPictureAlt
- rounded.RemoveDone
- rounded.Replay
- rounded.ThumbDown
- rounded.Tv
