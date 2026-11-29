# MAC-10 Attachments (Forge 1.21.1)

A MAC-10 item with a suppressor, extended magazine and drum magazine.

## Get the jar from GitHub (no setup on your PC)
1. Put this whole folder in a GitHub repo (see below) and push it to the `main` branch.
2. Open the repo's **Actions** tab -> the **Build mod jar** run (it starts by itself; or press **Run workflow**).
3. When it turns green, open the run and download **mac10-mod-jar** at the bottom (Artifacts). Unzip it -> `gunmod-1.0.0.jar`.
4. Drop that jar into the `mods` folder of a **Forge 1.21.1** install (needs Java 21).

To get a permanent download link instead: create a tag like `v1.0.0` and push it; the jar is attached to a Release.

## Uploading to GitHub
Easiest is **GitHub Desktop**: File -> Add local repository -> pick this folder -> Publish.
Or from a terminal inside this folder:
    git init -b main
    git add .
    git commit -m "MAC-10 mod"
    git remote add origin https://github.com/YOURNAME/YOURREPO.git
    git push -u origin main
If you use the website's drag-and-drop upload and `.github` does not show up (hidden folders are often skipped):
**Add file -> Create new file**, type `.github/workflows/build.yml` as the name, and paste in the contents of that file.

## Testing in game
    /give @s gunmod:mac10[custom_model_data=5]
mag + 3 if suppressed (mag: 0 standard, 1 extended, 2 drum). Gun in main hand + attachment item in off hand + right-click installs it; sneak + right-click with an empty off hand removes everything.

## Changing names
Mod id is `gunmod` (GunMod.java, mods.toml, the assets/gunmod folder, settings.gradle, build.gradle). Change all of them together.
