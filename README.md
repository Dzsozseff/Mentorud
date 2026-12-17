# Mentőrúd

Egy testreszabható mentőrúd plugin Paper szerverekhez (`1.21.8` elsődlegesen tesztelve, Maven + Java 25 alapokon).

## Telepítés és fordítás
- Fordítás Maven-nel: `mvn clean package`
- Másold a `target/` mappából elkészült `.jar` fájlt a szerver `plugins/` mappájába, majd indítsd újra a szervert.

## Parancsok
- `/mento` --> Mentőrudat ad.
- `/mento reload` --> Újratölti a `config.yml` fájlt.
- `/mento <egyedi_név> <egyedi_lore>` --> Egyedi nevet és lore-t ad a kiadott Mentőrúdnak.

## Jogosultságok
- `mentorud.getrod` --> Mentőrúd lekérése és egyedi név/lore beállítása.
- `mentorud.reload` --> A `config.yml` újratöltése.

## `config.yml` beállítások
- `saverod_item` --> A Mentőrúd alapanyagát (Material) állítja be.
- `item.name` --> A Mentőrúd alapértelmezett nevét állítja be.
- `item.lore` --> A Mentőrúd alapértelmezett lore-ját állítja be.
- `item.glow` --> Be- vagy kikapcsolja a varázslatos csillogás (glow) effektet.
- `item.custom_model_data` --> Beállítja a `CustomModelData` értéket resource packekhez.
- `settings.consume_on_death` --> Megadja, hogy elhasználódjon-e 1 Mentőrúd halálkor.
- `settings.keep_inventory` --> Megtartja-e a játékos tárgyait halálkor.
- `settings.keep_xp` --> Megtartja-e a játékos szintjét és XP-jét halálkor.
- `effects.sound` --> A mentéskor lejátszott hangot, hangerőt és hangmagasságot állítja be.
- `effects.particles` --> A mentéskor megjelenő részecskét és mennyiséget állítja be.
- `messages.prefix` --> A plugin üzeneteinek előtagját állítja be.
- `messages.savemessage` --> A halálkori mentési chatüzenetet állítja be.
- `messages.actionbar` --> A mentéskor megjelenő actionbar üzenetet állítja be.
- `messages.title` --> A mentéskor megjelenő title és subtitle üzeneteket állítja be.
