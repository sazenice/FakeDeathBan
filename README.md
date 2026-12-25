# FakeDeathBan 
A plugin for ***Scripted*** SMP minecraft servers, like *Unstable SMP*.
___
~~Ban players when they die~~
**Let players spectate the whole battle**

Most players would usually get **banned**/**kicked** off the server when they die, which would usually make players **lose engagement** and possibly even **leave the server entirely**.
### That's why I made this plugin.
It is designed to allow players to **watch fights*, *events,** **battles** and **wars** between factions when killed, **without** the need to leave the server **at all**
It also has an added benefit of slightly **lowering the server load**, because players are not constantly/frequently joining and leaving the server.
It is also very **easy to use** and **easy to set up** - it usually takes a minute or two based on your preferences.
The plugin is **HIGHLY** customizable. You can change the contents of the language files and it will get applied.
The plugin might seem *complex* at first, but once you get the hang of it, it will be **as smooth as butter**.
I highly recommend using this plugin instead of the normal ones, because this plugin is open source.


And don't worry, players **cannot** move around freely when deathbanned without a specific permission.

![Github](https://img.shields.io/badge/Github-FakeDeathBan-blue?logo=github&style=for-the-badge)
![GitHub Release](https://img.shields.io/github/v/release/sazenice/FakeDeathBan?logo=github&style=for-the-badge)
![Discord](https://img.shields.io/discord/1523434697479159818?style=for-the-badge&link=https%3A%2F%2Fdiscord.gg%2F3vdnb32grP)


![Versions](https://img.shields.io/badge/Supports_versions-1.21.11,_26.x-green?style=for-the-badge)

![Modrinth Downloads](https://img.shields.io/modrinth/dt/B1Mm1LDN?style=for-the-badge)


![Spigot](https://img.shields.io/badge/Available_for-Spigot-yellow?logo=spigotmc&style=for-the-badge)
![PaperMC](https://img.shields.io/badge/Available_for-PaperMC-white?logo=data:image/svg%2bxml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCA1MTIgNTEyIiBkYXRhLXNlbGZoc3Q9InBhcGVybWMtcGFwZXIiPjxwYXRoIGQ9Im00MzIuNSA1MTJoLTM1M0MzNS42IDUxMiAwIDQ3Ni40IDAgNDMyLjV2LTM1M0MwIDM1LjYgMzUuNiAwIDc5LjUgMGgzNTMuMUM0NzYuNCAwIDUxMiAzNS42IDUxMiA3OS41djM1My4xYzAgNDMuOC0zNS42IDc5LjQtNzkuNSA3OS40IiBmaWxsPSIjMjEyOTM3Ii8+PHBhdGggZD0ibTM4MS44IDE0MC42LTM2IDIxNS45Yy0uOCA0LjMtNC41IDcuNC04LjkgNy41LTEuMiAwLTIuMy0uMy0zLjQtLjdsLTYzLjctMjYtMzQgNDEuNWMtMS43IDIuMS00LjIgMy4zLTYuOSAzLjItMS4xIDAtMi4xLS4yLTMuMS0uNmE4LjkgOC45IDAgMDEtNS45LTguNHYtNDlsMTIxLjYtMTQ5LTE1MC4yIDEzMC01NS41LTIyLjhjLTMuMi0xLjMtNS40LTQuMy01LjYtNy43czEuNi02LjYgNC41LTguM2wyMzMuOS0xMzQuOWMxLjQtLjggMi45LTEuMyA0LjUtMS4zIDQuOSAwIDkgNCA5IDguOS0uMi42LS4yIDEuMi0uMyAxLjciIGZpbGw9IiNmZmYiLz48L3N2Zz4=&style=for-the-badge)
![Purpur](https://img.shields.io/badge/Available_for-Purpur-purple?logo=data:image/svg%2bxml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCAxMDAgMTAwIj4KIDxkZWZzPgogIDxsaW5lYXJHcmFkaWVudCBpZD0iZyIgeDE9IjAiIHkxPSIwIiB4Mj0iMTAwIiB5Mj0iMTAwIiBncmFkaWVudFVuaXRzPSJ1c2VyU3BhY2VPblVzZSI+CiAgIDxzdG9wIG9mZnNldD0iMTUlIiBzdG9wLWNvbG9yPSIjMjViOGZmIi8+CiAgIDxzdG9wIG9mZnNldD0iODUlIiBzdG9wLWNvbG9yPSIjZmEwMmZmIi8+CiAgPC9saW5lYXJHcmFkaWVudD4KIDwvZGVmcz4KIDxnIGZpbGw9Im5vbmUiIHN0cm9rZT0idXJsKCNnKSIgc3Ryb2tlLWxpbmVqb2luPSJyb3VuZCIgc3Ryb2tlLXdpZHRoPSIxLjgiPgogIDxwYXRoIGQ9Ik03Mi4wOSAxMy44Nkw1My4xOCAyNC44bDE4LjkzIDEwLjkyIDE4LjkxLTEwLjk0eiIvPgogIDxwYXRoIGQ9Ik00OS44NyAxLjA1TDMwLjk1IDExLjk5IDQ5Ljg4IDIyLjkgNjguOCAxMS45N3oiLz4KICA8cGF0aCBkPSJNMjcuNjcgMTMuODlMOC43NSAyNC44MmwxOC45MyAxMC45MiAxOC45MS0xMC45M3oiLz4KICA8cGF0aCBkPSJNNDkuODkgMjYuN0wzMC45NyAzNy42NCA0OS45IDQ4LjU1bDE4LjkyLTEwLjkzeiIvPgogIDxwYXRoIGQ9Ik03LjExIDI3LjY3bC4wMSAyMS44NiAxOC45MyAxMC45MS0uMDEtMjEuODV6Ii8+CiAgPHBhdGggZD0iTTI5LjMzIDQwLjQ5bC4wMSAyMS44NSAxOC45MyAxMC45Mi0uMDEtMjEuODV6Ii8+CiAgPHBhdGggZD0iTTcuMTIgNTMuMzJsLjAxIDIxLjg1IDE4LjkzIDEwLjkxLS4wMS0yMS44NXoiLz4KICA8cGF0aCBkPSJNMjkuMzQgNjYuMTRsLjAxIDIxLjg1TDQ4LjI4IDk4LjlsLS4wMS0yMS44NXoiLz4KICA8cGF0aCBkPSJNNTEuNTcgOTguOWwxOC45Mi0xMC45My0uMDEtMjEuODUtMTguOTIgMTAuOTN6Ii8+CiAgPHBhdGggZD0iTTczLjc4IDg2LjA2TDkyLjcgNzUuMTNsLS4wMi0yMS44NS0xOC45MSAxMC45M3oiLz4KICA8cGF0aCBkPSJNNzMuNzYgNjAuNDFsMTguOTItMTAuOTMtLjAxLTIxLjg1LTE4LjkyIDEwLjkzeiIvPgogIDxwYXRoIGQ9Ik01MS41NSA1MS40bC4wMSAyMS44NSAxOC45MS0xMC45My0uMDEtMjEuODV6Ii8+CiA8L2c+Cjwvc3ZnPg==&style=for-the-badge)
![Bukkit](https://img.shields.io/badge/Available_for-Bukkit-orange?logo=data:image/svg%2Bxml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCAyOTIgMzE5IiBzdHlsZT0iZmlsbC1ydWxlOmV2ZW5vZGQ7Y2xpcC1ydWxlOmV2ZW5vZGQ7c3Ryb2tlLWxpbmVjYXA6cm91bmQ7c3Ryb2tlLWxpbmVqb2luOnJvdW5kOyIgc3Ryb2tlPSJjdXJyZW50Q29sb3IiPjxnIHRyYW5zZm9ybT0ibWF0cml4KDEsMCwwLDEsMCwtNSkiPjxwYXRoIGQ9Ik0xMiwxMDkuNUwxMiwxNTVMMzQuNSwyMjRMNTcuNSwyMjRMNTcuNSwyNzFMODEsMjk0TDE2MCwyOTRMMTYwLDE3MkwyNTkuMDg3LDE3MkwyNjUsMTU1TDI2NSwxMDkuNU0xMiwxMDkuNUwxMiw2NEwzNC41LDY0TDM0LjUsNDFMODEsMTdMMTk1LjUsMTdMMjQxLDQxTDI0MSw2NEwyNjUsNjRMMjY1LDEwOS41TTEyLDEwOS41TDgxLDEwOS41TDgxLDEzMkwxOTUuNSwxMzJMMTk1LjUsMTA5LjVMMjY1LDEwOS41TTI2NC4wODcsMjA0TDI2NC4wODcsMjQ0TTIwNy41LDI3MkwyMDcuNSwzMTJNMjUwLDI3MkwyNTAsMzEyTDI4MCwzMTJMMjgwLDI3MkwyNTAsMjcyWk0xOTIuNSwyMDRMMTkyLjUsMjQ0TDIyMi41LDI0NEwyMjIuNSwyMDRMMTkyLjUsMjA0WiIgc3R5bGU9ImZpbGw6bm9uZTtmaWxsLXJ1bGU6bm9uemVybztzdHJva2Utd2lkdGg6MjRweDsiLz48L2c+PC9zdmc+&style=for-the-badge)

# Features
Management GUI -- manage players

Banlist -- see which people are deathbanned

Spectator customization -- spectators can change who they are spectating

Languages -- Customize the plugin language (en_us, cs_cz, sk_sk)

Sounds -- Change death and revive sound or disable them
