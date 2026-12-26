# Dřevěnka – příprava k obhajobě

## Ukázka na tři minuty

Pro běžnou databázi použij příklad z README. V rozšířené ukázce jsou objednávky jiné.

1. Na stránce Přehled ukaž, že 12 káč v Hradci a 6 v Třebechovicích tvoří společnou zásobu 18 kusů. Pokud už proběhl prodej, použij aktuální hodnoty.
2. V Produkty otevři káču. Ukaž dvě zaškrtnuté kategorie a tabulku `product_categories` ve V1. Vysvětli, proč položka objednávky ukládá vlastní cenu.
3. Na čisté databázi objednej 14 káč a 1 vláček, zaznamenej platbu a odeslání. Pokud už objednávka existuje, vyhledej ji. V Pohybech zásob ukaž výdeje 12 a 2 káč. V Obratu vyber měsíc expedice a vysvětli rozdělení 2 685 Kč.
4. Zkus objednat o jeden kus více, než zbývá. Předem řekni, co se stane. Ověř v Přehledu a v historii, že žádný výdej nepřibyl.
5. Otevři `SalesServiceImpl.accept` a ukaž pořadí zámků, kontrolu dostupnosti a výjimku. Nakonec spusť `mvn -Dtest=SalesTest,ConcurrentOrderTest test`.

## Rozšířená ukázka

V Objednávkách vyfiltruj stav Odeslaná. První objednávka obsahuje 3 autíčka a 2 autobusy (1 897 Kč), druhá 4 sady kostek a 2 puzzle (2 518 Kč). V měsíci expedice je součet 4 415 Kč. U stornované objednávky ukaž výdej medvídka a opačný pohyb na témže skladu.

## Otázky nad kódem

**Jak se požadavek dostane do databáze?**

Šablona create-order.html obsahuje formulář POST /orders. OrderController.order zpracuje položky a předá je SalesServiceImpl.accept. Služba načte cenu z Product a uloží ji přes OrderItemRepository.save. Po úspěchu se prohlížeč přesměruje na seznam objednávek.

**Jaký je rozdíl mezi SalesService a SalesServiceImpl?**

Rozhraní SalesService určuje dostupné operace. SalesServiceImpl obsahuje pravidla objednávek a řídí transakce. Spring najde třídu s anotací @Service a předá ji controlleru přes konstruktor. Rozhraní i implementace patří do stejné aplikační vrstvy.

**Jak spolu souvisí JPA, Hibernate a Spring Data?**

JPA definuje rozhraní pro práci s entitami. Hibernate ho implementuje a generuje SQL. Spring Data vytvoří implementace všech osmi rozhraní JpaRepository. Metoda findByActiveTrueOrderByNameAsc vybere aktivní zákazníky a seřadí je podle jména. U složitějších dotazů používám @Query a HQL. Product má vazbu @ManyToMany přes tabulku product_categories. Flyway mění schéma, Hibernate jej při spuštění ověřuje.

**Jaký je rozdíl mezi DTO, record a entitou?**

DTO přenáší data mezi vrstvami. Record je způsob, jak v Javě takový typ zapsat. Pro CategoryDto kompilátor vytvoří konstruktor, metody id() a name(), equals(), hashCode() a toString(). ProductDto obsahuje seznam ID kategorií, zatímco Product má vazbu na entity kategorií. Spring MVC vytvoří CategoryDto z hodnot formuláře přes konstruktor. Při úpravě kategorie služba změní načtenou entitu Category, takže DTO nepotřebuje settery. Odkaz na seznam v record nelze přepsat, samotný seznam ale může být měnitelný.

**Kde se sestavuje HTML?**

MainController naplní Model, Thymeleaf na serveru zpracuje th:each a th:text a vrátí HTML. Výraz `${@format.money(p.salePrice)}` zavolá metodu money komponenty FormatUtils registrované pod názvem format. Skript ui.js filtruje zobrazené řádky a počítá předběžnou cenu. Konečnou cenu určuje server.

**Co když chybí druhá položka, ale výdej první už byl zapsán?**

Metoda accept běží v transakci. Při nedostatku vyhodí IllegalArgumentException. Spring vrátí všechny její zápisy zpět včetně hlavičky objednávky. Mezera v číslování po neúspěšném pokusu je možná, protože databázová sekvence se nemusí vrátit zpět.

**Proč je vedle transakce potřeba zámek?**

Dva požadavky mohou před zápisem přečíst stejný zůstatek. SalesService i WarehouseService volají ProductRepository.lockById s režimem PESSIMISTIC_WRITE. Produkt zamknu ještě před výpočtem dostupnosti. Druhý požadavek čeká. TreeMap určuje stejné pořadí získání zámků i při opačném pořadí položek ve formuláři.

**Co se stane po změně ceny nebo kategorie?**

Původní cenu obsahuje order_items.unit_price. Rozdělení částky je uložené v order_revenue. Změna názvu kategorie se v přehledu projeví, změna ceníku staré částky nepřepočítá.

**Jak poznám rozdíl mezi přesunem a inventurou?**

Přesun má dva řádky pohybů s opačnými znaménky a se stejným transfer_id. Součet za oba sklady se nezmění. Inventura má jeden řádek s rozdílem a důvodem.

**Jaká jsou omezení?**

Web nemá přihlašování. API načítá celou historii a při větším počtu řádků by bylo vhodné stránkování na serveru. Test souběhu běží na H2. Pro provoz je důležité ověřit stejné chování přímo na PostgreSQL.

## Úpravy k procvičení

Změny dělej jednotlivě v pracovní kopii. Před úpravou si poznamenej původní hodnoty.

- **Minimální zásoba.** V metodě StockServiceImpl.shortage při poklesu pod minimum přidej dva rezervní kusy. Při zásobě 4 a minimu 5 má být výsledek 3. Při 5 a 6 má zůstat nula. Nejdříve změň očekávání ve StockServiceTest a spusť `mvn -Dtest=StockServiceTest test`.
- **Limit objednávky.** V SalesServiceImpl.accept zaveď nejvýše 20 kusů na položku. Ověř hranice 20 a 21 na produktu, který má dostatečnou zásobu. Pouhá změna atributu max ve formuláři by nezabránila přímému požadavku na API.
- **Změna priority skladu.** V MovementRepository.available zkus upřednostnit nižší ID před množstvím. Připrav situaci, ve které má první sklad 2 kusy a druhý 8. Při objednání 5 kusů porovnej počet výdejů před změnou a po ní.
