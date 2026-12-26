const search = document.querySelector('#search');
const filter = document.querySelector('#filter');

function filterRows() {
    const query = search.value.toLowerCase().trim();
    let visible = 0;
    for (const row of document.querySelectorAll('tbody tr')) {
        const text = row.textContent + ' ' + (row.dataset.reference || '');
        const values = (row.dataset.filter || '').split(',');
        row.hidden =
            !text.toLowerCase().includes(query) || (filter?.value && !values.includes(filter.value));
        if (!row.hidden) {
            visible++;
        }
    }
    document.querySelector('#empty').hidden = visible > 0;
}

if (search) {
    search.addEventListener('input', filterRows);
    filter?.addEventListener('change', filterRows);
    filterRows();
}

document.querySelector('#low')?.addEventListener('click', () => {
    search.value = '';
    filter.value = 'low';
    filterRows();
});

const operation = document.querySelector('#operation');

function showAvailable() {
    const fields = operation.elements;
    const source = fields.warehouseId;
    const quantities = fields.productId.selectedOptions[0]?.dataset.stock?.split(',') || [];
    document.querySelector('#available').textContent =
        'Na skladě: ' + (quantities[source.selectedIndex] || 0) + ' ks';

    if (!fields.destinationId) return;
    for (const option of fields.destinationId.options) {
        option.disabled = option.value === source.value;
    }
    if (fields.destinationId.selectedOptions[0]?.disabled) {
        fields.destinationId.selectedIndex = Array.from(fields.destinationId.options).findIndex(
            (option) => !option.disabled,
        );
    }
}

if (operation) {
    showAvailable();
}

operation?.elements.warehouseId.addEventListener('change', showAvailable);
operation?.elements.productId.addEventListener('change', showAvailable);

const lines = document.querySelector('#lines');
const currency = new Intl.NumberFormat('cs-CZ', { style: 'currency', currency: 'CZK' });

function recalculate() {
    let cents = 0;
    for (const row of lines.children) {
        const option = row.querySelector('select').selectedOptions[0];
        const quantity = Number(row.querySelector('input').value);
        cents += Math.round(Number(option.dataset.price || 0) * 100) * quantity;
        row.querySelector('[data-remove]').disabled = lines.children.length === 1;
    }
    document.querySelector('#orderTotal').textContent = 'Celkem ' + currency.format(cents / 100);
}

if (lines) {
    recalculate();
    const original = lines.firstElementChild.cloneNode(true);
    document.querySelector('#addLine').onclick = () => {
        lines.append(original.cloneNode(true));
        recalculate();
    };
    lines.oninput = recalculate;
    lines.onclick = (event) => {
        if (event.target.matches('[data-remove]') && lines.children.length > 1) {
            event.target.closest('.orderLine').remove();
            recalculate();
        }
    };
}

for (const form of document.querySelectorAll('form.actions')) {
    form.onsubmit = (event) =>
        confirm('Potvrdit změnu objednávky? ' + event.submitter.textContent.trim());
}
