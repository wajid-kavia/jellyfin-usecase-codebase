[CodeWiki](../index.md) / [Features](index.md)

# Authentication and Server Selection (AREA-AUTH)

| ID | Feature | Capabilities | Evidence |
|---|---|---|---|
| FEAT-AUTH-SERVER | Server selection and add | Pick a stored server; add a server by address; connection help dialog | `SelectServerFragment`, `ServerAddFragment`, `ConnectHelpAlertFragment`, `ServerAddViewModel` |
| FEAT-AUTH-LOGIN | User login | Credentials login; Quick Connect login; user selection cards | `UserLoginCredentialsFragment`, `UserLoginQuickConnectFragment`, `UserLoginFragment`, `QuickConnectState` |
| FEAT-AUTH-SESSION | Session restore | Restore the last session at process start; reuse the last server; bounce to startup when unauthenticated | `SessionInitializer`, `StartupActivity`, `MainActivity.validateAuthentication` |
| FEAT-AUTH-MANAGE | Account management in settings | Auto sign-in, sort accounts, per-server and per-user screens | `ui/settings/screen/authentication/*` |
| FEAT-AUTH-DEEPLINK | Deep links and search entry | Open an item or search from launcher or system search | `StartupActivity.openNextActivity` |
