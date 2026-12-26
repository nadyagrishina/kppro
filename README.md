# Dřevěnka – sklad pro malý e-shop

Semestrální projekt PPRO, ZS 2026/2027, zadání B.

[Technická dokumentace (PDF)](docs/Drevenka.pdf) · [Dokumentace ve Wordu](docs/Drevenka.docx) · [Příprava k obhajobě](docs/obhajoba.md)

Úvodní stránka zobrazuje stav jednotlivých produktů po skladech a doporučené
množství k doobjednání. Filtr „Pod minimem“ zobrazí jen chybějící zboží.
V záložce Produkty lze vyhledávat podle názvu nebo kódu, filtrovat podle
kategorie a přidávat i upravovat produkty. Každý produkt vyžaduje alespoň
jednu kategorii. Nové kategorie i změny jejich názvů se ukládají v záložce
Kategorie. Nový produkt má do prvního příjmu nulovou zásobu.

## Objednávky a obrat

V sekci Zákazníci lze zadat nebo upravit jméno a unikátní e-mail.
Používejte pouze syntetické údaje. Zákazníky nelze odstranit.

V sekci Objednávky vyberte zákazníka a položky. Po přijetí lze objednávku
označit jako zaplacenou a poté odeslanou. Před odesláním lze objednávku
stornovat. V historii pohybů je u každého výdeje číslo objednávky.

Pro ověření na čisté databázi objednejte 14 káč a 1 vláček pro ukázkového
zákazníka. Po zaplacení a odeslání bude v sekci Obrat za aktuální měsíc
celkem 2 685 Kč (1 642 Kč a 1 043 Kč).

## Skladové operace

V sekci Sklady lze zakládat a upravovat sklady. Změny stavu se zadávají
v sekci Sklady nebo Pohyby zásob. Každý pohyb vyžaduje důvod.

- Příjem přičte zadaný počet kusů.
- Přesun vyžaduje dva různé sklady a dostatek kusů ve zdrojovém skladu.
  Obě položky se ukládají v jedné transakci se společným identifikátorem.
- Při inventuře zadejte skutečný stav po přepočítání včetně případné nuly.
  Ukládá se pouze rozdíl proti evidovanému stavu.

Před čtením zůstatku aplikace zamkne řádek produktu pomocí `SELECT FOR UPDATE`.
Další operace nad stejným produktem počká na dokončení transakce.
V historii lze filtrovat podle skladu a hledat podle produktu, důvodu
nebo identifikátoru přesunu. Časy se zobrazují v pásmu Europe/Prague.

## Spuštění

1. Spusťte Docker Desktop s Docker Compose v2.
2. V kořeni projektu při prvním spuštění vytvořte soubor `.env` s proměnnou
   `DB_PASSWORD`. Na macOS nebo Linuxu lze použít následující příkaz.
   Existující soubor ponechte, heslo musí odpovídat uložené databázi.

   ```sh
   test -e .env || (umask 077 && echo "DB_PASSWORD=$(openssl rand -hex 32)" > .env)
   ```
3. Spusťte `docker compose up --build`. První sestavení vyžaduje internet.
4. Otevřete http://localhost:8080/ nebo http://localhost:8080/api/stock.
   Aplikace nevyžaduje přihlášení. PostgreSQL běží na localhost:5432,
   databáze i uživatel mají název kppro. Heslo je v místním souboru `.env`.
5. Příkaz `docker compose down` zastaví služby a zachová data ve svazku pgdata.

Pro vývoj v IDE spusťte `docker compose up -d db`, nastavte proměnnou prostředí
`DB_PASSWORD` podle souboru `.env` a spusťte třídu Main (JDK 23 nebo 25).

## Volitelná rozšířená ukázka

Nejdříve v kořeni projektu zastavte běžnou instanci, aby se uvolnily porty.
Použijte stejný soubor `.env`. Příznak `-p drevenka-demo` zajistí samostatný
svazek pro ukázkovou databázi. Na čisté databázi vznikne deset produktů,
šest kategorií, pět zákazníků a šest objednávek ve všech čtyřech stavech.
Dvě odeslané objednávky dávají v měsíci prvního spuštění obrat 4 415 Kč
(1 897 Kč + 2 518 Kč). Zbylé čtyři se do obratu nepočítají.
Při dalším spuštění se objednávky znovu nevytvoří.

```sh
docker compose down
docker compose -p drevenka-demo -f compose.yaml -f compose.demo.yaml up --build
```

Po ukončení přes Ctrl+C obnovte běžnou instanci.

```sh
docker compose -p drevenka-demo -f compose.yaml -f compose.demo.yaml down
docker compose up --build
```

## Architektura

