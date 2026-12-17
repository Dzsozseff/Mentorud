# Mentőrúd

Testreszabható mentőrúd plugin Paper szerverekhez (`1.21.8` alapokon, Maven + Java 25 támogatással). Megvédi a játékos tárgyait és XP-jét halálkor, az üzeneteket, hangokat és részecskéket pedig újraéledés után jeleníti meg, valamint támogatja a név alapú offline ajándékozást is.

## Telepítés és fordítás
- Fordítás Maven-nel: `mvn clean package` --> Létrehozza a `.jar` fájlt a `target/` mappában.
- Másold a `.jar` fájlt a szerver `plugins/` mappájába, majd indítsd újra a szervert.

## Parancsok
- `/mento` --> Saját magadnak ad 1 Mentőrudat.
- `/mento number <szám>` --> Saját magadnak ad megadott mennyiségű Mentőrudat.
- `/mento give <játékosnév>` --> Megadott játékosnak ad 1 Mentőrudat (offline játékos esetén név alapján elmenti a következő belépésig).
- `/mento give <játékosnév> number <szám>` --> Megadott játékosnak ad megadott mennyiségű Mentőrudat (online vagy offline név alapján).
- `/mento <egyedi_név> <egyedi_lore>` --> Egyedi nevet és lore-t ad a kiadott Mentőrúdnak.
- `/mento reload` --> Újratölti a `config.yml` fájlt.

## `pending-gifts.yml`
- Itt tárolja a plugin játékosnév alapján azokat a Mentőrudakat, amelyeket offline játékosnak adtak.
- Belépéskor a játékos megkapja a tárgyakat, kiírja neki a `messages.received` üzenetet (`{amount}` behelyettesítve), és törli a már átadott bejegyzést.

## Jogosultságok
- `mentorud.getrod` --> Mentőrúd lekérése saját részre, mennyiség (`number`) és egyedi név/lore használata.
- `mentorud.give` --> Mentőrúd adása más játékosoknak a `/mento give` paranccsal (online és offline játékosoknak is).
- `mentorud.reload` --> A `config.yml` újratöltése.

## `config.yml` beállítások
- `saverod_item` --> A Mentőrúd alapanyagát (`Material`) állítja be.
- `item.name` --> A Mentőrúd alapértelmezett nevét állítja be.
- `item.lore` --> A Mentőrúd alapértelmezett lore-ját állítja be.
- `item.glow` --> Be- vagy kikapcsolja a csillogás (glow) effektet.
- `item.custom_model_data` --> Beállítja a `CustomModelData` értéket resource packekhez.
- `settings.consume_on_death` --> Megadja, hogy elhasználódjon-e 1 Mentőrúd halálkor.
- `settings.keep_inventory` --> Megtartja-e a játékos tárgyait halálkor.
- `settings.keep_xp` --> Megtartja-e a játékos szintjét és XP-jét halálkor.
- `settings.max_give_amount` --> Beállítja a parancssal kiadható maximális mennyiséget / csomagméretet.
- `effects.sound` --> Az újraéledés után lejátszott hangot, hangerőt és hangmagasságot állítja be.
- `effects.particles` --> Az újraéledés után megjelenő részecskét és mennyiséget állítja be.
- `messages.prefix` --> A plugin üzeneteinek előtagját állítja be.
- `messages.savemessage` --> Az újraéledés után elküldött mentési chatüzenetet állítja be.
- `messages.actionbar` --> Az újraéledés után megjelenő actionbar üzenetet állítja be.
- `messages.title` --> Az újraéledés után megjelenő title és subtitle üzeneteket állítja be.
- `messages.received` --> A Mentőrúd átvételekor (és offline ajándék belépéskori kézbesítésekor) megjelenő üzenetet állítja be (`{amount}` helyőrzővel).
- `messages.reload` --> Sikeres újratöltéskor megjelenő üzenetet állítja be.
- `messages.no_permission` --> Jogosultság hiányakor megjelenő üzenetet állítja be.
- `messages.player_only` --> Csak játékos által használható parancsnál megjelenő üzenetet állítja be.
