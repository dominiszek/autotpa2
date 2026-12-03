AutoTPA — Fabric 1.21.11

Wymagania:
- Java 21
- Gradle (lub wrapper Gradle)
- Minecraft 1.21.11 + Fabric Loader

Budowanie:
    gradle build

Gotowy plik JAR znajdziesz w:
    build/libs/autotpa-1.0.1.jar

Sterowanie:
- Klawisz 7 — otwiera listę graczy z pełnym netheritowym setem.
- /autotpa — włącza/wyłącza automatyczne akceptowanie próśb TPA.
- /autotpa only — przełącza tryb whitelisty.
- /autotpa add <nick> — dodaje gracza do whitelisty.
- /autotpa remove <nick> — usuwa gracza z whitelisty.
- /autotpa list — pokazuje whitelistę.

Uwaga: wykrywanie wiadomości TPA zależy od formatu komunikatów używanego przez serwer.
Mod wysyła komendy /tpaccept i /tpa po stronie klienta; serwer musi je obsługiwać.