Každá sekce má vlastní MVC controller. Formulář create-product.html slouží pro nový produkt i pro úpravy. Thymeleaf propojuje pole s ProductDto pomocí th:object a th:field. Stránky
v `src/main/resources/templates` se vykreslují na serveru. Skript ui.js
obsluhuje filtr a předběžnou cenu. Rozhraní JSON pod /api zůstává dostupné.
Obě rozhraní volají stejné služby. Balíček `service` obsahuje rozhraní.
Implementace v `service.impl` mají anotaci `@Service`. Spring je předá
controllerům přes konstruktor. Transakce řídí metody implementací pomocí `@Transactional`.

Balíček `dto` obsahuje přenosové objekty a vstupy formulářů, například `ProductDto` a `OrderRequest`.
V balíčku `entity` jsou JPA entity. Hibernate je mapuje na existující tabulky.
Všech osm repozitářů jsou rozhraní rozšiřující `JpaRepository`.
Spring Data JPA poskytuje základní operace a odvozuje dotazy z názvů metod.
Pro součty zásob a tržeb používáme `@Query`. Při výdeji zboží a změně stavu
objednávky se příslušná entita zamkne pomocí `@Lock` v transakci služby.
Flyway spravuje schéma, Hibernate při spuštění
ověří shodu pomocí `spring.jpa.hibernate.ddl-auto=validate`.
Při aktualizaci zachovejte původní databázový svazek a soubor .env.

## Datový model

Flyway při startu vytvoří schéma (V1) a ukázková data (V2). Migrace V3 přidá datum expedice, rozdělení tržeb a testovacího zákazníka.
Pohled `stock` sčítá pohyby pro každou kombinaci skladu a produktu.
Vazba M:N mezi produkty a kategoriemi vede přes product_categories,
mezi objednávkami a produkty přes order_items.

```mermaid
erDiagram
    products ||--o{ product_categories : belongs
    categories ||--o{ product_categories : groups
    customers ||--o{ orders : places
    orders ||--|{ order_items : contains
    products ||--o{ order_items : sold
    order_items ||--|{ order_revenue : splits
    categories ||--o{ order_revenue : receives
    order_items o|--o{ stock_movements : explains
    products ||--o{ stock_movements : changes
    warehouses ||--o{ stock_movements : records
```

## Rozhodnutí

1. Objednávku lze rozdělit mezi více skladů. Nejprve se čerpá ze skladu s nejvyšším stavem daného produktu. Každý výdej odkazuje na sklad i položku objednávky.
2. Zboží se odečte při přijetí objednávky, aby se neprodalo dvakrát. Storno vrátí kusy na původní sklady.
3. Aplikace nepovolí záporný stav. Inventura zaznamená rozdíl a důvod opravy, aby zůstala zachována historie.
4. Každá barevná varianta má vlastní SKU, protože její zásobu je nutné sledovat samostatně.
5. Zaplacenou objednávku nelze upravit. Před expedicí ji lze stornovat a vytvořit novou, aby zůstaly dohledatelné původní ceny.
6. Obrat se počítá podle měsíce expedice v pásmu Europe/Prague. Při přijetí se cena položky rozdělí rovnoměrně mezi tehdejší kategorie, aby se obrat nezapočítal vícekrát. Zbytek po zaokrouhlení připadne kategorii s nejnižším ID.

## Testy

Spusťte `mvn test` (JDK 23 nebo 25, Maven 3.9). StockServiceTest ověřuje
výpočet chybějících kusů. MainTest spustí všechny tři SQL skripty v H2 v režimu
PostgreSQL a přes MockMvc ověří osm stránek Thymeleaf, formuláře, stav zásob, změny katalogu a odmítnutí neplatných dat. SalesTest ověřuje unikátní e-mail, zamítnutí celé objednávky, storno a historické ceny a tržby.
ConcurrentOrderTest simuluje souběžné objednávky posledních čtyř kusů.
FormatUtilsTest kontroluje český formát cen a převod času do pásma Europe/Prague.
Výchozích 14 testů zahrnuje integrační testy s H2 bez Flyway.
Po startu s čistou databází PostgreSQL ověřte, že stránka ukazuje 18 káč
a 4 vláčky a doporučuje doobjednat 1 vláček.

### PostgreSQL a Flyway přes Testcontainers

Spusťte Docker Desktop. V kořeni projektu na hostitelském počítači spusťte
`mvn -Ppostgres test`. Pro samotný integrační test použijte
`mvn -Ppostgres -Dtest=PostgresIT test`. Při prvním spuštění je třeba stáhnout
závislosti a obraz postgres:17-alpine. Běžící aplikaci není nutné vypínat.

Testcontainers vytvoří dočasnou databázi oddělenou od svazku aplikace.
Spring Boot spustí Flyway. PostgresIT ověří úspěšné verze 1 až 3 v tabulce
flyway_schema_history, validaci migrací a nulový počet změn při opakovaném
spuštění. Poté dva požadavky soutěží o poslední čtyři vláčky. Uspět má jeden.
Při přidání nové migrace aktualizujte také očekávaný seznam verzí v testu.
