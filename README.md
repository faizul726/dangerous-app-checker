# Dangerous App Checker

An Android app you can use to find apps that has/requests sensitive permissions. It was made for raising awareness about a specific type of scamming operation ongoing in Bangladesh. But people from other countries can use it too.


> [!WARNING]
> This app only helps you find suspicious apps. It is NOT a true determiner of security and may not be able to detect all apps reliably.  
> So, please practice basic online safety and make sure to check other things on your device as well.

> [!NOTE]
> The screenshot here is not from the final app. I made the checks lenient during development so I can demonstrate all 3 safety colors.
> 
> Currently the app will mark any app installed from Google Play as green regardless of what permissions it requests. For apps from other sources it will be marked as red if app has accessibility or device admin permission granted. Anything else will be marked as yellow.
> 
> Main functionality is inside [Functions.kt](app/src/main/java/dev/faizul726/dangerousappchecker/Functions.kt) 

## Download
Check [releases](https://github.com/faizul726/dangerous-app-checker/releases/latest) for APK file. App is signed by my own private signature.


![Thumbnail](hero.png)

## Usage
1. Install the app
2. Check for suspicious apps or explore around. Tools are added to open Accessibility, Device Admin and Display over other apps settings for finding other apps.
3. You can check for known fake update screens and tips from app menu

### How the scam works (unconfirmed)
I am yet to see how the scam works for myself. From social media posts and other gathered up information I guess the scam works like this:

1. User installs bad app
2. App asks/forces user to grant sensitive permission including `Accessibility` and `Display over other apps`
3. App starts running in background waiting for user to open targetted banking apps
4. App shows a fake PIN/password screen in foreground
5. User unknowingly enters correct PIN
6. App matches with old PIN/password entries to confirm that the current one is correct
7. When credentials are confirmed, it either by its own or with remote access from hacker shows the fake system update screen and abuses accessibility access underneath to emulate inputs to transfer funds to a hardcoded address or hacker's desired address.

`UPDATE_PACKAGES_WITHOUT_USER_ACTION` or `ENFORCE_UPDATE_OWNERSHIP` permission from Android 12+ may also be abused to install actual malware from bootstrapper. Which this app also filters.

From my observation, most victims have a live IP/TV/streaming app installed from sketchy source

### Required permissions and why
`QUERY_ALL_PACKAGES`: Necessary on Android 11+ to list apps  
`REQUEST_DELETE_PACKAGES`: Necessary to request app uninstall in modern Android versions


### AI Usage Disclosure
AI was used for prototype and research. Most of the app is hand written except most of [Functions.kt](app/src/main/java/dev/faizul726/dangerousappchecker/Functions.kt). No coding agent was ever granted access to full code repository.  

Model used: GPT-6 Luna provided by [Duck.ai](https://duck.ai)


### License
I just made this app for helping people. I don't care about ownership.  
[MIT](LICENSE)


**References:**
- How to list apps with accessibility permission: https://stackoverflow.com/questions/74335297/android-list-of-apps-which-are-having-accessibility-permissions
- How to list all apps: https://stackoverflow.com/questions/76210209/how-to-list-all-android-apps-packages
- How to show app icons: 
  - https://stackoverflow.com/questions/68330199/how-to-display-installed-app-icon-in-jetpack-compose
  - https://stackoverflow.com/questions/66718644/how-get-list-of-apps-icons-and-names-in-kotlin-to-recyclerview
- Request app uninstall: https://stackoverflow.com/questions/55757181/is-there-any-particular-way-to-get-the-system-uninstall-popup-appears-listener-i
- App install time: https://stackoverflow.com/questions/5311644/get-application-installed-date-on-android
- Format date: https://stackoverflow.com/questions/57402045/how-to-format-in-kotlin-date-in-string-or-timestamp-to-my-preferred-format
