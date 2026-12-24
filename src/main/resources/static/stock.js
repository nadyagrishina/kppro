function line(parent, tag, text) {
    const element = document.createElement(tag);
    element.textContent = text;
    parent.append(element);
}

async function loadStock() {
    const stock = document.querySelector('#stock');
    try {
        const response = await fetch('/api/stock');
        if (!response.ok) throw new Error(response.status);
        const products = await response.json();
        stock.textContent = products.length ? '' : 'Zatím nejsou evidovány žádné produkty.';
        for (const product of products) {
            const section = document.createElement('section');
            line(section, 'h2', product.name + ' · ' + product.sku);
            for (const [name, count] of Object.entries(product.warehouses)) {
                line(section, 'p', name + ' · ' + count + ' ks');
            }
            line(section, 'p', 'Celkem ' + product.total + ' ks');
            if (product.toOrder > 0) line(section, 'strong', 'Doobjednat ' + product.toOrder + ' ks');
            stock.append(section);
        }
    } catch {
        stock.textContent = 'Zásoby se nepodařilo načíst. Obnovte stránku.';
    }
}

loadStock();
