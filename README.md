# Moumou Gardien — Android starter project

- App: Moumou Gardien
- Package: `dz.chu.constantine.moumougardien`
- Institution: CHU Hakim Ibn Badis, Constantine
- Firebase project configuration: `moumou-gardien-ae2a2`

## First prototype features
- 50 guards, 5 groups, maximum 10 guards per group.
- One group takes each 24-hour shift; the same group returns after 96 hours.
- Ten positions: 3 main gate, 2 emergency, scanner, cardiology, maternity, Ibn Sina, corridor.
- Each group rotates one position per duty turn; all ten posts are covered over ten turns.
- Two 15-day leave periods per guard per calendar year can be recorded. An absent guard's post is shown vacant.
- Arabic-first interface, editable guard names and groups, duty schedule, local PIN gate, backup/restore.

## Build the APK with GitHub Actions
1. Upload the contents of this folder to the existing GitHub repository (keep the `.github/workflows` folder).
2. Open the repository's **Actions** tab and run **Build Moumou Gardien APK**, or push to the `main`/`master` branch.
3. When the workflow finishes, open the run and download the artifact named `Moumou-Gardien-debug-apk`.
4. Extract the downloaded ZIP and install `app-debug.apk` on the Android phone.

## Important limitations of this prototype
- Data is stored only on the current phone. Firebase configuration is included, but cloud authentication, synchronization, and administrator-managed user accounts are not implemented yet.
- The PIN is a basic local access gate, not secure multi-user authorization. Change the default PIN `1234` in Settings immediately.
- The current interface is Arabic. French language switching remains to be added.
- Sample guard names are placeholders. Set the actual first duty date and starting group in Settings before relying on the schedule.
- This is a first functional prototype; test the rotation and leave calendar before using it for official staffing.
