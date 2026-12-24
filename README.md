# Dřevěnka – sklad pro malý e-shop

Semestrální projekt PPRO, ZS 2026/2027, zadání B.

Úvodní stránka zobrazuje stav jednotlivých produktů po skladech a doporučené
množství k doobjednání. Objednávky, úpravy skladu a měsíční výkazy jsou v plánu.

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

## Datový model

Flyway při startu vytvoří schéma (V1) a ukázková data (V2).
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
    order_items o|--o{ stock_movements : explains
    products ||--o{ stock_movements : changes
    warehouses ||--o{ stock_movements : records
```

## Rozhodnutí

Následující pravidla určují návrh pro další vývoj.

1. Objednávku lze rozdělit mezi více skladů. Každý výdej odkazuje na sklad i položku objednávky.
2. Zboží se odečte při přijetí objednávky, aby se neprodalo dvakrát. Storno vrátí kusy na původní sklady.
3. Záporný stav nebude povolen. Inventura zaznamená rozdíl a důvod opravy, aby zůstala zachována historie.
4. Každá barevná varianta má vlastní SKU, protože její zásobu je nutné sledovat samostatně.
5. Zaplacenou objednávku nelze upravit. Před expedicí ji lze stornovat a vytvořit novou, aby zůstaly dohledatelné původní ceny.

## Testy

Spusťte `mvn test` (JDK 23 nebo 25, Maven 3.9). StockServiceTest ověřuje
výpočet chybějících kusů. MainTest spustí oba SQL skripty v H2 v režimu
PostgreSQL a přes MockMvc ověří stránku a API. Tento test nepoužívá Flyway.
Po startu s čistou databází PostgreSQL ověřte, že stránka ukazuje 18 káč
a 4 vláčky a doporučuje doobjednat 1 vláček.
