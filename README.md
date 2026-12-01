# EasyEnchant (Fabric 1.21.4)
Klawisz K -> okno: wpisz nazwę enchantu, wybierz poziom, mod pokaże ile półek z książkami potrzeba.

## Budowanie .jar
1. Zainstaluj JDK 21 i Gradle 8.12+ (albo skopiuj folder `gradle/` + `gradlew` z https://github.com/FabricMC/fabric-example-mod, gałąź 1.21.4).
2. W folderze projektu: `gradle build` (lub `./gradlew build`)
3. Gotowy plik: `build/libs/EasyEnchant-1.0.0.jar` -> wrzuć do `mods/` (wymaga Fabric Loader + Fabric API 1.21.4).
